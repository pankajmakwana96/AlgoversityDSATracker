package com.dsaprep.api.dto.request;

import com.dsaprep.api.entity.ProgressStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating user progress
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressRequest {

    @NotNull(message = "Question ID is required")
    private Long questionId;

    @NotNull(message = "Status is required")
    private ProgressStatus status;

    @Min(value = 0, message = "Time spent cannot be negative")
    private Long timeSpentSeconds;

    private String notes;
}
