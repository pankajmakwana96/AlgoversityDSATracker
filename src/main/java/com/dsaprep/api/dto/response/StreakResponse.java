package com.dsaprep.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Response DTO for user's solving streak information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreakResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer currentStreak;
    private Integer longestStreak;
    private LocalDate lastSolvedDate;
    private Boolean solvedToday;
    private Integer daysUntilStreakBreak; // 0 if solved today, 1 if need to solve today
}
