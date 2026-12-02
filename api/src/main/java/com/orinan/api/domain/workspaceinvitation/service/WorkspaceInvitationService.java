package com.orinan.api.domain.workspaceinvitation.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.workspaceinvitation.error.WorkspaceInvitationErrorCode;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationEntity;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkspaceInvitationService {

    private final WorkspaceInvitationRepository workspaceInvitationRepository;

    public WorkspaceInvitationEntity save(WorkspaceInvitationEntity entity){
        return workspaceInvitationRepository.save(entity);
    }

    public WorkspaceInvitationEntity findByUuidHashWithThrow(String uuid){
        return workspaceInvitationRepository.findFirstByUuidHash(uuid).orElseThrow(() -> new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_NOT_FOUND));
    }
}
