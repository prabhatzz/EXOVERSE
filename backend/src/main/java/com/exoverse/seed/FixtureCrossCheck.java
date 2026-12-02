package com.exoverse.seed;

import com.exoverse.seed.SeedBundle.Measurement;
import com.exoverse.seed.SeedBundle.Origin;
import com.exoverse.topics.domain.LimitFlag;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Checks every measurement whose origin is {@code fixture} against the committed archive
 * fixture itself, so the bundle's numbers and provenance are not merely trusted.
 *
 * <p>For each such row it verifies, <b>before any database access</b>:
 *
 * <ul>
 *   <li>the fixture file's SHA-256 equals the checksum in its metadata file, and equals the
 *       row's {@code rawSha256};
 *   <li>the row's {@code retrievedAt} equals the metadata's retrieval time (to the millisecond);
 *   <li>exactly one fixture record carries the named reference ({@code refstr=...} in its
 *       {@code pl_refname});
 *   <li>that record has a value in the named field, equal to the row's {@code valueNumber};
 *   <li>the row's uncertainties equal the record's {@code <field>err1} and the magnitude of
 *       {@code <field>err2} (the archive stores the lower error as a negative number), and its
 *       limit flag matches {@code <field>lim} (1 upper, -1 lower, 0 or absent none);
 *   <li>a recorded {@code originalValue} is numerically the fixture's value.
 * </ul>
 *
 * <p>What it cannot check: the fixture has no unit column, so units, and which paper a reference
 * label stands for, remain the owner's reviewed statements. Paper-sourced rows are not touched.
 */
public final class FixtureCrossCheck {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .build();

    private FixtureCrossCheck() {
    }

    /** @throws SeedBundleException listing every disagreement with the fixture */
    public static void validate(SeedBundle bundle, Path fixtureDirectory) {
        List<String> errors = check(bundle, fixtureDirectory);
        if (!errors.isEmpty()) {
            throw new SeedBundleException("The seed bundle disagrees with the committed fixture:\n - "
                    + String.join("\n - ", errors));
        }
    }

    public static List<String> check(SeedBundle bundle, Path fixtureDirectory) {
        List<Measurement> rows = bundle.measurements().stream()
                .filter(m -> "fixture".equals(m.origin().type()))
                .toList();
        List<String> errors = new ArrayList<>();
        if (rows.isEmpty()) {
            return errors;
        }
        if (fixtureDirectory == null) {
            errors.add("the bundle has " + rows.size() + " fixture-origin row(s) but no fixture directory was given "
                    + "(--fixtures), so their values cannot be checked");
            return errors;
        }

        Map<String, Fixture> loaded = new HashMap<>();
        for (Measurement m : rows) {
            Origin origin = m.origin();
            if (origin.fixtureFile() == null || origin.record() == null || origin.field() == null) {
                continue; // the bundle validator reports the missing names
            }
            String label = "measurement " + m.topicSlug() + " / " + m.propertyKey() + " / " + m.sourceIdentity();
            if (!loaded.containsKey(origin.fixtureFile())) {
                loaded.put(origin.fixtureFile(), Fixture.load(fixtureDirectory, origin.fixtureFile(), errors));
            }
            Fixture fixture = loaded.get(origin.fixtureFile());
            if (fixture != null) {
                checkRow(errors, label, m, fixture);
            }
        }
        return errors;
    }

    // ---- one row against the fixture ------------------------------------------------------------

    private static void checkRow(List<String> errors, String label, Measurement m, Fixture fixture) {
        Origin origin = m.origin();
        if (!fixture.sha256.equals(m.rawSha256())) {
            errors.add(label + ": rawSha256 is " + m.rawSha256() + " but the committed fixture "
                    + origin.fixtureFile() + " has SHA-256 " + fixture.sha256);
        }
        if (!fixture.retrievedAt.equals(m.retrievedAt())) {
            errors.add(label + ": retrievedAt is " + m.retrievedAt() + " but the fixture metadata says "
                    + fixture.retrievedAt);
        }

        Pattern reference = Pattern.compile("refstr=" + Pattern.quote(origin.record()) + "(?=[\\s>])");
        List<Map<String, Object>> matches = fixture.records.stream()
                .filter(r -> r.get("pl_refname") instanceof String text && reference.matcher(text).find())
                .toList();
        if (matches.size() != 1) {
            errors.add(label + ": " + matches.size() + " fixture records carry the reference '" + origin.record()
                    + "' (exactly one is required)");
            return;
        }
        Map<String, Object> record = matches.get(0);
        String field = origin.field();

        if (!record.containsKey(field)) {
            errors.add(label + ": '" + field + "' is not a column of the fixture");
            return;
        }
        BigDecimal value = decimal(errors, label, field, record.get(field));
        if (value == null) {
            errors.add(label + ": the fixture record for '" + origin.record() + "' has no value in '" + field + "'");
            return;
        }
        if (m.valueNumber() == null) {
            errors.add(label + ": a fixture-origin row needs valueNumber");
        } else if (m.valueNumber().compareTo(value) != 0) {
            errors.add(label + ": valueNumber is " + m.valueNumber().toPlainString() + " but the fixture has "
                    + value.toPlainString() + " in '" + field + "'");
        }
        if (m.valueText() != null) {
            errors.add(label + ": a fixture-origin row has a numeric value, not valueText");
        }

        LimitFlag limit = limit(errors, label, field, record.get(field + "lim"));
        if (limit != null && m.limitFlag() != limit) {
            errors.add(label + ": limitFlag is " + m.limitFlag() + " but the fixture's '" + field + "lim' means "
                    + limit);
        }
        if (limit == LimitFlag.NONE) {
            compareUncertainty(errors, label, "uncertaintyPlus", m.uncertaintyPlus(),
                    decimal(errors, label, field + "err1", record.get(field + "err1")));
            BigDecimal lower = decimal(errors, label, field + "err2", record.get(field + "err2"));
            compareUncertainty(errors, label, "uncertaintyMinus", m.uncertaintyMinus(),
                    lower == null ? null : lower.abs());
        }

        if (m.originalValue() != null) {
            try {
                if (new BigDecimal(m.originalValue().trim()).compareTo(value) != 0) {
                    errors.add(label + ": originalValue '" + m.originalValue() + "' is not the fixture's value "
                            + value.toPlainString());
                }
            } catch (NumberFormatException e) {
                errors.add(label + ": originalValue '" + m.originalValue() + "' is not numeric, so it cannot be "
                        + "checked against the fixture");
            }
        }
    }

    private static void compareUncertainty(List<String> errors, String label, String name, BigDecimal bundle,
            BigDecimal fixture) {
        boolean same = bundle == null ? fixture == null : fixture != null && bundle.compareTo(fixture) == 0;
        if (!same) {
            errors.add(label + ": " + name + " is " + (bundle == null ? "absent" : bundle.toPlainString())
                    + " but the fixture has " + (fixture == null ? "none" : fixture.toPlainString()));
        }
    }

    /** NASA's limit flag: 1 upper limit, -1 lower limit, 0 or absent not a limit. */
    private static LimitFlag limit(List<String> errors, String label, String field, Object raw) {
        BigDecimal flag = decimal(errors, label, field + "lim", raw);
        if (flag == null || flag.signum() == 0) {
            return LimitFlag.NONE;
        }
        if (flag.compareTo(BigDecimal.ONE) == 0) {
            return LimitFlag.UPPER;
        }
        if (flag.compareTo(BigDecimal.ONE.negate()) == 0) {
            return LimitFlag.LOWER;
        }
        errors.add(label + ": the fixture's '" + field + "lim' is " + flag + ", not 1, -1 or 0");
        return null;
    }

    /** A fixture cell as a decimal; absent, null and blank cells are null. */
    private static BigDecimal decimal(List<String> errors, String label, String name, Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof BigDecimal decimal) {
            return decimal;
        }
        if (raw instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        if (raw instanceof String text) {
            if (text.isBlank()) {
                return null;
            }
            try {
                return new BigDecimal(text.trim());
            } catch (NumberFormatException e) {
                errors.add(label + ": the fixture value '" + text + "' in '" + name + "' is not a number");
                return null;
            }
        }
        errors.add(label + ": the fixture value in '" + name + "' is not a number");
        return null;
    }

    // ---- the fixture file -----------------------------------------------------------------------

    /** A committed fixture: its bytes' checksum, its metadata, and its records. */
    private static final class Fixture {

        final String sha256;
        final LocalDateTime retrievedAt;
        final List<Map<String, Object>> records;

        private Fixture(String sha256, LocalDateTime retrievedAt, List<Map<String, Object>> records) {
            this.sha256 = sha256;
            this.retrievedAt = retrievedAt;
            this.records = records;
        }

        /** Loads and verifies a fixture; returns null (with the reasons in {@code errors}) if it cannot be trusted. */
        @SuppressWarnings("unchecked")
        static Fixture load(Path directory, String fileName, List<String> errors) {
            String what = "fixture " + fileName;
            if (!fileName.equals(Path.of(fileName).getFileName().toString()) || !fileName.endsWith(".json")) {
                errors.add(what + ": the fixture file must be a plain .json file name inside the fixture directory");
                return null;
            }
            String metadataName = fileName.substring(0, fileName.length() - ".json".length()) + "-metadata.json";
            try {
                byte[] bytes = Files.readAllBytes(directory.resolve(fileName));
                byte[] metadataBytes = Files.readAllBytes(directory.resolve(metadataName));
                String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));

                Object metadataParsed = MAPPER.readValue(new String(metadataBytes, StandardCharsets.UTF_8), Object.class);
                Object recordsParsed = MAPPER.readValue(new String(bytes, StandardCharsets.UTF_8), Object.class);
                if (!(metadataParsed instanceof Map<?, ?> metadata)) {
                    errors.add(what + ": " + metadataName + " is not a JSON object");
                    return null;
                }
                if (!(recordsParsed instanceof List<?> list) || list.isEmpty()
                        || !list.stream().allMatch(item -> item instanceof Map<?, ?>)) {
                    errors.add(what + ": must be a non-empty JSON array of records");
                    return null;
                }

                Object recorded = metadata.get("sha256");
                if (!sha.equals(recorded)) {
                    errors.add(what + ": its SHA-256 is " + sha + " but " + metadataName + " records " + recorded
                            + " (the fixture has been modified)");
                    return null;
                }
                Object count = metadata.get("recordCount");
                if (count instanceof Number number && number.intValue() != list.size()) {
                    errors.add(what + ": has " + list.size() + " records but the metadata says " + number);
                    return null;
                }
                Object retrieved = metadata.get("retrievedAtUtc");
                if (!(retrieved instanceof String text)) {
                    errors.add(what + ": " + metadataName + " has no retrievedAtUtc");
                    return null;
                }
                LocalDateTime retrievedAt = LocalDateTime.ofInstant(Instant.parse(text), ZoneOffset.UTC)
                        .truncatedTo(ChronoUnit.MILLIS);
                return new Fixture(sha, retrievedAt, (List<Map<String, Object>>) (List<?>) list);
            } catch (IOException e) {
                errors.add(what + ": cannot read the fixture or its metadata: " + e.getMessage());
            } catch (JacksonException e) {
                errors.add(what + ": is not valid JSON: " + e.getOriginalMessage());
            } catch (DateTimeParseException e) {
                errors.add(what + ": retrievedAtUtc is not an ISO instant");
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 is required by the JDK", e);
            }
            return null;
        }
    }
}
