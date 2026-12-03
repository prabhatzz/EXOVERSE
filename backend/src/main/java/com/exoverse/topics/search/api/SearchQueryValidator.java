package com.exoverse.topics.search.api;

import com.exoverse.topics.search.service.SearchQueryNormalizer;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

/**
 * Validates the normalized query (see {@link SearchQueryNormalizer}) against the 2..80 character
 * bounds (Blueprint v0.3 section 7). Missing, blank, 1-character or &gt;80-character queries fail.
 */
public final class SearchQueryValidator implements ConstraintValidator<ValidSearchQuery, @Nullable String> {

    @Override
    public boolean isValid(@Nullable String value, ConstraintValidatorContext context) {
        return value != null && SearchQueryNormalizer.hasValidLength(SearchQueryNormalizer.normalize(value));
    }
}
