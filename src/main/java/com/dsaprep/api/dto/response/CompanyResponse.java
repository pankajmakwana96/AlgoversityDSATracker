package com.dsaprep.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Response DTO for Company
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String logoUrl;
    private Integer displayOrder;
    private Long questionCount;  // Total questions asked by this company
}
