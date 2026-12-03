package com.orinan.api.domain.workspacemember.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberJoinRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberKickRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import com.orinan.api.domain.workspacemember.converter.WorkspaceMemberConverter;
import com.orinan.api.domain.workspacemember.error.WorkspaceMemberErrorCode;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.UserEntity;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Business
@RequiredArgsConstructor
public class WorkspaceMemberBusiness {

    private final WorkspaceMemberService workspaceMemberService;
    private final WorkspaceService workspaceService;
    private final WorkspaceMemberConverter workspaceMemberConverter;
    private final UserService userService;
    private final SearchHashEncoder searchHashEncoder;


    public WorkspaceMemberResponse join(String userEmail, Long workspaceId, WorkspaceMemberRole role){
        var emailSearchHash = searchHashEncoder.encode(userEmail);
        var savedUserEntity = userService.findByEmailSearchHashWithThrow(emailSearchHash);
        var savedWorkspaceEntity = workspaceService.findByIdAndStatusWithThrow(workspaceId, WorkspaceStatus.REGISTERED);
        var newEntity = workspaceMemberConverter.toEntity(role, savedWorkspaceEntity, savedUserEntity);
        newEntity.setStatus(WorkspaceMemberStatus.JOINED);
        newEntity.setJoinedAt(LocalDateTime.now());
        var savedEntity = workspaceMemberService.save(newEntity);
        return workspaceMemberConverter.toResponse(savedEntity);
    }


    public WorkspaceMemberResponse kick(String loginUserEmail, WorkspaceMemberKickRequest request){
        var savedLoginUserEntity = findLoginUserEntity(loginUserEmail);
        var savedLoginWorkspaceMemberEntity = findWorkspaceMemberEntity(savedLoginUserEntity, request.getWorkspaceId());
        if(savedLoginWorkspaceMemberEntity.getRole() != WorkspaceMemberRole.MASTER){
            throw new ApiException(WorkspaceMemberErrorCode.MEMBER_IS_NOT_MASTER);
        }
        var savedTargetWorkspaceMemberEntity = findWorkspaceMemberEntity(request.getUserId(), request.getWorkspaceId());
        return updateStatus(savedTargetWorkspaceMemberEntity, WorkspaceMemberStatus.KICKED);
    }

    public WorkspaceMemberResponse leave(WorkspaceMemberKickRequest request){
        var savedTargetWorkspaceMemberEntity = findWorkspaceMemberEntity(request.getUserId(), request.getWorkspaceId());
        return updateStatus(savedTargetWorkspaceMemberEntity, WorkspaceMemberStatus.LEFT);
    }

    private WorkspaceMemberEntity findWorkspaceMemberEntity(UserEntity userEntity, Long workspaceId){
        var savedWorkspaceEntity = workspaceService.findByIdAndStatusWithThrow(workspaceId, WorkspaceStatus.REGISTERED);
        return workspaceMemberService.findFirstByWorkspaceEntityAndUserEntity(savedWorkspaceEntity, userEntity);
    }

    private WorkspaceMemberEntity findWorkspaceMemberEntity(Long userId, Long workspaceId){
        var savedTargetUserEntity = userService.findByUserIdWithThrow(userId);
        var savedWorkspaceEntity = workspaceService.findByIdAndStatusWithThrow(workspaceId, WorkspaceStatus.REGISTERED);
        return workspaceMemberService.findFirstByWorkspaceEntityAndUserEntity(savedWorkspaceEntity, savedTargetUserEntity);
    }

    private UserEntity findLoginUserEntity(String loginUserEmail){
        var emailSearchHash = searchHashEncoder.encode(loginUserEmail);
        return userService.findByEmailSearchHashWithThrow(emailSearchHash);
    }

    private WorkspaceMemberResponse updateStatus(
            WorkspaceMemberEntity member, WorkspaceMemberStatus status
    ) {
        member.setStatus(status);
        return workspaceMemberConverter.toResponse(workspaceMemberService.save(member));
    }

}
