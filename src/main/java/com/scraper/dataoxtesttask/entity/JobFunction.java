package com.scraper.dataoxtesttask.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_functions")
@Getter @Setter @NoArgsConstructor
public class JobFunction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @ManyToMany(mappedBy = "jobFunctions")
    private List<Job> jobs = new ArrayList<>();

    public JobFunction(String name) {
        this.name = name;
    }
}
