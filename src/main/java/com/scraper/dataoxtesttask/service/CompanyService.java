package com.scraper.dataoxtesttask.service;

import com.scraper.dataoxtesttask.entity.Company;
import com.scraper.dataoxtesttask.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyService {
    private final CompanyRepository companyRepository;

    @Transactional
    public Company getOrCreate(String slug, String name, String logoUrl, String orgUrl) {
        return companyRepository.findByExternalSlug(slug)
                .map(c -> syncChanges(c, name, logoUrl, orgUrl))
                .orElseGet(() -> companyRepository.save(new Company(slug, name, logoUrl, orgUrl)));
    }

    private Company syncChanges(Company company, String name, String logoUrl, String orgUrl) {
        boolean dirty = false;
        if (name != null && !name.equals(company.getName())) { company.setName(name); dirty = true; }
        if (logoUrl != null && !logoUrl.equals(company.getLogoUrl())) { company.setLogoUrl(logoUrl); dirty = true; }
        if (orgUrl != null && !orgUrl.equals(company.getOrganizationUrl())) { company.setOrganizationUrl(orgUrl); dirty = true; }
        return dirty ? companyRepository.save(company) : company;
    }
}