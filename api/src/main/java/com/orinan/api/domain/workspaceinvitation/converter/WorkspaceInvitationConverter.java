package com.orinan.api.domain.workspaceinvitation.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationInviteRequest;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationResponse;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationEntity;

@Converter
public class WorkspaceInvitationConverter {

    public WorkspaceInvitationEntity toEntity(WorkspaceInvitationInviteRequest request){
        return WorkspaceInvitationEntity.builder()
                .role(request.getRole())
                .build();
    }

    public WorkspaceInvitationResponse toResponse(WorkspaceInvitationEntity entity){
        return WorkspaceInvitationResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserEntity().getId())
                .workspaceId(entity.getWorkspaceEntity().getId())
                .uuid(entity.getUuid())
                .role(entity.getRole())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .acceptedAt(entity.getAcceptedAt())
                .expiresAt(entity.getExpiresAt())
                .build();
    }
}
