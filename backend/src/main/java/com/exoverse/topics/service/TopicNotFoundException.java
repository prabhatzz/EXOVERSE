package com.exoverse.topics.service;

import com.exoverse.common.exception.ResourceNotFoundException;
import java.net.URI;

/** No PUBLISHED topic has this slug. DRAFT and RETIRED topics are treated as not found. */
public class TopicNotFoundException extends ResourceNotFoundException {

    private static final URI PROBLEM_TYPE = URI.create("urn:exoverse:error:topic-not-found");

    private final String slug;

    public TopicNotFoundException(String slug) {
        super("No published topic with slug '" + slug + "'.", PROBLEM_TYPE, "Topic Not Found", "TOPIC_NOT_FOUND");
        this.slug = slug;
    }

    public String getSlug() {
        return slug;
    }
}
