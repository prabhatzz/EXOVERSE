package com.exoverse.topics.domain;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.HexFormat;

/**
 * Deterministic idempotency hash for a measurement, format v1.
 *
 * <p>Input is the UTF-8 bytes of a canonical string: the header {@value #HEADER} followed by
 * eleven fields in a fixed order. Each field is {@code N;} for NULL, or
 * {@code V<byteLength>:<value>;} for a value, where byteLength counts the field's UTF-8 bytes.
 * Length-prefixing keeps the encoding unambiguous even when a value contains {@code ;} or
 * {@code :}, and NULL is distinct from the empty string and from zero.
 *
 * <p>Fields, in order: topic slug, property key, source identity, value number, value text,
 * unit, uncertainty plus, uncertainty minus, limit flag, original value, original unit.
 * Decimals are written in plain notation with trailing zeros removed (zero is {@code 0}), so
 * {@code 0.920}, {@code 9.2E-1} and {@code 0.92} are the same measurement. Text is
 * NFC-normalised and never trimmed.
 *
 * <p>Topic and property are identified by slug and key, and the source by {@link SourceIdentity},
 * because database ids differ between environments. Evidence label, value kind, verification
 * and publication status, selection note, retrieval details and primary/superseded flags are
 * deliberately not hashed: re-fetching the same value from the same paper is the same
 * measurement, and a reviewer's reclassification does not create a new one.
 *
 * <p>A change to this format means a new header version and a deliberate re-hash, never a
 * silent edit.
 */
public final class MeasurementHash {

    static final String HEADER = "exoverse.measurement-hash.v1;";

    private MeasurementHash() {
    }

    /** The hashed content of one measurement. Absent values are {@code null}, never zero. */
    public record Fields(
            String topicSlug,
            String propertyKey,
            SourceIdentity source,
            BigDecimal valueNumber,
            String valueText,
            String unit,
            BigDecimal uncertaintyPlus,
            BigDecimal uncertaintyMinus,
            LimitFlag limitFlag,
            String originalValue,
            String originalUnit) {
    }

    /** The exact string that is hashed. Exposed so the format can be tested and debugged. */
    public static String canonicalString(Fields fields) {
        require(fields.topicSlug(), "topic slug");
        require(fields.propertyKey(), "property key");
        require(fields.source(), "source identity");
        require(fields.limitFlag(), "limit flag");

        StringBuilder canonical = new StringBuilder(HEADER);
        appendText(canonical, fields.topicSlug());
        appendText(canonical, fields.propertyKey());
        appendText(canonical, fields.source().value());
        appendDecimal(canonical, fields.valueNumber());
        appendText(canonical, fields.valueText());
        appendText(canonical, fields.unit());
        appendDecimal(canonical, fields.uncertaintyPlus());
        appendDecimal(canonical, fields.uncertaintyMinus());
        appendText(canonical, fields.limitFlag().name());
        appendText(canonical, fields.originalValue());
        appendText(canonical, fields.originalUnit());
        return canonical.toString();
    }

    /** SHA-256 of the canonical string, as 64 lowercase hex characters. */
    public static String compute(Fields fields) {
        byte[] bytes = canonicalString(fields).getBytes(StandardCharsets.UTF_8);
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the JDK", e);
        }
    }

    private static void require(Object value, String name) {
        if (value == null) {
            throw new IllegalArgumentException("A measurement hash needs a " + name);
        }
    }

    private static void appendDecimal(StringBuilder out, BigDecimal value) {
        if (value == null) {
            appendText(out, null);
        } else if (value.signum() == 0) {
            appendText(out, "0");
        } else {
            appendText(out, value.stripTrailingZeros().toPlainString());
        }
    }

    private static void appendText(StringBuilder out, String value) {
        if (value == null) {
            out.append("N;");
            return;
        }
        String normalised = Normalizer.normalize(value, Normalizer.Form.NFC);
        out.append('V').append(normalised.getBytes(StandardCharsets.UTF_8).length).append(':')
                .append(normalised).append(';');
    }
}
