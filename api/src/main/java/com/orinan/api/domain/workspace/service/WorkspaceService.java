package com.orinan.api.domain.workspace.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.worksapce.WorkspaceRepository;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;

    public WorkspaceEntity save(WorkspaceEntity entity){
        return workspaceRepository.save(entity);
    }

    public WorkspaceEntity findByIdAndStatusWithThrow(Long id, WorkspaceStatus status){
        return workspaceRepository.findFirstByIdAndStatus(id, status).orElseThrow(() -> new ApiException(WorkspaceErrorCode.WORKSPACE_NOT_FOUND));
    }

}
