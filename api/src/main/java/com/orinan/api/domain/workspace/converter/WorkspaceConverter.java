package com.orinan.api.domain.workspace.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import java.time.LocalDateTime;

import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse.PassStatus;

@Converter
public class WorkspaceConverter {

    public WorkspaceEntity toEntity(WorkspaceRegisterRequest request){
        return WorkspaceEntity.builder()
                .name(request.getName().trim())
                .build();
    }

    public WorkspaceResponse toResponse(WorkspaceEntity entity, Long ownerId, WorkspaceMemberRole role) {
        var expiresAt = entity.getPassExpiresAt();
        var passStatus = expiresAt == null ? PassStatus.PENDING
                : expiresAt.isAfter(LocalDateTime.now()) ? PassStatus.ACTIVE : PassStatus.EXPIRED;
        return WorkspaceResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .status(entity.getStatus())
                .registeredAt(entity.getRegisteredAt())
                .unRegisteredAt(entity.getUnRegisteredAt())
                .updateAt(entity.getUpdatedAt() == null ? entity.getRegisteredAt() : entity.getUpdatedAt())
                .ownerId(ownerId)
                .role(role)
                .passStatus(passStatus)
                .passExpiresAt(expiresAt)
                .build();
    }
}
