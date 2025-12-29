package com.dsaprep.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main Spring Boot Application class for DSA Prep API
 *
 * This application provides a comprehensive REST API for a DSA Interview Preparation platform,
 * featuring user authentication, progress tracking, and extensive question cataloging.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
public class DsaPrepApplication {

    public static void main(String[] args) {
        SpringApplication.run(DsaPrepApplication.class, args);
    }
}
