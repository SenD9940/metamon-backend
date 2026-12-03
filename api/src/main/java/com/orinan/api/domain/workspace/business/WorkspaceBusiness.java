package com.orinan.api.domain.workspace.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.api.domain.workspace.converter.WorkspaceConverter;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Business
@RequiredArgsConstructor
public class WorkspaceBusiness {

    private final WorkspaceService workspaceService;
    private final WorkspaceConverter workspaceConverter;
    private final WorkspaceMemberBusiness workspaceMemberBusiness;

    @Transactional
    public WorkspaceResponse register(WorkspaceRegisterRequest request, String email) {
        var newEntity = workspaceConverter.toEntity(request);
        newEntity.setStatus(WorkspaceStatus.REGISTERED);
        newEntity.setRegisteredAt(LocalDateTime.now());
        var savedEntity = workspaceService.save(newEntity);
        workspaceMemberBusiness.join(email, savedEntity.getId(), WorkspaceMemberRole.MASTER);
        return workspaceConverter.toResponse(savedEntity);
    }

}
