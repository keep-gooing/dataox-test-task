package com.scraper.dataoxtesttask.service;

import com.scraper.dataoxtesttask.client.TechstarsApiClient;
import com.scraper.dataoxtesttask.dto.external.ApiJobFunctionsResponse;
import com.scraper.dataoxtesttask.entity.JobFunction;
import com.scraper.dataoxtesttask.repository.JobFunctionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobFunctionService {
    private final TechstarsApiClient apiClient;
    private final JobFunctionRepository jobFunctionRepository;

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void loadJobFunctionsOnStartup() {
        try {
            log.info("Loading job functions from API...");
            ApiJobFunctionsResponse response = apiClient.fetchJobFunctions();
            List<String> names = extractNames(response);
            if (names.isEmpty()) { log.warn("Got empty job functions list from API"); return; }

            int created = 0;
            for (String name : names) {
                if (jobFunctionRepository.findByName(name).isEmpty()) {
                    jobFunctionRepository.save(new JobFunction(name));
                    created++;
                }
            }
            log.info("Job functions: {} total, {} new", names.size(), created);
        } catch (Exception e) {
            log.error("Failed to load job functions: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<JobFunction> findAll() {
        return jobFunctionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<JobFunction> resolveByNames(List<String> names) {
        if (names == null || names.isEmpty()) return Collections.emptyList();
        return jobFunctionRepository.findByNameIn(names);
    }

    private List<String> extractNames(ApiJobFunctionsResponse response) {
        if (response == null || response.getResults() == null
                || response.getResults().getJobFunctions() == null) return Collections.emptyList();
        return response.getResults().getJobFunctions();
    }
}
