package com.scraper.dataoxtesttask.repository;

import com.scraper.dataoxtesttask.entity.JobFunction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobFunctionRepository extends JpaRepository<JobFunction, Long> {
    Optional<JobFunction> findByName(String name);
    List<JobFunction> findByNameIn(List<String> names);
}