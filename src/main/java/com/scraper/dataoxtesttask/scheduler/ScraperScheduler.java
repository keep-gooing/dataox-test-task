package com.scraper.dataoxtesttask.scheduler;

import com.scraper.dataoxtesttask.service.JobSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScraperScheduler {
    private final JobSyncService jobSyncService;

    @Scheduled(cron = "${scraper.schedule.cron:0 0 3 * * ?}")
    public void scheduledSync() {
        log.info("Scheduled sync started");
        jobSyncService.runSync();
    }
}
