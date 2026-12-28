package com.exoverse.seed;

import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.topics.domain.EventType;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.PublicationStatus;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.domain.SourceType;
import com.exoverse.topics.domain.ValueKind;
import com.exoverse.topics.domain.ValueType;
import com.exoverse.topics.domain.VerificationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * The parsed content of one reviewed seed bundle. Plain data: nothing here talks to the
 * database, and nothing is defaulted. Every reviewer-set field is present because the reader
 * rejects a bundle that omits it.
 *
 * <p>Sources are referred to by their identity string (for example {@code doi:10.3847/psj/abd022}),
 * topics by slug and properties by key, never by database id.
 */
public record SeedBundle(
        String bundleVersion,
        String checksum,
        List<Category> categories,
        List<Property> properties,
        List<Source> sources,
        List<Topic> topics,
        List<Measurement> measurements) {

    /** Who approved a record and where the decision is written down. */
    public record Approval(String reference, LocalDate date) {
    }

    public record Category(String slug, String name, int displayOrder) {
    }

    /** Whether a zero is a valid value for a property, decided by the owner per property. */
    public enum ZeroPolicy {
        /** A zero would be a missing-value placeholder for this property. */
        INVALID,
        /** A zero can be a real value for this property. */
        ALLOWED
    }

    /**
     * A property definition plus the validity rules the owner approved for it. The range and the
     * zero policies are loader-side checks and are not database columns, as are {@code noPrimary} (alternates
     * may be published, a primary may not) and {@code noMeasurements} (no row at all may be published).
     */
    public record Property(
            String key,
            String label,
            String canonicalUnit,
            ValueType valueType,
            int displayOrder,
            String description,
            ZeroPolicy valueZeroPolicy,
            ZeroPolicy uncertaintyZeroPolicy,
            BigDecimal min,
            boolean minInclusive,
            BigDecimal max,
            boolean maxInclusive,
            boolean noPrimary,
            boolean noMeasurements) {
    }

    public record Source(
            String referenceLabel,
            String title,
            String publisher,
            SourceType sourceType,
            String doi,
            String arxivId,
            String url,
            LocalDate retrievedOn,
            LocalDate publishedOn,
            DatePrecision publishedOnPrecision,
            String licenseNote,
            VerificationStatus verificationStatus,
            Approval approval) {
    }

    public record Event(Integer year, LocalDate date, EventType type, String description, String sourceIdentity) {
    }

    public record Topic(
            String slug,
            String name,
            String categorySlug,
            String shortDescription,
            String longDescription,
            EvidenceLabel evidenceLabel,
            ResearchStatus researchStatus,
            String researchStatusNote,
            PublicationStatus publicationStatus,
            List<String> aliases,
            List<String> sourceIdentities,
            List<Event> events,
            Approval approval) {
    }

    /**
     * Where a measurement's numbers came from. Type {@code fixture}: a field of one record of a
     * committed archive fixture ({@code fixtureFile}, {@code record} = the reference's
     * {@code refstr} token, {@code field} = the archive column), checked against the fixture by
     * {@link FixtureCrossCheck}. Type {@code paper}: a table in a paper ({@code location}) with the
     * {@code reason} it differs from the archive.
     */
    public record Origin(String type, String fixtureFile, String record, String field, String location,
            String reason) {
    }

    /** An approved unit conversion: the constant used and its source. */
    public record Conversion(String constant, String basis) {
    }

    public record Measurement(
            String topicSlug,
            String propertyKey,
            String sourceIdentity,
            BigDecimal valueNumber,
            String valueText,
            String unit,
            BigDecimal uncertaintyPlus,
            BigDecimal uncertaintyMinus,
            LimitFlag limitFlag,
            String originalValue,
            String originalUnit,
            ValueKind valueKind,
            EvidenceLabel evidenceLabel,
            VerificationStatus verificationStatus,
            PublicationStatus publicationStatus,
            boolean primary,
            String selectionNote,
            String expectedHash,
            LocalDateTime publishedAt,
            LocalDateTime retrievedAt,
            String rawSha256,
            Origin origin,
            Conversion conversion,
            Approval approval) {
    }
}
