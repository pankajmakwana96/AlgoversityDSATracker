package com.dsaprep.api.controller;

import com.dsaprep.api.dto.request.ProgressRequest;
import com.dsaprep.api.dto.response.*;
import com.dsaprep.api.security.CurrentUser;
import com.dsaprep.api.security.UserPrincipal;
import com.dsaprep.api.service.ProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for user progress tracking
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/progress")
@RequiredArgsConstructor
@Tag(name = "Progress", description = "User progress tracking APIs")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER')")
public class ProgressController {

    private final ProgressService progressService;

    /**
     * Create or update progress for a question
     */
    @PostMapping
    @Operation(summary = "Create or update progress", description = "Track progress on a question")
    public ResponseEntity<ApiResponse<ProgressResponse>> createOrUpdateProgress(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody ProgressRequest request) {

        log.info("Creating/updating progress for user {} on question {}",
                currentUser.getId(), request.getQuestionId());

        ProgressResponse progress = progressService.createOrUpdateProgress(
                currentUser.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Progress saved successfully", progress));
    }

    /**
     * Get all progress for current user
     */
    @GetMapping
    @Operation(summary = "Get user progress", description = "Get all progress records for current user with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<ProgressResponse>>> getUserProgress(
            @CurrentUser UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("Fetching progress for user {} (page={}, size={})", currentUser.getId(), page, size);

        PagedResponse<ProgressResponse> progress = progressService.getUserProgress(
                currentUser.getId(), page, size);

        return ResponseEntity.ok(ApiResponse.success("Progress retrieved successfully", progress));
    }

    /**
     * Get dashboard statistics
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard", description = "Get comprehensive progress statistics and dashboard")
    public ResponseEntity<ApiResponse<ProgressDashboardResponse>> getDashboard(
            @CurrentUser UserPrincipal currentUser) {

        log.info("Fetching dashboard for user {}", currentUser.getId());

        ProgressDashboardResponse dashboard = progressService.getDashboard(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Dashboard retrieved successfully", dashboard));
    }

    /**
     * Get progress for specific question
     */
    @GetMapping("/question/{questionId}")
    @Operation(summary = "Get progress by question", description = "Get progress for a specific question")
    public ResponseEntity<ApiResponse<ProgressResponse>> getProgressByQuestion(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long questionId) {

        log.info("Fetching progress for user {} on question {}", currentUser.getId(), questionId);

        ProgressResponse progress = progressService.getProgressByQuestion(
                currentUser.getId(), questionId);

        return ResponseEntity.ok(ApiResponse.success("Progress retrieved successfully", progress));
    }

    /**
     * Update existing progress
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update progress", description = "Update existing progress record")
    public ResponseEntity<ApiResponse<ProgressResponse>> updateProgress(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ProgressRequest request) {

        log.info("Updating progress {} for user {}", id, currentUser.getId());

        ProgressResponse progress = progressService.updateProgress(
                currentUser.getId(), id, request);

        return ResponseEntity.ok(ApiResponse.success("Progress updated successfully", progress));
    }

    /**
     * Delete progress
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete progress", description = "Delete a progress record")
    public ResponseEntity<ApiResponse<Void>> deleteProgress(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long id) {

        log.info("Deleting progress {} for user {}", id, currentUser.getId());

        progressService.deleteProgress(currentUser.getId(), id);

        return ResponseEntity.ok(ApiResponse.success("Progress deleted successfully", null));
    }

    /**
     * Get user's solving streak
     */
    @GetMapping("/streak")
    @Operation(summary = "Get streak", description = "Get user's solving streak information")
    public ResponseEntity<ApiResponse<StreakResponse>> getStreak(
            @CurrentUser UserPrincipal currentUser) {

        log.info("Fetching streak for user {}", currentUser.getId());

        StreakResponse streak = progressService.getStreak(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Streak retrieved successfully", streak));
    }
}
