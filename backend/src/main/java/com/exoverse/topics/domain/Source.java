package com.exoverse.topics.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * A scientific reference (a paper, dataset or credit), as opposed to a provider (a service).
 * {@code publishedOn} is stored as a full date for sorting; {@code publishedOnPrecision} says
 * how much of it is real.
 */
@Entity
@Table(name = "source")
public class Source {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_label", nullable = false)
    private String referenceLabel;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "publisher")
    private String publisher;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false)
    private SourceType sourceType;

    @Column(name = "doi")
    private String doi;

    @Column(name = "arxiv_id")
    private String arxivId;

    @Column(name = "url")
    private String url;

    @Column(name = "retrieved_on")
    private LocalDate retrievedOn;

    @Column(name = "published_on")
    private LocalDate publishedOn;

    @Enumerated(EnumType.STRING)
    @Column(name = "published_on_precision")
    private DatePrecision publishedOnPrecision;

    @Column(name = "license_note")
    private String licenseNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VerificationStatus verificationStatus;

    protected Source() {
    }

    public Long getId() {
        return id;
    }

    public String getReferenceLabel() {
        return referenceLabel;
    }

    public String getTitle() {
        return title;
    }

    public String getPublisher() {
        return publisher;
    }

    public SourceType getSourceType() {
        return sourceType;
    }

    public String getDoi() {
        return doi;
    }

    public String getArxivId() {
        return arxivId;
    }

    public String getUrl() {
        return url;
    }

    public LocalDate getRetrievedOn() {
        return retrievedOn;
    }

    public LocalDate getPublishedOn() {
        return publishedOn;
    }

    public DatePrecision getPublishedOnPrecision() {
        return publishedOnPrecision;
    }

    public String getLicenseNote() {
        return licenseNote;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }
}
