package com.scraper.dataoxtesttask.mapper;

import com.scraper.dataoxtesttask.dto.JobResponseDto;
import com.scraper.dataoxtesttask.dto.ScrapeLogResponseDto;
import com.scraper.dataoxtesttask.entity.Job;
import com.scraper.dataoxtesttask.entity.JobFunction;
import com.scraper.dataoxtesttask.entity.ScrapeLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface JobMapper {
    @Mapping(target = "companyName",    source = "company.name")
    @Mapping(target = "companyLogoUrl", source = "company.logoUrl")
    @Mapping(target = "companyUrl",     source = "company.organizationUrl")
    @Mapping(target = "locations",      source = "locations",    qualifiedByName = "splitCsv")
    @Mapping(target = "tags",           source = "tags",         qualifiedByName = "splitCsv")
    @Mapping(target = "jobFunctions",   source = "jobFunctions", qualifiedByName = "funcNames")
    JobResponseDto toResponseDto(Job job);

    ScrapeLogResponseDto toScrapeLogDto(ScrapeLog scrapeLog);

    @Named("splitCsv")
    default List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) return Collections.emptyList();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Named("funcNames")
    default List<String> funcNames(List<JobFunction> functions) {
        if (functions == null) return Collections.emptyList();
        return functions.stream().map(JobFunction::getName).collect(Collectors.toList());
    }
}
