package com.bootcamp.scheduler_service.service;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        value = "scheduler.test.enabled",
        havingValue = "true"
)
// nilai property yang harus cocok
// agar bean dibuat oleh Spring
public class ConditionalScheduler {
    @PostConstruct
    public void init() {
        System.out.println("POST CONSTRUCT CONDITIONAL SCHEDULER TEST");
    }

    @Scheduled(cron = "${scheduler.test.cron}")
    public void testScheduler() {
        System.out.println("Conditional scheduler");
    }
}