package com.dsaprep.api.service;

import com.dsaprep.api.dto.response.PagedResponse;
import com.dsaprep.api.dto.response.QuestionResponse;
import com.dsaprep.api.entity.Difficulty;
import com.dsaprep.api.entity.Question;
import com.dsaprep.api.exception.ResourceNotFoundException;
import com.dsaprep.api.repository.QuestionRepository;
import com.dsaprep.api.specification.QuestionSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Question management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;

    /**
     * Get all questions with pagination
     * Questions are sorted by pattern display order (learning progression),
     * then by difficulty (EASY -> MEDIUM -> HARD)
     */
    @Cacheable(value = "questions:all", key = "#page + '-' + #size", unless = "#result == null")
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> getAllQuestions(int page, int size) {
        log.info("Fetching all questions - page: {}, size: {}", page, size);

        // Use unsorted Pageable since sorting is handled in the query
        Pageable pageable = PageRequest.of(page, size);
        Page<Question> questionPage = questionRepository.findAllActiveOrderedByPattern(pageable);

        return convertToPagedResponse(questionPage);
    }

    /**
     * Get questions by topic
     */
    @Cacheable(value = "questions:topic", key = "#topicId + '-' + #page + '-' + #size", unless = "#result == null")
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> getQuestionsByTopic(Long topicId, int page, int size) {
        log.info("Fetching questions by topic ID: {}", topicId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Question> questionPage = questionRepository.findByTopicIdAndIsActiveTrue(topicId, pageable);

        return convertToPagedResponse(questionPage);
    }

    /**
     * Get questions by pattern
     */
    @Cacheable(value = "questions:pattern", key = "#patternId + '-' + #page + '-' + #size", unless = "#result == null")
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> getQuestionsByPattern(Long patternId, int page, int size) {
        log.info("Fetching questions by pattern ID: {}", patternId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Question> questionPage = questionRepository.findByPatternIdAndIsActiveTrue(patternId, pageable);

        return convertToPagedResponse(questionPage);
    }

    /**
     * Get questions by difficulty
     */
    @Cacheable(value = "questions:difficulty", key = "#difficulty + '-' + #page + '-' + #size", unless = "#result == null")
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> getQuestionsByDifficulty(Difficulty difficulty, int page, int size) {
        log.info("Fetching questions by difficulty: {}", difficulty);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Question> questionPage = questionRepository.findByDifficultyAndIsActiveTrue(difficulty, pageable);

        return convertToPagedResponse(questionPage);
    }

    /**
     * Get questions by company
     */
    @Cacheable(value = "questions:company", key = "#companyId + '-' + #page + '-' + #size", unless = "#result == null")
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> getQuestionsByCompany(Long companyId, int page, int size) {
        log.info("Fetching questions by company ID: {}", companyId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Question> questionPage = questionRepository.findByCompanyId(companyId, pageable);

        return convertToPagedResponse(questionPage);
    }

    /**
     * Search questions by title
     */
    @Cacheable(value = "questions:search", key = "#keyword + '-' + #page + '-' + #size", unless = "#result == null")
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> searchQuestions(String keyword, int page, int size) {
        log.info("Searching questions with keyword: {}", keyword);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Question> questionPage = questionRepository.findByTitleContainingIgnoreCaseAndIsActiveTrue(keyword, pageable);

        return convertToPagedResponse(questionPage);
    }

    /**
     * Get questions with combined filters
     * Supports filtering by topic, pattern, company, difficulty, and keyword simultaneously
     * Questions are sorted by pattern display order (learning progression) when no keyword filter
     */
    @Cacheable(value = "questions:combined",
               key = "#topicId + '-' + #patternId + '-' + #companyId + '-' + #difficulty + '-' + #keyword + '-' + #page + '-' + #size",
               unless = "#result == null")
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> getQuestionsWithFilters(
            Long topicId,
            Long patternId,
            Long companyId,
            Difficulty difficulty,
            String keyword,
            int page,
            int size) {

        log.info("Fetching questions with filters - topic: {}, pattern: {}, company: {}, difficulty: {}, keyword: {}",
                 topicId, patternId, companyId, difficulty, keyword);

        // Build combined specification
        Specification<Question> spec = QuestionSpecification.buildCombinedSpec(
                topicId, patternId, companyId, difficulty, keyword
        );

        // Choose sorting strategy:
        // - If keyword search is active, sort by relevance (createdAt DESC)
        // - Otherwise, sort by pattern learning progression
        Pageable pageable;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // Search mode: sort by recency for relevance
            pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        } else {
            // Learning mode: sort by pattern display order
            // Note: Sorting by nested property pattern.displayOrder with COALESCE handled in query
            pageable = PageRequest.of(page, size);

            // We need to use the custom query for pattern-based sorting
            // Since Specifications don't easily support COALESCE in ORDER BY,
            // we'll apply pattern sorting in the specification itself
            Page<Question> questionPage = questionRepository.findAll(spec, pageable);

            // Re-sort in memory to maintain pattern order with COALESCE logic
            List<Question> sortedQuestions = questionPage.getContent().stream()
                    .sorted((q1, q2) -> {
                        Integer order1 = (q1.getPattern() != null && q1.getPattern().getDisplayOrder() != null)
                                ? q1.getPattern().getDisplayOrder() : 999;
                        Integer order2 = (q2.getPattern() != null && q2.getPattern().getDisplayOrder() != null)
                                ? q2.getPattern().getDisplayOrder() : 999;

                        int patternCompare = order1.compareTo(order2);
                        if (patternCompare != 0) return patternCompare;

                        int difficultyCompare = q1.getDifficulty().compareTo(q2.getDifficulty());
                        if (difficultyCompare != 0) return difficultyCompare;

                        return q1.getId().compareTo(q2.getId());
                    })
                    .toList();

            // Create new page with sorted content
            Page<Question> sortedPage = new org.springframework.data.domain.PageImpl<>(
                    sortedQuestions,
                    pageable,
                    questionPage.getTotalElements()
            );

            return convertToPagedResponse(sortedPage);
        }

        Page<Question> questionPage = questionRepository.findAll(spec, pageable);
        return convertToPagedResponse(questionPage);
    }

    /**
     * Get question by ID
     */
    @Cacheable(value = "questions:detail", key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public QuestionResponse getQuestionById(Long id) {
        log.info("Fetching question by ID: {}", id);

        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with ID: " + id));

        return convertToResponse(question);
    }

    /**
     * Convert Question entity to QuestionResponse DTO
     */
    private QuestionResponse convertToResponse(Question question) {
        // Map topics (Many-to-Many relationship)
        List<QuestionResponse.TopicInfo> topics = question.getTopics().stream()
                .map(topic -> QuestionResponse.TopicInfo.builder()
                        .id(topic.getId())
                        .name(topic.getName())
                        .iconUrl(topic.getIconUrl())
                        .build())
                .collect(Collectors.toList());

        // Map companies (Many-to-Many relationship)
        List<QuestionResponse.CompanyInfo> companies = question.getCompanies().stream()
                .map(company -> QuestionResponse.CompanyInfo.builder()
                        .id(company.getId())
                        .name(company.getName())
                        .logoUrl(company.getLogoUrl())
                        .build())
                .collect(Collectors.toList());

        return QuestionResponse.builder()
                .id(question.getId())
                .title(question.getTitle())
                .problemStatement(question.getProblemStatement())
                .difficulty(question.getDifficulty())
                .conceptExplanation(question.getConceptExplanation())
                .externalLink(question.getExternalLink())
                .hints(question.getHints())
                .isActive(question.getIsActive())
                .topics(topics)
                .patternId(question.getPattern() != null ? question.getPattern().getId() : null)
                .patternName(question.getPattern() != null ? question.getPattern().getName() : null)
                .companies(companies)
                .solutionCount(question.getSolutions() != null ? question.getSolutions().size() : 0)
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }

    /**
     * Convert Page to PagedResponse
     */
    private PagedResponse<QuestionResponse> convertToPagedResponse(Page<Question> page) {
        List<QuestionResponse> content = page.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return PagedResponse.<QuestionResponse>builder()
                .content(content)
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isFirst(page.isFirst())
                .isLast(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}
