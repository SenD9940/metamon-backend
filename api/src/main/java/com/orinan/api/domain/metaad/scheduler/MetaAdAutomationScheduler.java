package com.orinan.api.domain.metaad.scheduler;

import com.orinan.api.common.annotation.Scheduler;
import com.orinan.api.domain.metaad.business.MetaAdAutomationBusiness;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.time.ZoneId;

@Scheduler
@RequiredArgsConstructor
public class MetaAdAutomationScheduler {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final MetaAdAutomationBusiness automation;

    @Scheduled(cron = "0 0 1 * * *", zone = "Asia/Seoul", scheduler = "metaAdTaskScheduler")
    public void dailyPerformanceCheck() {
        automation.evaluate(LocalDate.now(SEOUL));
    }

    @Scheduled(fixedDelay = 30_000, initialDelay = 10_000, scheduler = "metaAdTaskScheduler")
    public void publishAndCheckReview() {
        automation.progress();
    }
}
