package com.scraper.dataoxtesttask.specification;

import com.scraper.dataoxtesttask.dto.JobFilterRequest;
import com.scraper.dataoxtesttask.entity.Job;
import com.scraper.dataoxtesttask.entity.JobFunction;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.List;

public final class JobSpecification {
    private JobSpecification() {}

    public static Specification<Job> fromFilter(JobFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (Boolean.TRUE.equals(filter.getActiveOnly())) {
                predicates.add(cb.isTrue(root.get("active")));
            }

            if (!CollectionUtils.isEmpty(filter.getLocations())) {
                List<Predicate> locationOr = filter.getLocations().stream()
                        .map(loc -> cb.like(cb.lower(root.get("locations")), "%" + loc.toLowerCase() + "%"))
                        .toList();
                predicates.add(cb.or(locationOr.toArray(new Predicate[0])));
            }

            if (!CollectionUtils.isEmpty(filter.getCompanyNames())) {
                List<Predicate> companyOr = filter.getCompanyNames().stream()
                        .map(name -> cb.like(cb.lower(root.get("company").get("name")), "%" + name.toLowerCase() + "%"))
                        .toList();
                predicates.add(cb.or(companyOr.toArray(new Predicate[0])));
            }

            if (!CollectionUtils.isEmpty(filter.getTags())) {
                List<Predicate> tagOr = filter.getTags().stream()
                        .map(tag -> cb.like(cb.lower(root.get("tags")), "%" + tag.toLowerCase() + "%"))
                        .toList();
                predicates.add(cb.or(tagOr.toArray(new Predicate[0])));
            }

            if (!CollectionUtils.isEmpty(filter.getJobFunctions())) {
                query.distinct(true);
                Join<Job, JobFunction> fnJoin = root.join("jobFunctions", JoinType.LEFT);
                List<Predicate> fnOr = filter.getJobFunctions().stream()
                        .map(fn -> cb.like(cb.lower(fnJoin.get("name")), "%" + fn.toLowerCase() + "%"))
                        .toList();
                predicates.add(cb.or(fnOr.toArray(new Predicate[0])));
            }

            if (filter.getPostedFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("postedAt"), filter.getPostedFrom().atStartOfDay()));
            }
            if (filter.getPostedTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("postedAt"), filter.getPostedTo().atTime(23, 59, 59)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
