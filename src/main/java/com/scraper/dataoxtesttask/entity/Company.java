package com.scraper.dataoxtesttask.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter @Setter @NoArgsConstructor
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_slug", nullable = false, unique = true)
    private String externalSlug;

    @Column(nullable = false)
    private String name;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "organization_url", length = 500)
    private String organizationUrl;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Job> jobs = new ArrayList<>();

    public Company(String externalSlug, String name, String logoUrl, String organizationUrl) {
        this.externalSlug = externalSlug;
        this.name = name;
        this.logoUrl = logoUrl;
        this.organizationUrl = organizationUrl;
    }
}
