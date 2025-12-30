package com.dsaprep.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO for Excel import results
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private Boolean success;
    private String message;

    // Statistics
    private Integer totalRows;
    private Integer questionsCreated;
    private Integer questionsSkipped;
    private Integer topicsCreated;
    private Integer patternsCreated;
    private Integer companiesCreated;

    // Details
    @Builder.Default
    private List<String> errors = new ArrayList<>();
    @Builder.Default
    private List<String> warnings = new ArrayList<>();

    // Metadata
    private LocalDateTime importedAt;
    private Long durationMs;

    /**
     * Add error message
     */
    public void addError(String error) {
        if (errors == null) {
            errors = new ArrayList<>();
        }
        errors.add(error);
    }

    /**
     * Add warning message
     */
    public void addWarning(String warning) {
        if (warnings == null) {
            warnings = new ArrayList<>();
        }
        warnings.add(warning);
    }
}
