package com.exoverse.topics.api.dto;

import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.topics.domain.SourceType;
import com.exoverse.topics.domain.VerificationStatus;
import java.time.LocalDate;

/** A source listed on the topic page. No provider object until M5 (decision D11). */
public record SourceDto(
        String referenceLabel,
        String title,
        SourceType sourceType,
        String publisher,
        String doi,
        String arxivId,
        String url,
        String publishedOn,
        DatePrecision publishedOnPrecision,
        LocalDate retrievedOn,
        VerificationStatus verificationStatus) {
}
