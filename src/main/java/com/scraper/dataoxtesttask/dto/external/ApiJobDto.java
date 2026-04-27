package com.scraper.dataoxtesttask.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiJobDto {
    private Long id;
    private String title;
    private String slug;

    @JsonProperty("url")
    private String applyUrl;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("has_description")
    private boolean hasDescription;

    private List<String> locations;

    @JsonProperty("job_functions")
    private List<String> jobFunctions;

    private ApiOrganizationDto organization;
}
