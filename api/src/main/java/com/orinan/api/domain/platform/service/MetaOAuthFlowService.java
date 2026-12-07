package com.orinan.api.domain.platform.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.meta.error.MetaErrorCode;
import com.orinan.db.platform.MetaOAuthFlowEntity;
import com.orinan.db.platform.MetaOAuthFlowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MetaOAuthFlowService {

    private final MetaOAuthFlowRepository repository;

    public void save(MetaOAuthFlowEntity flow) {
        repository.save(flow);
    }

    public MetaOAuthFlowEntity lockByState(String stateHash, Long workspaceId, Long userId) {
        return repository.findByStateHashAndWorkspaceIdAndUserId(stateHash, workspaceId, userId)
                .orElseThrow(() -> new ApiException(MetaErrorCode.OAUTH_SESSION_INVALID));
    }

    public MetaOAuthFlowEntity find(Long id, Long workspaceId, Long userId) {
        return repository.findByIdAndWorkspaceIdAndUserId(id, workspaceId, userId)
                .orElseThrow(() -> new ApiException(MetaErrorCode.OAUTH_SESSION_INVALID));
    }

    public MetaOAuthFlowEntity lock(Long id, Long workspaceId, Long userId) {
        return repository.findFirstByIdAndWorkspaceIdAndUserId(id, workspaceId, userId)
                .orElseThrow(() -> new ApiException(MetaErrorCode.OAUTH_SESSION_INVALID));
    }

    public void delete(MetaOAuthFlowEntity flow) {
        repository.delete(flow);
    }

    @Transactional
    public void deleteExpired(LocalDateTime now) {
        repository.deleteExpired(now);
    }
}
