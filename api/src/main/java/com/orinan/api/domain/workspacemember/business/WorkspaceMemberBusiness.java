package com.orinan.api.domain.workspacemember.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberKickRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import com.orinan.api.domain.workspacemember.converter.WorkspaceMemberConverter;
import com.orinan.api.domain.workspacemember.error.WorkspaceMemberErrorCode;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Objects;

@Business
@RequiredArgsConstructor
public class WorkspaceMemberBusiness {

    private final WorkspaceMemberService workspaceMemberService;
    private final WorkspaceService workspaceService;
    private final WorkspaceMemberConverter workspaceMemberConverter;
    private final UserService userService;
    private final WorkspaceAccess workspaceAccess;
    private final ActivityBusiness activityBusiness;

    @Transactional
    public WorkspaceMemberResponse join(String userEmail, Long workspaceId, WorkspaceMemberRole role) {
        var user = workspaceAccess.requireUser(userEmail);
        var workspace = workspaceService.lockRegistered(workspaceId);
        var joined = workspaceMemberService.findJoined(workspace, user);
        if (joined.isPresent()) {
            return workspaceMemberConverter.toResponse(joined.get());
        }
        var member = workspaceMemberService.findLatest(workspace, user)
                .orElseGet(() -> workspaceMemberConverter.toEntity(role, workspace, user));
        member.setRole(role);
        member.setStatus(WorkspaceMemberStatus.JOINED);
        member.setJoinedAt(LocalDateTime.now());
        return workspaceMemberConverter.toResponse(workspaceMemberService.save(member));
    }

    @Transactional(readOnly = true)
    public List<WorkspaceMemberResponse> list(String email, Long workspaceId) {
        var member = workspaceAccess.requireMember(email, workspaceId);
        return workspaceMemberService.listMembers(member.getWorkspaceEntity()).stream()
                .collect(Collectors.toMap(row -> row.getUserEntity().getId(),
                        row -> row, (first, second) -> second, LinkedHashMap::new))
                .values().stream().map(workspaceMemberConverter::toResponse).toList();
    }

    @Transactional
    public WorkspaceMemberResponse kick(String email, WorkspaceMemberKickRequest request) {
        var owner = workspaceAccess.lockOwner(email, request.getWorkspaceId());
        workspaceAccess.requireActive(owner.getWorkspaceEntity());
        var target = userService.findByUserIdWithThrow(request.getUserId());
        return remove(owner.getWorkspaceEntity(), target, WorkspaceMemberStatus.KICKED, "워크스페이스 멤버 제거");
    }

    @Transactional
    public WorkspaceMemberResponse leave(String email, WorkspaceMemberKickRequest request) {
        var member = workspaceAccess.lockMember(email, request.getWorkspaceId());
        if (!Objects.equals(member.getUserEntity().getId(), request.getUserId())) {
            throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        }
        return remove(member.getWorkspaceEntity(), member.getUserEntity(), WorkspaceMemberStatus.LEFT, "워크스페이스 탈퇴");
    }

    private WorkspaceMemberResponse remove(WorkspaceEntity workspace, UserEntity user, WorkspaceMemberStatus status, String title) {
        var memberships = workspaceMemberService.joinedMemberships(workspace, user);
        if (memberships.isEmpty()) {
            throw new ApiException(WorkspaceMemberErrorCode.MEMBER_NOT_FOUND);
        }
        if (memberships.stream().anyMatch(member -> member.getRole() == WorkspaceMemberRole.MASTER)) {
            throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        }
        memberships.forEach(member -> member.setStatus(status));
        workspace.setUpdatedAt(LocalDateTime.now());
        activityBusiness.record(workspace.getId(), ActivityEntity.Kind.WORKSPACE, title, user.getName());
        return workspaceMemberConverter.toResponse(memberships.getFirst());
    }
}
