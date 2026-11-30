package com.exoverse.topics.api.dto;

import java.math.BigDecimal;

/** Plus and minus uncertainty as non-negative magnitudes. A bound that is absent is null, never zero. */
public record UncertaintyDto(BigDecimal plus, BigDecimal minus) {
}
