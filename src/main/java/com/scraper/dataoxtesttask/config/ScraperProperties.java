package com.scraper.dataoxtesttask.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "scraper.api")
@Getter
@Setter
public class ScraperProperties {
    private String baseUrl;
    private String jobsEndpoint;
    private String jobFunctionsEndpoint;
    private int hitsPerPage = 50;
    private int maxPages = 100;
    private int threadPoolSize = 6;
    private int timeoutMinutes = 15;
}