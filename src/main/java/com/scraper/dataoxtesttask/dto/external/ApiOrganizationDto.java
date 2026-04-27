package com.scraper.dataoxtesttask.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiOrganizationDto {
    private String name;
    private String slug;

    @JsonProperty("logo_url")
    private String logoUrl;

    @JsonProperty("industry_tags")
    private List<String> industryTags;

    @JsonProperty("topics")
    private List<String> topics;
}
