package com.scraper.dataoxtesttask.service;

import com.scraper.dataoxtesttask.client.HtmlDescriptionFetcher;
import com.scraper.dataoxtesttask.client.TechstarsApiClient;
import com.scraper.dataoxtesttask.config.ScraperProperties;
import com.scraper.dataoxtesttask.dto.external.ApiJobDto;
import com.scraper.dataoxtesttask.dto.external.ApiJobsResponse;
import com.scraper.dataoxtesttask.dto.external.ApiOrganizationDto;
import com.scraper.dataoxtesttask.entity.Company;
import com.scraper.dataoxtesttask.entity.Job;
import com.scraper.dataoxtesttask.entity.ScrapeLog;
import com.scraper.dataoxtesttask.repository.JobRepository;
import com.scraper.dataoxtesttask.repository.ScrapeLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobSyncService {
    private final TechstarsApiClient apiClient;
    private final HtmlDescriptionFetcher htmlFetcher;
    private final CompanyService companyService;
    private final JobFunctionService jobFunctionService;
    private final JobRepository jobRepository;
    private final ScrapeLogRepository scrapeLogRepository;
    private final ScraperProperties scraperProperties;

    private static final String JOB_PAGE_URL_TEMPLATE =
            "https://jobs.techstars.com/companies/%s/jobs/%s";

    public void runSync() {
        ScrapeLog scrapeLog = scrapeLogRepository.save(new ScrapeLog(LocalDateTime.now()));
        AtomicInteger created = new AtomicInteger(0);
        AtomicInteger updated = new AtomicInteger(0);

        try {
            log.info("Starting job sync...");

            List<ApiJobDto> allJobs = fetchAllJobsConcurrently();
            scrapeLog.setJobsFetched(allJobs.size());
            log.info("Fetched {} jobs from API", allJobs.size());

            Set<Long> fetchedIds = allJobs.stream()
                    .map(ApiJobDto::getId)
                    .collect(Collectors.toSet());

            enrichAndUpsertConcurrently(allJobs, created, updated);

            scrapeLog.setJobsDeactivated(0);
            scrapeLog.setJobsCreated(created.get());
            scrapeLog.setJobsUpdated(updated.get());
            scrapeLog.setStatus(ScrapeLog.Status.SUCCESS);
            scrapeLog.setFinishedAt(LocalDateTime.now());

            log.info("Sync done: {} created, {} updated",
                    created.get(), updated.get());

        } catch (Exception e) {
            log.error("Sync failed: {}", e.getMessage(), e);
            scrapeLog.setStatus(ScrapeLog.Status.FAILED);
            scrapeLog.setErrorMessage(e.getMessage());
            scrapeLog.setFinishedAt(LocalDateTime.now());
        } finally {
            scrapeLogRepository.save(scrapeLog);
        }
    }

    private List<ApiJobDto> fetchAllJobsConcurrently() {
        int hitsPerPage     = scraperProperties.getHitsPerPage();
        int maxPages        = scraperProperties.getMaxPages();
        int poolSize        = scraperProperties.getThreadPoolSize();
        int timeoutMinutes  = scraperProperties.getTimeoutMinutes();

        Set<Long> seenIds   = ConcurrentHashMap.newKeySet();
        List<ApiJobDto> all = Collections.synchronizedList(new ArrayList<>());
        ExecutorService ex  = Executors.newFixedThreadPool(poolSize);

        try {
            List<CompletableFuture<Void>> futures = IntStream.range(0, maxPages)
                    .mapToObj(page -> CompletableFuture.runAsync(() -> {
                        try {
                            ApiJobsResponse resp = apiClient.fetchJobsPage(page, hitsPerPage, "");
                            if (resp == null || resp.getResults() == null
                                    || resp.getResults().getJobs() == null
                                    || resp.getResults().getJobs().isEmpty()) return;

                            for (ApiJobDto job : resp.getResults().getJobs()) {
                                if (job.getId() != null && seenIds.add(job.getId())) all.add(job);
                            }
                        } catch (Exception e) {
                            log.warn("Failed to fetch page {}: {}", page, e.getMessage());
                        }
                    }, ex))
                    .collect(Collectors.toList());

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .get(timeoutMinutes, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("Error during page fetching: {}", e.getMessage(), e);
        } finally {
            ex.shutdown();
        }
        return all;
    }

    private void enrichAndUpsertConcurrently(List<ApiJobDto> jobs,
                                             AtomicInteger created,
                                             AtomicInteger updated) {
        ExecutorService ex = Executors.newFixedThreadPool(scraperProperties.getThreadPoolSize());
        try {
            List<CompletableFuture<Void>> futures = jobs.stream()
                    .map(apiJob -> CompletableFuture.runAsync(() -> {
                        try {
                            String desc = apiJob.isHasDescription() ? fetchDescriptionSafely(apiJob) : "";
                            upsertJob(apiJob, desc, created, updated);
                        } catch (Exception e) {
                            log.warn("Failed to process job {}: {}", apiJob.getId(), e.getMessage());
                        }
                    }, ex))
                    .collect(Collectors.toList());

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .get(scraperProperties.getTimeoutMinutes(), TimeUnit.MINUTES);
        } catch (Exception e) {
            log.error("Error during enrichment: {}", e.getMessage(), e);
        } finally {
            ex.shutdown();
        }
    }

    private String fetchDescriptionSafely(ApiJobDto apiJob) {
        try {
            ApiOrganizationDto org = apiJob.getOrganization();
            if (org == null || org.getSlug() == null || apiJob.getSlug() == null) return "";
            String pageUrl = String.format(JOB_PAGE_URL_TEMPLATE, org.getSlug(), apiJob.getSlug());
            return htmlFetcher.fetchDescription(pageUrl);
        } catch (Exception e) {
            log.debug("Could not fetch description for job {}: {}", apiJob.getId(), e.getMessage());
            return "";
        }
    }

    @Transactional
    protected void upsertJob(ApiJobDto apiJob, String description,
                             AtomicInteger created, AtomicInteger updated) {
        ApiOrganizationDto org = apiJob.getOrganization();
        if (org == null) return;

        Company company = companyService.getOrCreate(
                org.getSlug(), org.getName(), org.getLogoUrl(),
                org.getSlug() != null ? "https://jobs.techstars.com/organizations/" + org.getSlug() : null);

        Optional<Job> existing = jobRepository.findByExternalId(apiJob.getId());
        if (existing.isPresent()) {
            updateJob(existing.get(), apiJob, company, description);
            updated.incrementAndGet();
        } else {
            createJob(apiJob, company, description);
            created.incrementAndGet();
        }
    }

    private void createJob(ApiJobDto apiJob, Company company, String description) {
        Job job = new Job();
        job.setExternalId(apiJob.getId());
        job.setCompany(company);
        applyApiData(job, apiJob, description);
        job.setActive(true);
        job.setLastSyncedAt(LocalDateTime.now());
        jobRepository.save(job);
    }

    private void updateJob(Job job, ApiJobDto apiJob, Company company, String description) {
        job.setCompany(company);
        applyApiData(job, apiJob, description);
        job.setActive(true);
        job.setLastSyncedAt(LocalDateTime.now());
        jobRepository.save(job);
    }

    private void applyApiData(Job job, ApiJobDto apiJob, String description) {
        ApiOrganizationDto org = apiJob.getOrganization();
        job.setTitle(apiJob.getTitle());
        job.setApplyUrl(apiJob.getApplyUrl());
        job.setDescription(description);

        if (org != null && org.getSlug() != null && apiJob.getSlug() != null) {
            job.setJobPageUrl(String.format(JOB_PAGE_URL_TEMPLATE, org.getSlug(), apiJob.getSlug()));
        }
        if (apiJob.getCreatedAt() != null) {
            job.setPostedAt(Instant.ofEpochSecond(apiJob.getCreatedAt())
                    .atZone(ZoneOffset.UTC).toLocalDateTime());
        }
        if (apiJob.getLocations() != null) {
            job.setLocations(String.join(",", apiJob.getLocations()));
        }

        List<String> tagList = new ArrayList<>();
        if (org != null) {
            if (org.getIndustryTags() != null) tagList.addAll(org.getIndustryTags());
            if (org.getTopics() != null)       tagList.addAll(org.getTopics());
        }
        job.setTags(tagList.stream().distinct().collect(Collectors.joining(",")));

        List<String> fnNames = apiJob.getJobFunctions();
        if (fnNames != null && !fnNames.isEmpty()) {
            job.setJobFunctions(jobFunctionService.resolveByNames(fnNames));
        }
    }

    @Transactional
    public int deactivateStaleJobs(Set<Long> currentIds) {
        Set<Long> activeIds = jobRepository.findAllActiveExternalIds();
        List<Long> toDeactivate = activeIds.stream()
                .filter(id -> !currentIds.contains(id))
                .toList();
        if (!toDeactivate.isEmpty()) {
            jobRepository.deactivateByExternalIds(toDeactivate);
            log.info("Deactivated {} stale jobs", toDeactivate.size());
        }
        return toDeactivate.size();
    }
}
