package com.orinan.api.domain.studio.scheduler;

import com.orinan.api.common.annotation.Scheduler;
import com.orinan.api.domain.studio.service.DraftImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;

@Scheduler
@RequiredArgsConstructor
public class DraftImageScheduler {

    private final DraftImageService draftImageService;

    @Scheduled(initialDelay = 600_000, fixedDelay = 600_000)
    public void removeExpiredPreviews() {
        draftImageService.deleteExpired(LocalDateTime.now());
    }
}
