package com.exoverse.topics.search.api;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that a search query parameter is present and contains 2 to 80 characters after
 * leading and trailing whitespace is trimmed (Blueprint v0.3 section 7).
 */
@Documented
@Constraint(validatedBy = SearchQueryValidator.class)
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSearchQuery {

    String message() default "must contain 2 to 80 characters after trimming";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
