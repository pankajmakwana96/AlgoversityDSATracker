package com.dsaprep.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * Response DTO for user's progress dashboard statistics
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressDashboardResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    // Overall statistics
    private Long totalQuestions;
    private Long totalSolved;
    private Long totalInProgress;
    private Long totalMarkedForRevision;
    private Double completionPercentage;

    // By difficulty
    private DifficultyStats difficultyStats;

    // By topic (top 5)
    private Map<String, Long> topicProgress; // topicName -> solvedCount

    // Recent activity
    private Long questionsThisWeek;
    private Long questionsThisMonth;

    // Time tracking
    private Long totalTimeSpentSeconds;
    private Long averageTimePerQuestion;

    // Streak
    private Integer currentStreak;
    private Integer longestStreak;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DifficultyStats implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long easySolved;
        private Long easyTotal;
        private Long mediumSolved;
        private Long mediumTotal;
        private Long hardSolved;
        private Long hardTotal;
    }
}
