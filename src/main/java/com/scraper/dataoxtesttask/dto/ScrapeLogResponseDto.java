package com.scraper.dataoxtesttask.dto;

import com.scraper.dataoxtesttask.entity.ScrapeLog;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class ScrapeLogResponseDto {
    private Long id;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private int jobsFetched;
    private int jobsCreated;
    private int jobsUpdated;
    private int jobsDeactivated;
    private ScrapeLog.Status status;
    private String errorMessage;
}
