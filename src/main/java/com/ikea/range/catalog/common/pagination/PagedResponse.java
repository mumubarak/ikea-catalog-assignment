package com.ikea.range.catalog.common.pagination;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

// Generic page wrapper for list endpoints. Reusable for any content type, not just products.
@Schema(description = "A page of results with navigation metadata")
public record PagedResponse<T>(

        @Schema(description = "Items on this page")
        List<T> content,

        @Schema(description = "Zero-based page index", example = "0")
        int page,

        @Schema(description = "Page size", example = "20")
        int size,

        @Schema(description = "Total number of items across all pages", example = "42")
        long totalElements,

        @Schema(description = "Total number of pages", example = "3")
        int totalPages,

        @Schema(description = "Whether a next page exists", example = "true")
        boolean hasNext
) {

    public static <T> PagedResponse<T> of(List<T> content, PageQuery query, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / query.size());
        boolean hasNext = query.page() + 1 < totalPages;
        return new PagedResponse<>(content, query.page(), query.size(), totalElements, totalPages, hasNext);
    }
}
