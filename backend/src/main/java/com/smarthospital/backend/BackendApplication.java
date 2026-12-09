package com.smarthospital.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Smart Hospital Appointment & Dynamic Queue System backend.
 *
 * @SpringBootApplication combines:
 *   - @Configuration       : marks this class as a source of bean definitions
 *   - @EnableAutoConfiguration : tells Spring Boot to auto-configure the application
 *   - @ComponentScan       : scans all sub-packages under com.smarthospital.backend
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
