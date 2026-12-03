package com.orinan.api.domain.workspaceinvitation.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.mail.business.MailBusiness;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationAcceptRequest;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationInviteRequest;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationResponse;
import com.orinan.api.domain.workspaceinvitation.converter.WorkspaceInvitationConverter;
import com.orinan.api.domain.workspaceinvitation.error.WorkspaceInvitationErrorCode;
import com.orinan.api.domain.workspaceinvitation.service.WorkspaceInvitationService;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.converter.WorkspaceMemberConverter;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.id.uuid.UuidGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Business
@RequiredArgsConstructor
public class WorkspaceInvitationBusiness {

    private final WorkspaceService workspaceService;
    private final UserService userService;
    private final WorkspaceInvitationService workspaceInvitationService;
    private final WorkspaceInvitationConverter workspaceInvitationConverter;
    private final WorkspaceMemberService workspaceMemberService;
    private final WorkspaceMemberConverter workspaceMemberConverter;
    private final MailBusiness mailBusiness;
    private final SearchHashEncoder searchHashEncoder;
    private final WorkspaceMemberBusiness workspaceMemberBusiness;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;


    @Transactional
    public WorkspaceInvitationResponse invite(WorkspaceInvitationInviteRequest request){
        var savedUserEntity = userService.findByUserIdAndStatusWithThrow(request.getUserId(), UserStatus.REGISTERED);
        var savedWorkspaceEntity = workspaceService.findByIdAndStatusWithThrow(request.getWorkspaceId(), WorkspaceStatus.REGISTERED);
        var uuid = UUID.randomUUID().toString();
        var newEntity = workspaceInvitationConverter.toEntity(request);
        var now = LocalDateTime.now();
        newEntity.setUserEntity(savedUserEntity);
        newEntity.setWorkspaceEntity(savedWorkspaceEntity);
        newEntity.setUuidHash(searchHashEncoder.encode(uuid));
        newEntity.setStatus(WorkspaceInvitationStatus.PENDING);
        newEntity.setCreatedAt(now);
        newEntity.setExpiresAt(now.plusHours(1));
        var savedEntity = workspaceInvitationService.save(newEntity);
        var inviteUrl = createInviteUrl(uuid);
        var title = savedWorkspaceEntity.getName() + " 워크스페이스에 초대합니다";
        var message = "초대를 수락하실 경우 아래의 버튼을 클릭해 주세요\n\n초대가 필요없으실 경우 무시하세요";
        mailBusiness.sendLinkMail(title, message, savedUserEntity.getEmail(), inviteUrl, "수락하기");
        var response = workspaceInvitationConverter.toResponse(savedEntity);
        response.setUuid(uuid);
        return response;
    }

    @Transactional
    public WorkspaceInvitationResponse accept(WorkspaceInvitationAcceptRequest request){
        var now = LocalDateTime.now();
        var uuidHash = searchHashEncoder.encode(request.getUuid());
        var savedEntity = workspaceInvitationService.findByUuidHashWithThrow(uuidHash);
        if(now.isAfter(savedEntity.getExpiresAt())){
            throw new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_EXPIRED);
        }
        else if(savedEntity.getAcceptedAt() != null){
            throw new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_ALREADY_ACCEPTED);
        }
        savedEntity.setAcceptedAt(now);
        savedEntity.setStatus(WorkspaceInvitationStatus.JOINED);
        var updatedEntity = workspaceInvitationService.save(savedEntity);
        workspaceMemberBusiness.join(savedEntity.getUserEntity().getEmail(), savedEntity.getWorkspaceEntity().getId(), savedEntity.getRole());
        return workspaceInvitationConverter.toResponse(updatedEntity);
    }

    private String createInviteUrl(String uuid) {
        return UriComponentsBuilder.fromUriString(frontendBaseUrl)
                .pathSegment("accept")
                .queryParam("uuid", uuid)
                .toUriString();
    }

}
