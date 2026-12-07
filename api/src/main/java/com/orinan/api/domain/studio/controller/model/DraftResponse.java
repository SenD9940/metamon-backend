package com.orinan.api.domain.studio.controller.model;

import com.orinan.db.studio.DraftEntity;
import java.time.LocalDateTime;

public record DraftResponse(Long id, Long workspaceId, String title, DraftEntity.Format format, String copy, LocalDateTime at,
                            Long imageId) {
}
