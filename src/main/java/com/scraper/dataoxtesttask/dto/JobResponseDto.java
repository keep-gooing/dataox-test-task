package com.scraper.dataoxtesttask.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class JobResponseDto {
    private Long id;
    private Long externalId;
    private String title;
    private String jobPageUrl;
    private String applyUrl;
    private String description;
    private List<String> locations;
    private String companyName;
    private String companyLogoUrl;
    private String companyUrl;
    private List<String> jobFunctions;
    private List<String> tags;
    private LocalDateTime postedAt;
    private boolean active;
}
