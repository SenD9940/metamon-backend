package com.orinan.api.domain.studio.controller.model;

import com.orinan.db.studio.DraftEntity;

public record DraftPreviewResponse(String title, DraftEntity.Format format, String copy, Long imageId) {
}
