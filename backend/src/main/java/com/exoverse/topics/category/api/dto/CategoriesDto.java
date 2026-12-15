package com.exoverse.topics.category.api.dto;

import java.util.List;

/** Response envelope of {@code GET /api/v1/categories}. Every category, in display order; never paginated. */
public record CategoriesDto(List<CategorySummaryDto> items) {
}
