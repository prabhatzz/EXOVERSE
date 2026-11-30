package com.exoverse.topics.api.dto;

import com.exoverse.topics.domain.DatePrecision;

/**
 * The cited paper behind a value or event. Identified by its public identifiers, never by a
 * database id. {@code publishedOn} is written at its true precision ("2017", "2017-02" or
 * "2017-02-23"), so a month-only date never implies a day.
 */
public record ReferenceDto(
        String referenceLabel,
        String doi,
        String arxivId,
        String url,
        String publishedOn,
        DatePrecision publishedOnPrecision) {
}
