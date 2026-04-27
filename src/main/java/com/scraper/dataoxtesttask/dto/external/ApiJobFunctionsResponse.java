package com.scraper.dataoxtesttask.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiJobFunctionsResponse {
    private ApiJobFunctionsResult results;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ApiJobFunctionsResult {
        @JsonProperty("job_functions")
        private List<String> jobFunctions;
    }
}
