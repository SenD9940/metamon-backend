package com.orinan.api.domain.metaad.controller.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class MetaAdEditModels {

    private MetaAdEditModels() {
    }

    public record Ad(String id, String name, String configuredStatus, LinkCreative creative) {
    }

    public record LinkCreative(String id, String headline, String primaryText, String destinationUrl) {
    }

    public record Edit(@NotBlank @Size(max = 255) String name,
                       @Pattern(regexp = "ACTIVE|PAUSED") String status,
                       @Valid CreativeEdit creative) {
    }

    public record CreativeEdit(@NotBlank @Pattern(regexp = "[0-9]{1,32}") String id,
                               @NotNull @Size(max = 80) String headline,
                               @NotNull @Size(max = 500) String primaryText,
                               @NotBlank @Size(max = 2048) String destinationUrl,
                               @Positive Long studioDraftId) {
    }
}
