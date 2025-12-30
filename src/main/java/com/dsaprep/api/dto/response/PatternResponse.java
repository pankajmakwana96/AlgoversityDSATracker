package com.dsaprep.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Response DTO for Pattern
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatternResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
    private Integer displayOrder;
    private Long questionCount;  // Total questions using this pattern
}
