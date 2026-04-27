package com.scraper.dataoxtesttask;

import com.scraper.dataoxtesttask.config.ScraperProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(ScraperProperties.class)
public class DataoxTestTaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(DataoxTestTaskApplication.class, args);
    }
}
