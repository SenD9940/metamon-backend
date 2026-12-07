package com.orinan.api.domain.metaad.business;

import com.orinan.api.external.meta.model.MetaGraphModels.Performance;

import java.math.BigDecimal;

public final class MetaAdPerformanceRule {

    public static final int MIN_IMPRESSIONS = 1_000;
    public static final BigDecimal MIN_LINK_CTR_PERCENT = new BigDecimal("0.8");

    private MetaAdPerformanceRule() {
    }

    public static boolean shouldReplace(Performance row) {
        return row != null && row.impressions() != null && row.impressions() >= MIN_IMPRESSIONS
                && row.inlineLinkClicks() != null && row.inlineLinkClicks() >= 0
                && row.spend() != null && row.spend().signum() > 0
                && BigDecimal.valueOf(row.inlineLinkClicks()).movePointRight(2)
                .compareTo(BigDecimal.valueOf(row.impressions()).multiply(MIN_LINK_CTR_PERCENT)) < 0;
    }
}
