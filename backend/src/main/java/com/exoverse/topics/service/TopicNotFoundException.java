package com.exoverse.topics.service;

/** No PUBLISHED topic has this slug. DRAFT and RETIRED topics are treated as not found. */
public class TopicNotFoundException extends RuntimeException {

    private final String slug;

    public TopicNotFoundException(String slug) {
        super("No published topic with slug '" + slug + "'.");
        this.slug = slug;
    }

    public String getSlug() {
        return slug;
    }
}
