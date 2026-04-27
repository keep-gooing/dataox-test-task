package com.scraper.dataoxtesttask.controller;

import com.scraper.dataoxtesttask.dto.ScrapeLogResponseDto;
import com.scraper.dataoxtesttask.mapper.JobMapper;
import com.scraper.dataoxtesttask.repository.ScrapeLogRepository;
import com.scraper.dataoxtesttask.service.JobSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scraper")
@RequiredArgsConstructor
public class ScraperController {
    private final JobSyncService jobSyncService;
    private final ScrapeLogRepository scrapeLogRepository;
    private final JobMapper jobMapper;

    @PostMapping("/sync")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void triggerSync() {
        new Thread(jobSyncService::runSync).start();
    }

    @GetMapping("/logs")
    public Page<ScrapeLogResponseDto> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return scrapeLogRepository
                .findAllByOrderByStartedAtDesc(PageRequest.of(page, size))
                .map(jobMapper::toScrapeLogDto);
    }
}
