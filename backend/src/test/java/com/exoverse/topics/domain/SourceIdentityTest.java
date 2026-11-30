package com.exoverse.topics.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * A source's stable identity is a DOI, an arXiv id or a canonical URL, in that order of
 * preference. It is never a database id and never a display label (approved decision R9 plus
 * correction 2).
 */
class SourceIdentityTest {

    // ---- DOI ---------------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
            "10.3847/PSJ/ABD022",
            "10.3847/psj/abd022",
            "https://doi.org/10.3847/psj/abd022",
            "http://dx.doi.org/10.3847/PSJ/abd022",
            "DOI:10.3847/psj/abd022",
            "  10.3847/psj/abd022  "})
    void everyWayOfWritingTheSameDoiGivesTheSameIdentity(String doi) {
        assertThat(SourceIdentity.of(doi, null, null).value()).isEqualTo("doi:10.3847/psj/abd022");
    }

    @ParameterizedTest
    @ValueSource(strings = {"doi-ish", "11.1000/abc", "10.12/abc", "10.1000", "10.1000/"})
    void aMalformedDoiIsRejectedNotSkipped(String doi) {
        assertThatThrownBy(() -> SourceIdentity.of(doi, null, "https://example.org/paper"))
                .isInstanceOf(UnidentifiableSourceException.class);
    }

    // ---- arXiv -------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "1702.01528,arxiv:1702.01528",
            "arXiv:1702.01528,arxiv:1702.01528",
            "arxiv:1702.01528v3,arxiv:1702.01528",
            "1702.01528V2,arxiv:1702.01528",
            "hep-th/9901001,arxiv:hep-th/9901001",
            "arXiv:HEP-TH/9901001v2,arxiv:hep-th/9901001"})
    void arxivIdsLoseTheirPrefixAndVersion(String raw, String expected) {
        assertThat(SourceIdentity.of(null, raw, null).value()).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1702.1", "17021.01528", "abc", "hep-th/99010"})
    void aMalformedArxivIdIsRejected(String arxiv) {
        assertThatThrownBy(() -> SourceIdentity.of(null, arxiv, "https://example.org/x"))
                .isInstanceOf(UnidentifiableSourceException.class);
    }

    // ---- URL ---------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "HTTPS://Example.ORG:443/Path/?q=1#frag|url:https://example.org/Path?q=1",
            "http://example.org:80/|url:http://example.org",
            "https://example.org/|url:https://example.org",
            "https://example.org|url:https://example.org",
            "https://example.org:8443/a/b/|url:https://example.org:8443/a/b",
            "https://example.org/a b|url:https://example.org/a%20b"})
    void urlsAreCanonicalised(String raw, String expected) {
        assertThat(SourceIdentity.of(null, null, raw).value()).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"example.org/path", "ftp://example.org/x", "https://user:pw@example.org/",
            "https://", "not a url", "mailto:someone@example.org", "/relative/path"})
    void aUrlThatIsNotAnAbsoluteHttpUrlIsRejected(String url) {
        assertThatThrownBy(() -> SourceIdentity.of(null, null, url))
                .isInstanceOf(UnidentifiableSourceException.class);
    }

    @Test
    void knownLimitationPercentEncodingIsKeptAsWrittenSoEquivalentSpellingsDiffer() {
        // The approved rule keeps the path as written (only spaces become %20). Two URLs that
        // differ only in the case of a percent escape therefore get different identities.
        SourceIdentity lower = SourceIdentity.of(null, null, "https://example.org/a%2fb");
        SourceIdentity upper = SourceIdentity.of(null, null, "https://example.org/a%2Fb");

        assertThat(lower.value()).isEqualTo("url:https://example.org/a%2fb");
        assertThat(upper.value()).isEqualTo("url:https://example.org/a%2Fb");
        assertThat(lower).isNotEqualTo(upper);
    }

    // ---- priority and absence ----------------------------------------------------------------

    @Test
    void doiBeatsArxivBeatsUrl() {
        assertThat(SourceIdentity.of("10.1000/abc", "1702.01528", "https://example.org").value())
                .isEqualTo("doi:10.1000/abc");
        assertThat(SourceIdentity.of(null, "1702.01528", "https://example.org").value())
                .isEqualTo("arxiv:1702.01528");
        assertThat(SourceIdentity.of(null, null, "https://example.org").value())
                .isEqualTo("url:https://example.org");
    }

    @Test
    void aSourceWithNoIdentifierHasNoIdentity() {
        assertThatThrownBy(() -> SourceIdentity.of(null, null, null))
                .isInstanceOf(UnidentifiableSourceException.class);
        assertThatThrownBy(() -> SourceIdentity.of("", "  ", "\t"))
                .isInstanceOf(UnidentifiableSourceException.class);
    }

    @Test
    void thereIsNoWayToBuildAnIdentityFromALabelOrDatabaseId() {
        // The only factory takes doi, arxiv id and url; a display label or numeric id has no entry point.
        assertThat(SourceIdentity.class.getDeclaredMethods())
                .filteredOn(method -> java.lang.reflect.Modifier.isPublic(method.getModifiers())
                        && java.lang.reflect.Modifier.isStatic(method.getModifiers()))
                .extracting(java.lang.reflect.Method::getName)
                .containsExactly("of");
    }
}
