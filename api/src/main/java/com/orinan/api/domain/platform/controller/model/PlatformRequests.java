package com.orinan.api.domain.platform.controller.model;

import com.orinan.db.platform.PlatformRecordEntity.Objective;
import com.orinan.db.platform.PlatformRecordEntity.Placement;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class PlatformRequests {

    private PlatformRequests() {
    }

    public record Connection(@NotBlank @Size(max = 60) String account) {
    }

    public record Post(@NotBlank @Size(max = 500) String content) {
    }

    public record Campaign(@NotBlank @Size(max = 100) String name, @NotNull Objective objective) {
    }

    public record AdSet(@NotBlank @Size(max = 100) String name, @NotNull @Positive Long campaignId,
                        @NotNull @Positive Long dailyBudget, @Size(max = 80) String region,
                        @NotNull Placement placement, LocalDate startDate, LocalDate endDate) {
    }

    public record Ad(@NotBlank @Size(max = 100) String name, @Positive Long adSetId,
                     @NotBlank @Size(max = 100) String headline, @NotBlank @Size(max = 500) String content,
                     @Size(max = 2048) String destinationUrl, @Positive Long creativeDraftId) {
    }
}
