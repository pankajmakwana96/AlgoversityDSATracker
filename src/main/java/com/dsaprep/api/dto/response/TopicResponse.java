package com.dsaprep.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Response DTO for Topic
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
    private Integer displayOrder;
    private Long questionCount;  // Total questions in this topic
}
