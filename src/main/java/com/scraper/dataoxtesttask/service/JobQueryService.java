package com.scraper.dataoxtesttask.service;

import com.scraper.dataoxtesttask.dto.JobFilterRequest;
import com.scraper.dataoxtesttask.dto.JobResponseDto;
import com.scraper.dataoxtesttask.entity.Job;
import com.scraper.dataoxtesttask.mapper.JobMapper;
import com.scraper.dataoxtesttask.repository.JobRepository;
import com.scraper.dataoxtesttask.specification.JobSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobQueryService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("postedAt", "title", "lastSyncedAt");

    private final JobRepository jobRepository;
    private final JobMapper jobMapper;

    @Transactional(readOnly = true)
    public Page<JobResponseDto> findJobs(JobFilterRequest filter, int page, int pageSize) {
        if (pageSize > 100) pageSize = 100;
        Sort sort = buildSort(filter);
        Pageable pageable = PageRequest.of(page, pageSize, sort);
        Specification<Job> spec = JobSpecification.fromFilter(filter);
        return jobRepository.findAll(spec, pageable).map(jobMapper::toResponseDto);
    }

    private Sort buildSort(JobFilterRequest filter) {
        String field = SORTABLE_FIELDS.contains(filter.getSortBy()) ? filter.getSortBy() : "postedAt";
        Sort.Direction dir;
        try {
            dir = Sort.Direction.fromString(filter.getSortDirection());
        } catch (IllegalArgumentException e) {
            dir = Sort.Direction.DESC;
        }
        return Sort.by(dir, field);
    }
}
