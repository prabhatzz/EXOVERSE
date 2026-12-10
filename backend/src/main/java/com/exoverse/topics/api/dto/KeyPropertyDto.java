package com.exoverse.topics.api.dto;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.ValueKind;
import java.math.BigDecimal;

/**
 * The primary measurement of one property. Only properties that have a published primary
 * appear; an unmeasured property is simply absent. Inside an entry, anything unknown is null,
 * never zero.
 */
public record KeyPropertyDto(
        String key,
        String label,
        BigDecimal value,
        String valueText,
        String unit,
        UncertaintyDto uncertainty,
        LimitFlag limit,
        ValueKind valueKind,
        EvidenceLabel evidenceLabel,
        ReferenceDto reference,
        int measurementCount,
        Agreement agreement) {
}
