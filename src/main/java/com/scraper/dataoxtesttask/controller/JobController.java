package com.scraper.dataoxtesttask.controller;

import com.scraper.dataoxtesttask.dto.JobFilterRequest;
import com.scraper.dataoxtesttask.dto.JobResponseDto;
import com.scraper.dataoxtesttask.service.JobQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobQueryService jobQueryService;

    @GetMapping
    public Page<JobResponseDto> getJobs(
            @ModelAttribute JobFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return jobQueryService.findJobs(filter, page, size);
    }
}
