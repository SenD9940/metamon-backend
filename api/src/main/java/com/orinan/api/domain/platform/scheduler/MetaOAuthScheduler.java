package com.orinan.api.domain.platform.scheduler;

import com.orinan.api.common.annotation.Scheduler;
import com.orinan.api.domain.platform.service.MetaOAuthFlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Scheduler
@RequiredArgsConstructor
public class MetaOAuthScheduler {

    private final MetaOAuthFlowService flows;

    @Scheduled(initialDelay = 600_000, fixedDelay = 600_000)
    public void removeExpiredFlows() {
        flows.deleteExpired(LocalDateTime.now(ZoneOffset.UTC));
    }
}
