package com.smarthospital.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HealthController
 *
 * Provides a simple liveness check endpoint used to verify that
 * the application started successfully and is reachable.
 *
 * Endpoint: GET /api/health
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    /**
     * GET /api/health
     *
     * @return 200 OK with a plain-text status message
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Smart Hospital Backend is running");
    }
}
