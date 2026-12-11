package com.exoverse.experiences.service;

import com.exoverse.common.exception.ResourceNotFoundException;
import java.net.URI;

/** No PUBLISHED experience has this slug. DRAFT and RETIRED experiences are treated as not found. */
public class ExperienceNotFoundException extends ResourceNotFoundException {

    private static final URI PROBLEM_TYPE = URI.create("urn:exoverse:error:experience-not-found");

    private final String slug;

    public ExperienceNotFoundException(String slug) {
        super("No published experience with slug '" + slug + "'.", PROBLEM_TYPE, "Experience Not Found",
                "EXPERIENCE_NOT_FOUND");
        this.slug = slug;
    }

    public String getSlug() {
        return slug;
    }
}
