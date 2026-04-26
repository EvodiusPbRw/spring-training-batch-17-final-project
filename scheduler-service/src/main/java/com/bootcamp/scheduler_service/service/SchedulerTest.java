package com.bootcamp.scheduler_service.service;

import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SchedulerTest {
    @PostConstruct
    // dipanggil sekali saat bean selesai dibuat & dependency injection selesai
    // @PostConstruct terjadi setelah Aware Interface
    // dan sebelum bean masuk fase Ready to Use
    public void init() {
        System.out.println("POST CONSTRUCT SCHEDULER TEST");
    }

    @Scheduled(cron = "${scheduler.test.cron}")
    // method ini dijadwalkan oleh Spring Scheduler
    public void testScheduler() {
        System.out.println("testScheduler");
    }
}
