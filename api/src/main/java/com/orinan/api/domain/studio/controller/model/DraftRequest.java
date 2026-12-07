package com.orinan.api.domain.studio.controller.model;

import com.orinan.db.studio.DraftEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DraftRequest(@NotBlank @Size(max = 50) String title, @NotNull DraftEntity.Format format,
                           @NotBlank @Size(max = 500) String copy, @Positive Long imageId) {
}
