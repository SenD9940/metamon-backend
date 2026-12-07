package com.orinan.api.domain.workspaceinvitation.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationResponse;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationEntity;

@Converter
public class WorkspaceInvitationConverter {

    public WorkspaceInvitationEntity toEntity(WorkspaceEntity workspace, UserEntity user, String email,
                                               String emailHash, WorkspaceMemberRole role) {
        return WorkspaceInvitationEntity.builder()
                .workspaceEntity(workspace)
                .userEntity(user)
                .targetEmail(email)
                .targetEmailHash(emailHash)
                .role(role)
                .build();
    }

    public WorkspaceInvitationResponse toResponse(WorkspaceInvitationEntity entity){
        return WorkspaceInvitationResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserEntity() == null ? null : entity.getUserEntity().getId())
                .email(entity.getTargetEmail() == null && entity.getUserEntity() != null
                        ? entity.getUserEntity().getEmail() : entity.getTargetEmail())
                .workspaceName(entity.getWorkspaceEntity().getName())
                .workspaceId(entity.getWorkspaceEntity().getId())
                .role(entity.getRole())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .acceptedAt(entity.getAcceptedAt())
                .expiresAt(entity.getExpiresAt())
                .build();
    }
}
