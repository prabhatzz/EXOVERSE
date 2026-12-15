package com.exoverse.topics.category.service;

import com.exoverse.topics.category.api.dto.CategoriesDto;
import com.exoverse.topics.category.repository.CategorySummaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategorySummaryRepository repository;

    public CategoryServiceImpl(CategorySummaryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriesDto listCategories() {
        return new CategoriesDto(repository.findAllWithPublishedTopicCounts());
    }
}
