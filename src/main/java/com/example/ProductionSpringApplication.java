package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main Spring Boot application class for the production-grade application.
 * 
 * This application demonstrates various Spring Boot 3 features that need
 * to be migrated from Java 8 to Java 17, including:
 * - JPA with auditing
 * - Caching
 * - Async processing
 * - Transaction management
 * - Security
 * - REST APIs
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
@EnableAsync
@EnableTransactionManagement
public class ProductionSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductionSpringApplication.class, args);
    }
}