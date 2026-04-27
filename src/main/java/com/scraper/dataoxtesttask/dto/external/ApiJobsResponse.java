package com.scraper.dataoxtesttask.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiJobsResponse {
    private ApiResultsWrapper results;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ApiResultsWrapper {
        private List<ApiJobDto> jobs;
        private Integer count;
    }
}