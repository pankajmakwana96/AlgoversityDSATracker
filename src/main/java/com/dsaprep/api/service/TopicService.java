package com.dsaprep.api.service;

import com.dsaprep.api.dto.response.TopicResponse;
import com.dsaprep.api.entity.Topic;
import com.dsaprep.api.exception.ResourceNotFoundException;
import com.dsaprep.api.repository.QuestionRepository;
import com.dsaprep.api.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Topic management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;

    /**
     * Get all topics with question counts
     */
    @Cacheable(value = "topics:all", unless = "#result == null || #result.isEmpty()")
    @Transactional(readOnly = true)
    public List<TopicResponse> getAllTopics() {
        log.info("Fetching all topics");

        List<Topic> topics = topicRepository.findAllByActiveOrderByDisplayOrder(true);

        return topics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get topic by ID
     */
    @Cacheable(value = "topics:detail", key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public TopicResponse getTopicById(Long id) {
        log.info("Fetching topic by ID: {}", id);

        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with ID: " + id));

        return convertToResponse(topic);
    }

    /**
     * Convert Topic entity to TopicResponse DTO
     */
    private TopicResponse convertToResponse(Topic topic) {
        // Count questions for this topic
        Long questionCount = questionRepository.countByTopicIdAndIsActiveTrue(topic.getId());

        return TopicResponse.builder()
                .id(topic.getId())
                .name(topic.getName())
                .description(topic.getDescription())
                .displayOrder(topic.getDisplayOrder())
                .questionCount(questionCount)
                .build();
    }
}
