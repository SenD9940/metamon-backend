package com.orinan.api.domain.metaad.scheduler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class MetaAdTaskConfig {

    @Bean
    public ThreadPoolTaskScheduler metaAdTaskScheduler() {
        var scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(2);
        scheduler.setThreadNamePrefix("meta-ad-");
        return scheduler;
    }
}
