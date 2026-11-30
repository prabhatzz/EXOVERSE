package com.exoverse.topics.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.topics.domain.MeasurementHash.Fields;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Golden vectors for measurement hash format v1.
 *
 * <p>The expected canonical strings and SHA-256 values were produced by an independent Python
 * implementation written from the approved specification (kept outside this repository), so
 * the Java code has to reproduce a second implementation, not itself. The measurements below
 * are synthetic test inputs; they are not approved seed values.
 */
class MeasurementHashTest {

    private static final String HEX64 = "[0-9a-f]{64}";

    private static BigDecimal d(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    private static Fields fields(String topic, String property, String doi, String number, String text,
            String unit, String plus, String minus, LimitFlag limit, String originalValue, String originalUnit) {
        return new Fields(topic, property, SourceIdentity.of(doi, null, null), d(number), text, unit,
                d(plus), d(minus), limit, originalValue, originalUnit);
    }

    private static Fields radius() {
        return fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0.92", null, "Earth radii",
                "0.013", "0.012", LimitFlag.NONE, "0.92", "Earth radii");
    }

    // ---- golden vectors ----------------------------------------------------------------------

    @Test
    void numericMeasurementMatchesTheGoldenVector() {
        assertThat(MeasurementHash.canonicalString(radius())).isEqualTo(
                "exoverse.measurement-hash.v1;V11:trappist-1e;V13:planet_radius;V22:doi:10.3847/psj/abd022;"
                        + "V4:0.92;N;V11:Earth radii;V5:0.013;V5:0.012;V4:NONE;V4:0.92;V11:Earth radii;");
        assertThat(MeasurementHash.compute(radius()))
                .isEqualTo("c03226e8422c61cc2bd9267e2cd470fa5f7f48f054baeb80649b9f55d0c6b7d1");
    }

    @Test
    void upperLimitMatchesTheGoldenVectorAndLimitFlagChangesTheHash() {
        Fields upper = fields("trappist-1e", "planet_eccentricity", "10.1038/nature21360", "0.085", null,
                "dimensionless", null, null, LimitFlag.UPPER, "0.085", null);
        Fields none = fields("trappist-1e", "planet_eccentricity", "10.1038/nature21360", "0.085", null,
                "dimensionless", null, null, LimitFlag.NONE, "0.085", null);

        assertThat(MeasurementHash.canonicalString(upper)).isEqualTo(
                "exoverse.measurement-hash.v1;V11:trappist-1e;V19:planet_eccentricity;V23:doi:10.1038/nature21360;"
                        + "V5:0.085;N;V13:dimensionless;N;N;V5:UPPER;V5:0.085;N;");
        assertThat(MeasurementHash.compute(upper))
                .isEqualTo("12b5a40b9d81293033c682ccf1b7605939df6f3977e71dd5cb751e3d559f8aa6");
        assertThat(MeasurementHash.compute(none))
                .isEqualTo("9a352646055452bc5b1aaf05edd6daf45e2100514520ea3ab8ac10702579e918");
    }

    @Test
    void textMeasurementWithMultiByteCharactersMatchesTheGoldenVector() {
        Fields text = new Fields("trappist-1e", "spectral_note", SourceIdentity.of(null, "1702.01528", null),
                null, "é;N Δ", "text", null, null, LimitFlag.NONE, null, null);

        // "é;N Δ" is 7 UTF-8 bytes (é = 2, Δ = 2) in 5 characters: the prefix counts bytes.
        assertThat(MeasurementHash.canonicalString(text)).isEqualTo(
                "exoverse.measurement-hash.v1;V11:trappist-1e;V13:spectral_note;V16:arxiv:1702.01528;"
                        + "N;V7:é;N Δ;V4:text;N;N;V4:NONE;N;N;");
        assertThat(MeasurementHash.compute(text))
                .isEqualTo("4ec5f8217adef32e8847303d84aaa8c689a3dc0a95648d98a20912ee0734836b");
    }

    // ---- missing is not zero -----------------------------------------------------------------

    @Test
    void aNullValueAndAZeroValueHashDifferently() {
        Fields zero = fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0", null, "Earth radii",
                null, null, LimitFlag.NONE, "0", "Earth radii");
        Fields missing = fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", null, null, "Earth radii",
                null, null, LimitFlag.NONE, "0", "Earth radii");

        assertThat(MeasurementHash.compute(zero))
                .isEqualTo("36ba035f53402fe17a166609d12e8f196776b08e9c9e52a2b64666529e0250c2");
        assertThat(MeasurementHash.compute(missing))
                .isEqualTo("b671ea6ecc56140c60aa4234e733e65cd40aebe4757198a8f4e3f443f40d47fa");
        assertThat(MeasurementHash.compute(zero)).isNotEqualTo(MeasurementHash.compute(missing));
    }

    @Test
    void anEmptyStringAndNullAreDifferentValues() {
        Fields empty = fields("t", "p", "10.1000/x", null, "", null, null, null, LimitFlag.NONE, null, null);
        Fields absent = fields("t", "p", "10.1000/x", null, null, null, null, null, LimitFlag.NONE, null, null);

        assertThat(MeasurementHash.compute(empty))
                .isEqualTo("114072023c6a1749511235a1be0164e594bf7ed64dbf0d9b3304519972e41744");
        assertThat(MeasurementHash.compute(absent))
                .isEqualTo("a44290f2d3f81c832e9ecf2450622b32c5cfdf56dd03c0b4f8b28f09cb2da4f9");
    }

    // ---- no ambiguity ------------------------------------------------------------------------

    @Test
    void valuesContainingDelimitersCannotCollideWithAdjacentFields() {
        // A naive "join with ;" would turn both of these into "...;a;b;c".
        Fields first = fields("t", "p", "10.1000/x", null, null, null, null, null, LimitFlag.NONE, "a;b", "c");
        Fields second = fields("t", "p", "10.1000/x", null, null, null, null, null, LimitFlag.NONE, "a", "b;c");

        assertThat(MeasurementHash.compute(first))
                .isEqualTo("1c3ea7110a1eeb46be71baf900317434108987e03387160fb4cc9b9bda28be27");
        assertThat(MeasurementHash.compute(second))
                .isEqualTo("6e61b97cc97659005f3677f10ec517782f30e00ff93cd88248994c0840c70da7");
        assertThat(MeasurementHash.compute(first)).isNotEqualTo(MeasurementHash.compute(second));
    }

    // ---- normalisation -----------------------------------------------------------------------

    @Test
    void equivalentDecimalSpellingsGiveTheSameHash() {
        String expected = MeasurementHash.compute(radius());
        for (String spelling : new String[] {"0.920", "9.2E-1", "0.9200000000"}) {
            Fields variant = fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", spelling, null,
                    "Earth radii", "0.0130", "1.2E-2", LimitFlag.NONE, "0.92", "Earth radii");
            assertThat(MeasurementHash.compute(variant)).as(spelling).isEqualTo(expected);
        }
    }

    @Test
    void differentDecimalValuesGiveDifferentHashes() {
        Fields other = fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0.921", null, "Earth radii",
                "0.013", "0.012", LimitFlag.NONE, "0.92", "Earth radii");
        assertThat(MeasurementHash.compute(other)).isNotEqualTo(MeasurementHash.compute(radius()));
    }

    @Test
    void zeroIsWrittenTheSameWhateverItsScale() {
        String canonical = MeasurementHash.canonicalString(fields("t", "p", "10.1000/x", "0.000", null, "u",
                null, null, LimitFlag.NONE, null, null));
        assertThat(canonical).contains("V1:0;N;");
        assertThat(MeasurementHash.canonicalString(fields("t", "p", "10.1000/x", "-0", null, "u", null, null,
                LimitFlag.NONE, null, null))).isEqualTo(canonical);
    }

    @Test
    void largeValuesAreWrittenWithoutExponents() {
        assertThat(MeasurementHash.canonicalString(fields("t", "p", "10.1000/x", "1E+3", null, "u", null, null,
                LimitFlag.NONE, null, null))).contains("V4:1000;");
    }

    @Test
    void textIsNormalisedToNfcButNeverTrimmed() {
        Fields composed = fields("t", "p", "10.1000/x", null, "é", null, null, null, LimitFlag.NONE, null, null);
        Fields decomposed = fields("t", "p", "10.1000/x", null, "é", null, null, null, LimitFlag.NONE, null, null);
        Fields padded = fields("t", "p", "10.1000/x", null, " é ", null, null, null, LimitFlag.NONE, null, null);

        assertThat(MeasurementHash.compute(composed)).isEqualTo(MeasurementHash.compute(decomposed));
        assertThat(MeasurementHash.compute(padded)).isNotEqualTo(MeasurementHash.compute(composed));
        assertThat(MeasurementHash.canonicalString(composed)).contains("V2:é;");
    }

    // ---- determinism and shape ---------------------------------------------------------------

    @Test
    void sameInputAlwaysGivesTheSameHashOfSixtyFourLowercaseHexCharacters() {
        String first = MeasurementHash.compute(radius());
        String second = MeasurementHash.compute(radius());
        assertThat(first).isEqualTo(second).matches(HEX64);
    }

    @Test
    void everyIncludedFieldChangesTheHash() {
        String base = MeasurementHash.compute(radius());
        assertThat(MeasurementHash.compute(fields("trappist-1d", "planet_radius", "10.3847/psj/abd022", "0.92",
                null, "Earth radii", "0.013", "0.012", LimitFlag.NONE, "0.92", "Earth radii"))).isNotEqualTo(base);
        assertThat(MeasurementHash.compute(fields("trappist-1e", "planet_mass", "10.3847/psj/abd022", "0.92",
                null, "Earth radii", "0.013", "0.012", LimitFlag.NONE, "0.92", "Earth radii"))).isNotEqualTo(base);
        assertThat(MeasurementHash.compute(fields("trappist-1e", "planet_radius", "10.1038/nature21360", "0.92",
                null, "Earth radii", "0.013", "0.012", LimitFlag.NONE, "0.92", "Earth radii"))).isNotEqualTo(base);
        assertThat(MeasurementHash.compute(fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0.92",
                null, "km", "0.013", "0.012", LimitFlag.NONE, "0.92", "Earth radii"))).isNotEqualTo(base);
        assertThat(MeasurementHash.compute(fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0.92",
                null, "Earth radii", "0.014", "0.012", LimitFlag.NONE, "0.92", "Earth radii"))).isNotEqualTo(base);
        assertThat(MeasurementHash.compute(fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0.92",
                null, "Earth radii", "0.013", "0.011", LimitFlag.NONE, "0.92", "Earth radii"))).isNotEqualTo(base);
        assertThat(MeasurementHash.compute(fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0.92",
                null, "Earth radii", "0.013", "0.012", LimitFlag.NONE, "0.920", "Earth radii"))).isNotEqualTo(base);
        assertThat(MeasurementHash.compute(fields("trappist-1e", "planet_radius", "10.3847/psj/abd022", "0.92",
                null, "Earth radii", "0.013", "0.012", LimitFlag.NONE, "0.92", "R_earth"))).isNotEqualTo(base);
    }

    @Test
    void sourceIdentityKindIsPartOfTheHash() {
        Fields byDoi = radius();
        Fields byUrl = new Fields("trappist-1e", "planet_radius",
                SourceIdentity.of(null, null, "https://doi.org/10.3847/psj/abd022"), d("0.92"), null,
                "Earth radii", d("0.013"), d("0.012"), LimitFlag.NONE, "0.92", "Earth radii");
        assertThat(MeasurementHash.compute(byUrl)).isNotEqualTo(MeasurementHash.compute(byDoi));
    }

    // ---- rejection ---------------------------------------------------------------------------

    @Test
    void measurementsWithoutATopicPropertySourceOrLimitFlagAreRejected() {
        SourceIdentity source = SourceIdentity.of("10.1000/x", null, null);
        assertThatThrownBy(() -> MeasurementHash.compute(new Fields(null, "p", source, null, null, null, null,
                null, LimitFlag.NONE, null, null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MeasurementHash.compute(new Fields("t", null, source, null, null, null, null,
                null, LimitFlag.NONE, null, null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MeasurementHash.compute(new Fields("t", "p", null, null, null, null, null,
                null, LimitFlag.NONE, null, null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MeasurementHash.compute(new Fields("t", "p", source, null, null, null, null,
                null, null, null, null))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aSourceWithoutIdentityCannotBeHashedAtAll() {
        assertThatThrownBy(() -> fields("t", "p", null, null, null, null, null, null, LimitFlag.NONE, null, null))
                .isInstanceOf(UnidentifiableSourceException.class);
    }
}
