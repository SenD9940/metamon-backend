package com.orinan.api.domain.metaad;

import com.orinan.api.domain.metaad.business.MetaAdPerformanceRule;
import com.orinan.api.external.meta.model.MetaGraphModels.Performance;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MetaAdPerformanceRuleTest {

    @Test
    void rotatesOnlyWithSufficientPaidImpressionsAndLowLinkCtr() {
        assertThat(MetaAdPerformanceRule.shouldReplace(null)).isFalse();
        assertThat(MetaAdPerformanceRule.shouldReplace(new Performance(999L, 0L, BigDecimal.TEN))).isFalse();
        assertThat(MetaAdPerformanceRule.shouldReplace(new Performance(1000L, 0L, BigDecimal.ZERO))).isFalse();
        assertThat(MetaAdPerformanceRule.shouldReplace(new Performance(1000L, null, BigDecimal.TEN))).isFalse();
        assertThat(MetaAdPerformanceRule.shouldReplace(new Performance(1000L, 8L, BigDecimal.TEN))).isFalse();
        assertThat(MetaAdPerformanceRule.shouldReplace(new Performance(1000L, 7L, BigDecimal.TEN))).isTrue();
    }
}
