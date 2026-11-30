package com.exoverse.topics.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Names one kind of fact once, for example "planet radius" in Earth radii (v0.3 section 23). */
@Entity
@Table(name = "property_definition")
public class PropertyDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "property_key", nullable = false)
    private String key;

    @Column(name = "label", nullable = false)
    private String label;

    @Column(name = "canonical_unit")
    private String canonicalUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type", nullable = false)
    private ValueType valueType;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "description")
    private String description;

    protected PropertyDefinition() {
    }

    public Long getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public String getCanonicalUnit() {
        return canonicalUnit;
    }

    public ValueType getValueType() {
        return valueType;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public String getDescription() {
        return description;
    }
}
