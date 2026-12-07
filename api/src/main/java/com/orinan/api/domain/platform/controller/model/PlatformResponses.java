package com.orinan.api.domain.platform.controller.model;

import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformRecordEntity.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class PlatformResponses {

    private PlatformResponses() {
    }

    public record Connection(Long id, Long workspaceId, Platform platform, String account, LocalDateTime linkedAt,
                             boolean demo, String externalAccountId, String currency, Instant tokenExpiresAt) {
    }

    public record Record(Long id, Long workspaceId, Platform platform, Kind kind, String name, String status, Long amount,
                         String content, Long parentId, Objective objective, Long dailyBudget, String region,
                         Placement placement, LocalDate startDate, LocalDate endDate, String headline,
                         String destinationUrl, Long creativeDraftId, LocalDateTime at) {
    }

    public record Totals(Platform platform, Kind kind, long count, long amount) {
    }
}
