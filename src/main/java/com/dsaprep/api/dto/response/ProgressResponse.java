package com.dsaprep.api.dto.response;

import com.dsaprep.api.entity.Difficulty;
import com.dsaprep.api.entity.ProgressStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Response DTO for user progress on a question
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long questionId;
    private String questionTitle;
    private Difficulty questionDifficulty;
    private ProgressStatus status;
    private Integer attemptCount;
    private Long timeSpentSeconds;
    private LocalDateTime firstSolvedAt;
    private LocalDateTime lastAttemptAt;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
