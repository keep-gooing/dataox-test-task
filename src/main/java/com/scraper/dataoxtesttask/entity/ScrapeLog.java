package com.scraper.dataoxtesttask.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "scrape_logs")
@Getter @Setter @NoArgsConstructor
public class ScrapeLog {
    public enum Status { RUNNING, SUCCESS, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(name = "jobs_fetched")
    private int jobsFetched;

    @Column(name = "jobs_created")
    private int jobsCreated;

    @Column(name = "jobs_updated")
    private int jobsUpdated;

    @Column(name = "jobs_deactivated")
    private int jobsDeactivated;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Status status;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    public ScrapeLog(LocalDateTime startedAt) {
        this.startedAt = startedAt;
        this.status = Status.RUNNING;
    }
}
