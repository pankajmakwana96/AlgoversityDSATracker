package com.dsaprep.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Generic wrapper for paginated responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagedResponse<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<T> content;          // The actual data
    private Integer currentPage;      // Current page number (0-indexed)
    private Integer pageSize;         // Number of items per page
    private Long totalElements;       // Total number of elements across all pages
    private Integer totalPages;       // Total number of pages
    private Boolean isFirst;          // Is this the first page?
    private Boolean isLast;           // Is this the last page?
    private Boolean hasNext;          // Are there more pages?
    private Boolean hasPrevious;      // Is there a previous page?
}
