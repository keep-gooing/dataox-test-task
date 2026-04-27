package com.scraper.dataoxtesttask.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jobs")
@Getter @Setter @NoArgsConstructor
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true)
    private Long externalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(name = "job_page_url", length = 1000)
    private String jobPageUrl;

    @Column(name = "apply_url", length = 1000)
    private String applyUrl;

    @Column(columnDefinition = "longtext")
    private String description;

    @Column(columnDefinition = "text")
    private String locations;

    @Column(columnDefinition = "text")
    private String tags;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "jobs_job_functions",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "job_function_id")
    )
    private List<JobFunction> jobFunctions = new ArrayList<>();
}
