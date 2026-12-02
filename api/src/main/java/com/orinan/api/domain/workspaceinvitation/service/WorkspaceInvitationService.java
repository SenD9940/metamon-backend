package com.orinan.api.domain.workspaceinvitation.service;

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
}
