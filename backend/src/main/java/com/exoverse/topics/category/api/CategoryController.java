package com.exoverse.topics.category.api;

import com.exoverse.topics.category.api.dto.CategoriesDto;
import com.exoverse.topics.category.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** HTTP boundary for {@code GET /api/v1/categories} (M4, Blueprint v0.3 section 7: "Collections for filters and home cards"). */
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public CategoriesDto list() {
        return categoryService.listCategories();
    }
}
