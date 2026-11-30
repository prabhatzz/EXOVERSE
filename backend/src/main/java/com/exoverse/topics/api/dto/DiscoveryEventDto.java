package com.exoverse.topics.api.dto;

import com.exoverse.topics.domain.EventType;
import java.time.LocalDate;

/** {@code year} is always present; {@code date} only when the source gives one. */
public record DiscoveryEventDto(Integer year, LocalDate date, EventType type, String description, ReferenceDto source) {
}
