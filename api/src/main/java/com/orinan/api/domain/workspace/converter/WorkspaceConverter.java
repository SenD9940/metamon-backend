package com.orinan.api.domain.workspace.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;

@Converter
public class WorkspaceConverter {

    public WorkspaceEntity toEntity(WorkspaceRegisterRequest request){
        return WorkspaceEntity.builder()
                .name(request.getName().trim())
                .build();
    }

    public WorkspaceResponse toResponse(WorkspaceEntity entity, Long ownerId, WorkspaceMemberRole role) {
        return WorkspaceResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .status(entity.getStatus())
                .registeredAt(entity.getRegisteredAt())
                .unRegisteredAt(entity.getUnRegisteredAt())
                .updateAt(entity.getUpdatedAt() == null ? entity.getRegisteredAt() : entity.getUpdatedAt())
                .ownerId(ownerId)
                .role(role)
                .build();
    }
}
