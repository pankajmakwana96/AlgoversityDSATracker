package com.dsaprep.api.dto.response;

import com.dsaprep.api.entity.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Question
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String problemStatement;
    private Difficulty difficulty;
    private String conceptExplanation;
    private String externalLink;  // LeetCode, HackerRank, etc.
    private String hints;         // JSON array of progressive hints
    private Boolean isActive;

    // Related entities
    private List<TopicInfo> topics;       // Many-to-many
    private Long patternId;
    private String patternName;
    private List<CompanyInfo> companies;  // Many-to-many
    private Integer solutionCount;         // Number of solutions for this question

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Nested DTO for topic information in questions
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopicInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private String name;
        private String iconUrl;
    }

    /**
     * Nested DTO for company information in questions
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private String name;
        private String logoUrl;
    }
}
