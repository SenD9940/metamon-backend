package com.orinan.api.domain.workspaceinvitation.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspaceinvitation.controller.model.*;
import com.orinan.api.domain.workspaceinvitation.converter.WorkspaceInvitationConverter;
import com.orinan.api.domain.workspaceinvitation.error.WorkspaceInvitationErrorCode;
import com.orinan.api.domain.workspaceinvitation.service.WorkspaceInvitationService;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.UserEntity;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationEntity;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Business
@RequiredArgsConstructor
public class WorkspaceInvitationBusiness {

    private final WorkspaceService workspaceService;
    private final WorkspaceAccess workspaceAccess;
    private final UserService userService;
    private final WorkspaceInvitationService workspaceInvitationService;
    private final WorkspaceInvitationConverter workspaceInvitationConverter;
    private final WorkspaceMemberService workspaceMemberService;
    private final SearchHashEncoder searchHashEncoder;
    private final WorkspaceMemberBusiness workspaceMemberBusiness;
    private final ActivityBusiness activityBusiness;
    private final ApplicationEventPublisher events;

    @Transactional
    public WorkspaceInvitationResponse invite(String email, WorkspaceInvitationInviteRequest request) {
        var owner = workspaceAccess.lockOwner(email, request.getWorkspaceId());
        var target = userService.findByUserIdAndStatusWithThrow(request.getUserId(), UserStatus.REGISTERED);
        return create(owner.getWorkspaceEntity(), target, target.getEmail(), request.getRole());
    }

    @Transactional
    public WorkspaceInvitationResponse inviteByEmail(String email, WorkspaceInvitationEmailRequest request) {
        var owner = workspaceAccess.lockOwner(email, request.workspaceId());
        var address = request.email().trim();
        var target = userService.findByEmailSearchHash(searchHashEncoder.encode(address))
                .or(() -> userService.findByEmailSearchHash(searchHashEncoder.encode(normalize(address))))
                .filter(user -> user.getStatus() == UserStatus.REGISTERED).orElse(null);
        var response = create(owner.getWorkspaceEntity(), target, address, WorkspaceMemberRole.MEMBER);
        response.setUuid(null);
        return response;
    }

    @Transactional(readOnly = true)
    public List<WorkspaceInvitationResponse> list(String email, Long workspaceId) {
        var member = workspaceAccess.requireMember(email, workspaceId);
        return workspaceInvitationService.pendingInWorkspace(member.getWorkspaceEntity().getId(), LocalDateTime.now())
                .stream().map(workspaceInvitationConverter::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<WorkspaceInvitationResponse> received(String email) {
        var user = workspaceAccess.requireUser(email);
        return workspaceInvitationService.received(user.getId(), LocalDateTime.now()).stream().map(workspaceInvitationConverter::toResponse).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkspaceInvitationResponse accept(String email, Long id) {
        var user = workspaceAccess.requireUser(email);
        workspaceService.lockRegistered(workspaceInvitationService.workspaceId(id));
        var invitation = workspaceInvitationService.findById(id);
        boolean matches = invitation.getUserEntity() != null
                && Objects.equals(invitation.getUserEntity().getId(), user.getId());
        if (!matches) {
            throw new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_NOT_FOUND);
        }
        return accept(invitation, user);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkspaceInvitationResponse accept(WorkspaceInvitationAcceptRequest request) {
        var uuidHash = searchHashEncoder.encode(request.getUuid());
        workspaceService.lockRegistered(workspaceInvitationService.workspaceIdByUuidHash(uuidHash));
        var invitation = workspaceInvitationService.findByUuidHashWithThrow(uuidHash);
        var user = invitation.getUserEntity();
        if (user == null) {
            var exactHash = searchHashEncoder.encode(invitation.getTargetEmail());
            user = userService.findByEmailSearchHash(exactHash)
                    .or(() -> userService.findByEmailSearchHash(invitation.getTargetEmailHash()))
                    .orElseThrow(() -> new ApiException(WorkspaceInvitationErrorCode.REGISTRATION_REQUIRED));
        }
        return accept(invitation, user);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkspaceInvitationResponse cancel(String email, Long id) {
        var owner = workspaceAccess.lockOwner(email, workspaceInvitationService.workspaceId(id));
        var invitation = workspaceInvitationService.findById(id);
        requirePending(invitation, LocalDateTime.now());
        invitation.setStatus(WorkspaceInvitationStatus.REJECTED);
        owner.getWorkspaceEntity().setUpdatedAt(LocalDateTime.now());
        activityBusiness.record(invitation.getWorkspaceEntity().getId(), ActivityEntity.Kind.WORKSPACE,
                "워크스페이스 초대 취소", invitation.getWorkspaceEntity().getName());
        return workspaceInvitationConverter.toResponse(invitation);
    }

    private WorkspaceInvitationResponse create(WorkspaceEntity workspace, UserEntity target, String address, WorkspaceMemberRole role) {
        workspaceAccess.requireActive(workspace);
        if (role == WorkspaceMemberRole.MASTER) {
            throw new ApiException(WorkspaceInvitationErrorCode.INVALID_ROLE);
        }
        if (target != null && workspaceMemberService.findJoined(workspace, target).isPresent()) {
            throw new ApiException(WorkspaceInvitationErrorCode.ALREADY_INVITED);
        }
        var emailHash = searchHashEncoder.encode(normalize(address));
        var now = LocalDateTime.now();
        if (workspaceInvitationService.hasPending(workspace.getId(), target == null ? null : target.getId(), emailHash, now)) {
            throw new ApiException(WorkspaceInvitationErrorCode.ALREADY_INVITED);
        }

        var uuid = UUID.randomUUID().toString();
        var invitation = workspaceInvitationConverter.toEntity(workspace, target, address, emailHash, role);
        invitation.setUuidHash(searchHashEncoder.encode(uuid));
        invitation.setStatus(WorkspaceInvitationStatus.PENDING);
        invitation.setCreatedAt(now);
        invitation.setExpiresAt(now.plusHours(1));
        var saved = workspaceInvitationService.save(invitation);
        workspace.setUpdatedAt(now);
        activityBusiness.record(workspace.getId(), ActivityEntity.Kind.WORKSPACE, "워크스페이스 멤버 초대", workspace.getName());
        events.publishEvent(new WorkspaceInvitationMailEvent(workspace.getName(), address, uuid));
        var response = workspaceInvitationConverter.toResponse(saved);
        response.setUuid(uuid);
        return response;
    }

    private WorkspaceInvitationResponse accept(WorkspaceInvitationEntity invitation, UserEntity user) {
        if (invitation.getStatus() == WorkspaceInvitationStatus.JOINED
                && invitation.getUserEntity() != null && Objects.equals(invitation.getUserEntity().getId(), user.getId())) {
            return workspaceInvitationConverter.toResponse(invitation);
        }
        var now = LocalDateTime.now();
        requirePending(invitation, now);
        var workspace = invitation.getWorkspaceEntity();
        var role = invitation.getRole() == WorkspaceMemberRole.MASTER ? WorkspaceMemberRole.MEMBER : invitation.getRole();
        workspaceMemberBusiness.join(user.getEmail(), workspace.getId(), role);
        invitation.setUserEntity(user);
        invitation.setAcceptedAt(now);
        invitation.setStatus(WorkspaceInvitationStatus.JOINED);
        workspace.setUpdatedAt(now);
        activityBusiness.record(workspace.getId(), ActivityEntity.Kind.WORKSPACE, "워크스페이스 초대 수락", user.getName());
        return workspaceInvitationConverter.toResponse(invitation);
    }

    private void requirePending(WorkspaceInvitationEntity invitation, LocalDateTime now) {
        if (invitation.getStatus() != WorkspaceInvitationStatus.PENDING) {
            throw new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_NOT_FOUND);
        }
        if (!invitation.getExpiresAt().isAfter(now)) {
            throw new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_EXPIRED);
        }
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
