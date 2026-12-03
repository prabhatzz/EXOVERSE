package com.exoverse.topics.search.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SearchQueryNormalizerTest {

    @Test
    void nonBreakingSpaceWrappedQueryNormalizesToCoreText() {
        assertThat(SearchQueryNormalizer.normalize("\u00A0ab\u00A0")).isEqualTo("ab");
        assertThat(SearchQueryNormalizer.hasValidLength(SearchQueryNormalizer.normalize("\u00A0ab\u00A0"))).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"\u00A0", "\u00A0\u00A0", "\u2007\u202F", " \t\u00A0\n"})
    void spaceOnlyInputNormalizesToEmptyAndIsInvalid(String input) {
        String normalized = SearchQueryNormalizer.normalize(input);
        assertThat(normalized).isEmpty();
        assertThat(SearchQueryNormalizer.hasValidLength(normalized)).isFalse();
    }

    @Test
    void stripsMixedLeadingAndTrailingBlanksButKeepsInternalCharactersUnchanged() {
        assertThat(SearchQueryNormalizer.normalize(" \u202F trappist\u00A01 e \u2007\t")).isEqualTo("trappist\u00A01 e");
    }

    @Test
    void returnsSameInstanceWhenNothingToStrip() {
        String value = "trappist";
        assertThat(SearchQueryNormalizer.normalize(value)).isSameAs(value);
    }

    @Test
    void lengthBoundsAreInclusiveTwoToEighty() {
        assertThat(SearchQueryNormalizer.hasValidLength("a")).isFalse();
        assertThat(SearchQueryNormalizer.hasValidLength("ab")).isTrue();
        assertThat(SearchQueryNormalizer.hasValidLength("a".repeat(80))).isTrue();
        assertThat(SearchQueryNormalizer.hasValidLength("a".repeat(81))).isFalse();
    }
}
