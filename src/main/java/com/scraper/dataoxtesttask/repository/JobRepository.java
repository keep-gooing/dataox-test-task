package com.scraper.dataoxtesttask.repository;

import com.scraper.dataoxtesttask.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    Optional<Job> findByExternalId(Long externalId);

    @Query("SELECT j.externalId FROM Job j WHERE j.active = true")
    Set<Long> findAllActiveExternalIds();

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Job j SET j.active = false WHERE j.externalId IN :externalIds")
    void deactivateByExternalIds(@Param("externalIds") List<Long> externalIds);
}