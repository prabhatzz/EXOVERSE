package com.exoverse.topics.related.api.dto;

import org.jspecify.annotations.Nullable;

/**
 * The compact public reference behind a relationship. Field names follow the existing
 * {@code SourceDto}; no database id is exposed. At least one of {@code doi}, {@code arxivId}
 * and {@code url} is present (the schema's source-identity rule).
 */
public record RelatedSourceDto(
        String referenceLabel,
        String title,
        @Nullable String doi,
        @Nullable String arxivId,
        @Nullable String url) {
}
