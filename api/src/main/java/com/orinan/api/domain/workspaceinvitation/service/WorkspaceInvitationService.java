package com.orinan.api.domain.workspaceinvitation.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.workspaceinvitation.error.WorkspaceInvitationErrorCode;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationEntity;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationRepository;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkspaceInvitationService {

    private final WorkspaceInvitationRepository workspaceInvitationRepository;

    public WorkspaceInvitationEntity save(WorkspaceInvitationEntity entity){
        return workspaceInvitationRepository.save(entity);
    }

    public List<WorkspaceInvitationEntity> pendingInWorkspace(Long workspaceId, LocalDateTime now) {
        return workspaceInvitationRepository.findByWorkspaceEntityIdAndStatusAndExpiresAtAfterOrderByIdDesc(
                workspaceId, WorkspaceInvitationStatus.PENDING, now);
    }

    public List<WorkspaceInvitationEntity> received(Long userId, LocalDateTime now) {
        return workspaceInvitationRepository.findReceived(userId, now);
    }

    public boolean hasPending(Long workspaceId, Long userId, String emailHash, LocalDateTime now) {
        return workspaceInvitationRepository.countPending(workspaceId, userId, emailHash, now) > 0;
    }

    public Long workspaceId(Long id) {
        return workspaceInvitationRepository.findWorkspaceId(id)
                .orElseThrow(() -> new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_NOT_FOUND));
    }

    public Long workspaceIdByUuidHash(String hash) {
        return workspaceInvitationRepository.findWorkspaceIdByUuidHash(hash)
                .orElseThrow(() -> new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_NOT_FOUND));
    }

    public WorkspaceInvitationEntity findById(Long id) {
        return workspaceInvitationRepository.findById(id)
                .orElseThrow(() -> new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_NOT_FOUND));
    }

    public WorkspaceInvitationEntity findByUuidHashWithThrow(String uuid){
        return workspaceInvitationRepository.findFirstByUuidHash(uuid).orElseThrow(() -> new ApiException(WorkspaceInvitationErrorCode.WORKSPACE_INVITATION_NOT_FOUND));
    }
}
