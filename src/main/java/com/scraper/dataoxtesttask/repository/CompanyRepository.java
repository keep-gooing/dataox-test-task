package com.scraper.dataoxtesttask.repository;

import com.scraper.dataoxtesttask.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByExternalSlug(String externalSlug);
}