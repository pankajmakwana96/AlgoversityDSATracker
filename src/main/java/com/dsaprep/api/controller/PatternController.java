package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.PatternResponse;
import com.dsaprep.api.service.PatternService;
import com.dsaprep.api.util.AppConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Pattern management
 */
@Slf4j
@RestController
@RequestMapping(AppConstants.API_V1 + "/patterns")
@RequiredArgsConstructor
public class PatternController {

    private final PatternService patternService;

    /**
     * Get all patterns
     * GET /api/v1/patterns
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PatternResponse>>> getAllPatterns() {
        log.info("REST request to get all patterns");

        List<PatternResponse> patterns = patternService.getAllPatterns();

        return ResponseEntity.ok(
                ApiResponse.<List<PatternResponse>>builder()
                        .success(true)
                        .data(patterns)
                        .message("Patterns retrieved successfully")
                        .build()
        );
    }

    /**
     * Get pattern by ID
     * GET /api/v1/patterns/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PatternResponse>> getPatternById(@PathVariable Long id) {
        log.info("REST request to get pattern by ID: {}", id);

        PatternResponse pattern = patternService.getPatternById(id);

        return ResponseEntity.ok(
                ApiResponse.<PatternResponse>builder()
                        .success(true)
                        .data(pattern)
                        .message("Pattern retrieved successfully")
                        .build()
        );
    }
}
