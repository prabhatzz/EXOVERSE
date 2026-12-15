package com.exoverse.topics.explore.service;

import com.exoverse.common.exception.ResourceNotFoundException;
import java.net.URI;

/** No category has this slug. */
public class CategoryNotFoundException extends ResourceNotFoundException {

    private static final URI PROBLEM_TYPE = URI.create("urn:exoverse:error:category-not-found");

    private final String slug;

    public CategoryNotFoundException(String slug) {
        super("No category with slug '" + slug + "'.", PROBLEM_TYPE, "Category Not Found", "CATEGORY_NOT_FOUND");
        this.slug = slug;
    }

    public String getSlug() {
        return slug;
    }
}
