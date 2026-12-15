package com.exoverse.topics.category.service;

import com.exoverse.topics.category.api.dto.CategoriesDto;

/**
 * Read-only use case behind {@code GET /api/v1/categories}: the collections for the homepage cards,
 * each with its number of published topics.
 */
public interface CategoryService {

    CategoriesDto listCategories();
}
