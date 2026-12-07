package com.orinan.api.domain.workspacemember.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationEntity;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;

@Converter
public class WorkspaceMemberConverter {

    public WorkspaceMemberEntity toEntity(WorkspaceMemberRole role, WorkspaceEntity workspaceEntity, UserEntity userEntity){
        return WorkspaceMemberEntity.builder()
                .role(role)
                .userEntity(userEntity)
                .workspaceEntity(workspaceEntity)
                .build();
    }

    public WorkspaceMemberEntity toEntity(WorkspaceInvitationEntity invitationEntity){
        return WorkspaceMemberEntity.builder()
                .role(invitationEntity.getRole())
                .userEntity(invitationEntity.getUserEntity())
                .workspaceEntity(invitationEntity.getWorkspaceEntity())
                .joinedAt(invitationEntity.getAcceptedAt())
                .build();
    }

    public WorkspaceMemberResponse toResponse(WorkspaceMemberEntity entity) {
        return WorkspaceMemberResponse.builder()
                .id(entity.getId())
                .workspaceId(entity.getWorkspaceEntity().getId())
                .userId(entity.getUserEntity().getId())
                .email(entity.getUserEntity().getEmail())
                .name(entity.getUserEntity().getName())
                .joinedAt(entity.getJoinedAt())
                .role(entity.getRole())
                .status(entity.getStatus())
                .build();
    }
}
