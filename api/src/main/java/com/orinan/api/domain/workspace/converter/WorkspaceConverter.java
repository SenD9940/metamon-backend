package com.orinan.api.domain.workspace.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.db.worksapce.WorkspaceEntity;

@Converter
public class WorkspaceConverter {

    public WorkspaceEntity toEntity(WorkspaceRegisterRequest request){
        return WorkspaceEntity.builder()
                .name(request.getName())
                .build();
    }

    public WorkspaceResponse toResponse(WorkspaceEntity entity){
        return WorkspaceResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .status(entity.getStatus())
                .registeredAt(entity.getRegisteredAt())
                .unRegisteredAt(entity.getUnRegisteredAt())
                .updateAt(entity.getUpdatedAt())
                .build();
    }
}
