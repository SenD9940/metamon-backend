package com.orinan.api.domain.studio.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.studio.controller.model.DraftRequest;
import com.orinan.api.domain.studio.controller.model.DraftResponse;
import com.orinan.db.studio.DraftEntity;
import com.orinan.db.studio.DraftImageEntity;

import java.time.LocalDateTime;

@Converter
public class DraftConverter {

    public DraftEntity toEntity(Long workspaceId, DraftRequest request) {
        return DraftEntity.builder().workspaceId(workspaceId).title(request.title().trim()).format(request.format())
                .copy(request.copy().trim()).imageId(request.imageId()).at(LocalDateTime.now()).build();
    }

    public DraftImageEntity toImage(Long workspaceId, Long userId, DraftEntity.Format format, byte[] imageData, LocalDateTime expiresAt) {
        return DraftImageEntity.builder().workspaceId(workspaceId).createdBy(userId).format(format)
                .imageData(imageData).expiresAt(expiresAt).build();
    }

    public DraftResponse toResponse(DraftEntity entity) {
        return new DraftResponse(entity.getId(), entity.getWorkspaceId(), entity.getTitle(), entity.getFormat(),
                entity.getCopy(), entity.getAt(), entity.getImageId());
    }
}
