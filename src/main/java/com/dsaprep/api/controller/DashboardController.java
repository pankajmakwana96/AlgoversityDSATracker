package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.PagedResponse;
import com.dsaprep.api.dto.response.QuestionResponse;
import com.dsaprep.api.entity.Difficulty;
import com.dsaprep.api.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for dashboard UI and dashboard API endpoints
 */
@Slf4j
@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard UI and APIs for visualizing questions")
public class DashboardController {

    private final QuestionService questionService;

    /**
     * Serve the dashboard HTML page
     */
    @GetMapping
    public String getDashboard(Model model) {
        log.info("Dashboard page requested");
        return "dashboard";
    }

    /**
     * API endpoint for fetching questions with combined filters
     * Supports simultaneous filtering by topic, pattern, company, difficulty, and keyword
     */
    @GetMapping("/api/questions")
    @ResponseBody
    @Operation(
        summary = "Get questions with combined filters",
        description = "Fetch paginated questions with optional filters for topic, difficulty, pattern, company, and search keyword. " +
                     "Multiple filters can be applied simultaneously (e.g., topic=1&pattern=5&difficulty=HARD). " +
                     "Questions are sorted by pattern learning progression unless a keyword search is active."
    )
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> getQuestions(
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long patternId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        try {
            // Parse difficulty if provided
            Difficulty difficultyEnum = null;
            if (difficulty != null && !difficulty.trim().isEmpty()) {
                try {
                    difficultyEnum = Difficulty.valueOf(difficulty.toUpperCase());
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("Invalid difficulty: " + difficulty + ". Valid values are: EASY, MEDIUM, HARD", "INVALID_DIFFICULTY"));
                }
            }

            // Check if any filters are applied
            boolean hasFilters = topicId != null || patternId != null || companyId != null ||
                                difficultyEnum != null || (keyword != null && !keyword.trim().isEmpty());

            PagedResponse<QuestionResponse> questions;

            if (hasFilters) {
                // Use combined filtering with JPA Specifications
                questions = questionService.getQuestionsWithFilters(
                        topicId, patternId, companyId, difficultyEnum, keyword, page, size
                );
            } else {
                // No filters: return all questions sorted by pattern learning progression
                questions = questionService.getAllQuestions(page, size);
            }

            return ResponseEntity.ok(ApiResponse.success("Questions retrieved successfully", questions));

        } catch (Exception e) {
            log.error("Error retrieving questions with filters", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to retrieve questions: " + e.getMessage(), "QUERY_ERROR"));
        }
    }

    /**
     * API endpoint for dashboard statistics
     */
    @GetMapping("/api/stats")
    @ResponseBody
    @Operation(
        summary = "Get dashboard statistics",
        description = "Fetch overall statistics about questions, topics, patterns, and companies"
    )
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try {
            // Get all questions to calculate statistics (max page size)
            PagedResponse<QuestionResponse> allQuestions = questionService.getAllQuestions(0, 10000);

            long totalQuestions = allQuestions.getTotalElements();
            long easyCount = allQuestions.getContent().stream()
                    .filter(q -> q.getDifficulty() == Difficulty.EASY)
                    .count();
            long mediumCount = allQuestions.getContent().stream()
                    .filter(q -> q.getDifficulty() == Difficulty.MEDIUM)
                    .count();
            long hardCount = allQuestions.getContent().stream()
                    .filter(q -> q.getDifficulty() == Difficulty.HARD)
                    .count();

            // Count unique topics
            long uniqueTopics = allQuestions.getContent().stream()
                    .flatMap(q -> q.getTopics().stream())
                    .map(QuestionResponse.TopicInfo::getName)
                    .distinct()
                    .count();

            // Count unique patterns
            long uniquePatterns = allQuestions.getContent().stream()
                    .filter(q -> q.getPatternName() != null)
                    .map(QuestionResponse::getPatternName)
                    .distinct()
                    .count();

            // Count unique companies
            long uniqueCompanies = allQuestions.getContent().stream()
                    .flatMap(q -> q.getCompanies().stream())
                    .map(QuestionResponse.CompanyInfo::getName)
                    .distinct()
                    .count();

            stats.put("totalQuestions", totalQuestions);
            stats.put("easyCount", easyCount);
            stats.put("mediumCount", mediumCount);
            stats.put("hardCount", hardCount);
            stats.put("uniqueTopics", uniqueTopics);
            stats.put("uniquePatterns", uniquePatterns);
            stats.put("uniqueCompanies", uniqueCompanies);

            // Calculate percentages
            stats.put("easyPercentage", totalQuestions > 0 ? (easyCount * 100.0 / totalQuestions) : 0);
            stats.put("mediumPercentage", totalQuestions > 0 ? (mediumCount * 100.0 / totalQuestions) : 0);
            stats.put("hardPercentage", totalQuestions > 0 ? (hardCount * 100.0 / totalQuestions) : 0);

            return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", stats));

        } catch (Exception e) {
            log.error("Error calculating statistics", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to calculate statistics: " + e.getMessage(), "STATS_ERROR"));
        }
    }
}
