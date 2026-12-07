package com.orinan.api.domain.metaad.controller.model;

import com.orinan.db.metaad.MetaAdDeploymentEntity;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class MetaAdPublishingModels {

    private MetaAdPublishingModels() {
    }

    public record Publish(@NotNull @Positive Long draftId,
                          @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal dailyBudget,
                          @NotBlank @Pattern(regexp = "[0-9]{1,32}") String pageId) {
    }

    public record Deployment(Long id, Long draftId, String accountId, BigDecimal dailyBudget, String currency,
                             String activeAdId, String candidateAdId, MetaAdDeploymentEntity.State state,
                             String country, String optimizationGoal, String placement, String callToAction,
                             String headline, Instant activeSince, LocalDate lastCheckedDate, Long lastImpressions,
                             Long lastLinkClicks, BigDecimal lastSpend, String lastError) {
    }
}
