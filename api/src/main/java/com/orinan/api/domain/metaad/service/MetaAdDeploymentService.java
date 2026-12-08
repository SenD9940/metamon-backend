package com.orinan.api.domain.metaad.service;

import com.orinan.db.metaad.MetaAdDeploymentEntity;
import com.orinan.db.metaad.MetaAdDeploymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MetaAdDeploymentService {

    private final MetaAdDeploymentRepository repository;

    public List<MetaAdDeploymentEntity> list(Long workspaceId) {
        return repository.findByWorkspaceIdOrderByIdDesc(workspaceId);
    }

    public Optional<MetaAdDeploymentEntity> lockDraft(Long workspaceId, Long draftId) {
        return repository.findByWorkspaceIdAndLocalAdId(workspaceId, draftId);
    }

    public Optional<MetaAdDeploymentEntity> lock(Long id) {
        return repository.findFirstById(id);
    }

    public Optional<MetaAdDeploymentEntity> lockByMetaAd(Long workspaceId, String accountId, String adId) {
        return repository.findByMetaAd(workspaceId, accountId, adId);
    }

    public MetaAdDeploymentEntity save(MetaAdDeploymentEntity entity) {
        return repository.save(entity);
    }

    public List<Long> ids(List<MetaAdDeploymentEntity.State> states) {
        return repository.findIdsByStateIn(states);
    }
}
