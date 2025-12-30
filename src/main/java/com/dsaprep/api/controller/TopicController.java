package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.TopicResponse;
import com.dsaprep.api.service.TopicService;
import com.dsaprep.api.util.AppConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Topic management
 */
@Slf4j
@RestController
@RequestMapping(AppConstants.API_V1 + "/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    /**
     * Get all topics
     * GET /api/v1/topics
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TopicResponse>>> getAllTopics() {
        log.info("REST request to get all topics");

        List<TopicResponse> topics = topicService.getAllTopics();

        return ResponseEntity.ok(
                ApiResponse.<List<TopicResponse>>builder()
                        .success(true)
                        .data(topics)
                        .message("Topics retrieved successfully")
                        .build()
        );
    }

    /**
     * Get topic by ID
     * GET /api/v1/topics/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TopicResponse>> getTopicById(@PathVariable Long id) {
        log.info("REST request to get topic by ID: {}", id);

        TopicResponse topic = topicService.getTopicById(id);

        return ResponseEntity.ok(
                ApiResponse.<TopicResponse>builder()
                        .success(true)
                        .data(topic)
                        .message("Topic retrieved successfully")
                        .build()
        );
    }
}
