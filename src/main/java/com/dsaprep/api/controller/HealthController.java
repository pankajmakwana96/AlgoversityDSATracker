package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.util.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for health check endpoints
 */
@Slf4j
@RestController
@RequestMapping(AppConstants.API_V1 + "/health")
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {

    /**
     * Basic health check endpoint
     */
    @GetMapping
    @Operation(
            summary = "Health check",
            description = "Check if the API is running and responsive"
    )
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("service", "DSA Prep API");
        health.put("version", "1.0.0");

        ApiResponse<Map<String, Object>> response = ApiResponse.success(health);

        return ResponseEntity.ok(response);
    }

    /**
     * Readiness check endpoint
     */
    @GetMapping("/ready")
    @Operation(
            summary = "Readiness check",
            description = "Check if the API is ready to accept requests"
    )
    public ResponseEntity<ApiResponse<Map<String, Object>>> readinessCheck() {
        Map<String, Object> readiness = new HashMap<>();
        readiness.put("ready", true);
        readiness.put("timestamp", LocalDateTime.now());

        ApiResponse<Map<String, Object>> response = ApiResponse.success(readiness);

        return ResponseEntity.ok(response);
    }
}
