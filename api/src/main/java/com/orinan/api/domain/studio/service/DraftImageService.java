package com.orinan.api.domain.studio.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.studio.error.DraftErrorCode;
import com.orinan.db.studio.DraftImageEntity;
import com.orinan.db.studio.DraftImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DraftImageService {

    private final DraftImageRepository repository;

    public DraftImageEntity save(DraftImageEntity image) {
        return repository.save(image);
    }

    public DraftImageEntity lockCreatedImage(Long id, Long workspaceId, Long createdBy) {
        return repository.findByIdAndWorkspaceIdAndCreatedBy(id, workspaceId, createdBy)
                .orElseThrow(() -> new ApiException(DraftErrorCode.IMAGE_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public byte[] findVisibleImage(Long id, Long workspaceId, Long userId, LocalDateTime now) {
        return repository.findVisibleImage(id, workspaceId, userId, now)
                .orElseThrow(() -> new ApiException(DraftErrorCode.IMAGE_NOT_FOUND));
    }

    public Optional<Long> findProductImageId(Long id, Long workspaceId) {
        return repository.findProductImageId(id, workspaceId);
    }

    @Transactional
    public void deleteExpired(LocalDateTime now) {
        repository.deleteExpired(now);
    }
}
