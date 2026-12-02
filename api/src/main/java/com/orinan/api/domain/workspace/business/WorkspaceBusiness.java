package com.orinan.api.domain.workspace.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.api.domain.workspace.converter.WorkspaceConverter;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Business
@RequiredArgsConstructor
public class WorkspaceBusiness {

    private final WorkspaceService workspaceService;
    private final WorkspaceConverter workspaceConverter;

    public WorkspaceResponse register(WorkspaceRegisterRequest request) {
        var newEntity = workspaceConverter.toEntity(request);
        newEntity.setStatus(WorkspaceStatus.REGISTERED);
        newEntity.setRegisteredAt(LocalDateTime.now());
        var savedEntity = workspaceService.save(newEntity);
        return workspaceConverter.toResponse(savedEntity);
    }

}
