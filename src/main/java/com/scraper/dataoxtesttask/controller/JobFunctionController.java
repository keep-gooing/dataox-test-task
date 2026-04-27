package com.scraper.dataoxtesttask.controller;

import com.scraper.dataoxtesttask.entity.JobFunction;
import com.scraper.dataoxtesttask.service.JobFunctionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/job-functions")
@RequiredArgsConstructor
public class JobFunctionController {
    private final JobFunctionService jobFunctionService;

    @GetMapping
    public List<String> getJobFunctions() {
        return jobFunctionService.findAll().stream().map(JobFunction::getName).toList();
    }
}
