package com.orinan.api.domain.studio.controller.model;

import com.orinan.db.studio.DraftEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DraftPreviewRequest(@NotBlank @Size(max = 50) String product,
                                  @NotBlank @Size(max = 250) String description, @NotNull DraftEntity.Format format,
                                  @Positive Long productImageId) {
}
