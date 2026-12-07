package com.orinan.api.domain.studio.service;

import com.orinan.db.studio.DraftEntity;
import com.orinan.db.studio.DraftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DraftService {

    private final DraftRepository repository;

    public DraftEntity save(DraftEntity entity) {
        return repository.save(entity);
    }

    public Optional<DraftEntity> findInWorkspace(Long id, Long workspaceId) {
        return repository.findByIdAndWorkspaceId(id, workspaceId);
    }

    public Optional<DraftEntity> findByImage(Long workspaceId, Long imageId) {
        return repository.findByWorkspaceIdAndImageId(workspaceId, imageId);
    }

    public List<DraftEntity> list(Long workspaceId) {
        return repository.findByWorkspaceIdOrderByIdDesc(workspaceId);
    }

    public Page<DraftEntity> page(Long workspaceId, Pageable pageable) {
        return workspaceId == null ? repository.findAll(pageable) : repository.findByWorkspaceId(workspaceId, pageable);
    }

}
