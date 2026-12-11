package com.exoverse.topics.domain;

import com.exoverse.common.domain.EvidenceLabel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * The shared page entity for planets, stars, theories and so on. The evidence label and the
 * research status are separate axes (Blueprint v0.4 section 3.2): a topic can carry any
 * evidence label and independently be under investigation.
 */
@Entity
@Table(name = "topic")
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slug", nullable = false)
    private String slug;

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "short_description")
    private String shortDescription;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "long_description")
    private String longDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_label", nullable = false)
    private EvidenceLabel evidenceLabel;

    @Enumerated(EnumType.STRING)
    @Column(name = "research_status", nullable = false)
    private ResearchStatus researchStatus;

    @Column(name = "research_status_note")
    private String researchStatusNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "publication_status", nullable = false)
    private PublicationStatus publicationStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "topic_source",
            joinColumns = @JoinColumn(name = "topic_id"),
            inverseJoinColumns = @JoinColumn(name = "source_id"))
    @OrderBy("publishedOn, referenceLabel")
    private Set<Source> sources = new LinkedHashSet<>();

    protected Topic() {
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public String getLongDescription() {
        return longDescription;
    }

    public EvidenceLabel getEvidenceLabel() {
        return evidenceLabel;
    }

    public ResearchStatus getResearchStatus() {
        return researchStatus;
    }

    public String getResearchStatusNote() {
        return researchStatusNote;
    }

    public PublicationStatus getPublicationStatus() {
        return publicationStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Set<Source> getSources() {
        return sources;
    }
}
