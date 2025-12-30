package com.dsaprep.api.service;

import com.dsaprep.api.dto.response.PatternResponse;
import com.dsaprep.api.entity.Pattern;
import com.dsaprep.api.exception.ResourceNotFoundException;
import com.dsaprep.api.repository.PatternRepository;
import com.dsaprep.api.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Pattern management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PatternService {

    private final PatternRepository patternRepository;
    private final QuestionRepository questionRepository;

    /**
     * Get all patterns with question counts
     */
    @Cacheable(value = "patterns:all", unless = "#result == null || #result.isEmpty()")
    @Transactional(readOnly = true)
    public List<PatternResponse> getAllPatterns() {
        log.info("Fetching all patterns");

        List<Pattern> patterns = patternRepository.findAllByActiveOrderByDisplayOrder(true);

        return patterns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get pattern by ID
     */
    @Cacheable(value = "patterns:detail", key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public PatternResponse getPatternById(Long id) {
        log.info("Fetching pattern by ID: {}", id);

        Pattern pattern = patternRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pattern not found with ID: " + id));

        return convertToResponse(pattern);
    }

    /**
     * Convert Pattern entity to PatternResponse DTO
     */
    private PatternResponse convertToResponse(Pattern pattern) {
        // Count questions for this pattern
        Long questionCount = questionRepository.countByPatternIdAndIsActiveTrue(pattern.getId());

        return PatternResponse.builder()
                .id(pattern.getId())
                .name(pattern.getName())
                .description(pattern.getDescription())
                .displayOrder(pattern.getDisplayOrder())
                .questionCount(questionCount)
                .build();
    }
}
