package com.scraper.dataoxtesttask.repository;

import com.scraper.dataoxtesttask.entity.ScrapeLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScrapeLogRepository extends JpaRepository<ScrapeLog, Long> {
    Page<ScrapeLog> findAllByOrderByStartedAtDesc(Pageable pageable);
}