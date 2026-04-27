package com.scraper.dataoxtesttask.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class JobFilterRequest {
    private List<String> locations;
    private List<String> jobFunctions;
    private List<String> companyNames;
    private List<String> tags;

    private Boolean activeOnly = true;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate postedFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate postedTo;

    private String sortBy = "postedAt";
    private String sortDirection = "DESC";
}
