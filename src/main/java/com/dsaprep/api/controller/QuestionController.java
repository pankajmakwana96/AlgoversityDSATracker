package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.PagedResponse;
import com.dsaprep.api.dto.response.QuestionResponse;
import com.dsaprep.api.entity.Difficulty;
import com.dsaprep.api.service.QuestionService;
import com.dsaprep.api.util.AppConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Question management
 */
@Slf4j
@RestController
@RequestMapping(AppConstants.API_V1 + "/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    /**
     * Get all questions with pagination
     * GET /api/v1/questions?page=0&size=20
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> getAllQuestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST request to get all questions - page: {}, size: {}", page, size);

        PagedResponse<QuestionResponse> questions = questionService.getAllQuestions(page, size);

        return ResponseEntity.ok(
                ApiResponse.<PagedResponse<QuestionResponse>>builder()
                        .success(true)
                        .data(questions)
                        .message("Questions retrieved successfully")
                        .build()
        );
    }

    /**
     * Get question by ID
     * GET /api/v1/questions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionResponse>> getQuestionById(@PathVariable Long id) {
        log.info("REST request to get question by ID: {}", id);

        QuestionResponse question = questionService.getQuestionById(id);

        return ResponseEntity.ok(
                ApiResponse.<QuestionResponse>builder()
                        .success(true)
                        .data(question)
                        .message("Question retrieved successfully")
                        .build()
        );
    }

    /**
     * Get questions by topic
     * GET /api/v1/questions/topic/{topicId}?page=0&size=20
     */
    @GetMapping("/topic/{topicId}")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> getQuestionsByTopic(
            @PathVariable Long topicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST request to get questions by topic ID: {}", topicId);

        PagedResponse<QuestionResponse> questions = questionService.getQuestionsByTopic(topicId, page, size);

        return ResponseEntity.ok(
                ApiResponse.<PagedResponse<QuestionResponse>>builder()
                        .success(true)
                        .data(questions)
                        .message("Questions retrieved successfully")
                        .build()
        );
    }

    /**
     * Get questions by pattern
     * GET /api/v1/questions/pattern/{patternId}?page=0&size=20
     */
    @GetMapping("/pattern/{patternId}")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> getQuestionsByPattern(
            @PathVariable Long patternId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST request to get questions by pattern ID: {}", patternId);

        PagedResponse<QuestionResponse> questions = questionService.getQuestionsByPattern(patternId, page, size);

        return ResponseEntity.ok(
                ApiResponse.<PagedResponse<QuestionResponse>>builder()
                        .success(true)
                        .data(questions)
                        .message("Questions retrieved successfully")
                        .build()
        );
    }

    /**
     * Get questions by difficulty
     * GET /api/v1/questions/difficulty/{difficulty}?page=0&size=20
     */
    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> getQuestionsByDifficulty(
            @PathVariable Difficulty difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST request to get questions by difficulty: {}", difficulty);

        PagedResponse<QuestionResponse> questions = questionService.getQuestionsByDifficulty(difficulty, page, size);

        return ResponseEntity.ok(
                ApiResponse.<PagedResponse<QuestionResponse>>builder()
                        .success(true)
                        .data(questions)
                        .message("Questions retrieved successfully")
                        .build()
        );
    }

    /**
     * Get questions by company
     * GET /api/v1/questions/company/{companyId}?page=0&size=20
     */
    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> getQuestionsByCompany(
            @PathVariable Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST request to get questions by company ID: {}", companyId);

        PagedResponse<QuestionResponse> questions = questionService.getQuestionsByCompany(companyId, page, size);

        return ResponseEntity.ok(
                ApiResponse.<PagedResponse<QuestionResponse>>builder()
                        .success(true)
                        .data(questions)
                        .message("Questions retrieved successfully")
                        .build()
        );
    }

    /**
     * Search questions by keyword
     * GET /api/v1/questions/search?keyword=array&page=0&size=20
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> searchQuestions(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST request to search questions with keyword: {}", keyword);

        PagedResponse<QuestionResponse> questions = questionService.searchQuestions(keyword, page, size);

        return ResponseEntity.ok(
                ApiResponse.<PagedResponse<QuestionResponse>>builder()
                        .success(true)
                        .data(questions)
                        .message("Questions retrieved successfully")
                        .build()
        );
    }
}
