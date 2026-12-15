package com.exoverse.topics.category.api.dto;

/**
 * One collection for the homepage cards and, later, the Explore filters. No database id is exposed.
 * {@code publishedTopicCount} counts only PUBLISHED topics, so a draft or retired topic is never
 * revealed, not even as a number.
 */
public record CategorySummaryDto(String slug, String name, long publishedTopicCount) {
}
