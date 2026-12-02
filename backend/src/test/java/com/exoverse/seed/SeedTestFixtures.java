package com.exoverse.seed;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * A tiny, clearly <b>synthetic</b> archive fixture in the same shape as the committed NASA one
 * (an array of records with {@code pl_refname}, {@code <field>}, {@code <field>err1},
 * {@code <field>err2} and {@code <field>lim}), plus its metadata file. The names, references and
 * numbers are artificial. Used to test the fixture cross-check without any real data.
 */
final class SeedTestFixtures {

    static final String FILE = "synthetic-ps.json";
    static final String METADATA_FILE = "synthetic-ps-metadata.json";

    /** Reference tokens of the two synthetic records. */
    static final String RECORD_A = "SYNTHETIC_A_2020";
    static final String RECORD_B = "SYNTHETIC_B_2021";

    static final String FIXTURE_JSON = """
            [
            {"pl_name": "SYNTHETIC-1 b", "pl_refname": "<a refstr=SYNTHETIC_A_2020 href=https://example.invalid/a target=ref>Synthetic A 2020</a>", "default_flag": 1, "syn_radius": 321.5, "syn_radiuserr1": 0.5, "syn_radiuserr2": -0.25, "syn_radiuslim": 0, "syn_count": 3, "syn_counterr1": null, "syn_counterr2": null, "syn_countlim": 0},
            {"pl_name": "SYNTHETIC-1 b", "pl_refname": "<a refstr=SYNTHETIC_B_2021 href=https://example.invalid/b target=ref>Synthetic B 2021</a>", "default_flag": 0, "syn_radius": 888.5000, "syn_radiuserr1": 0.5000, "syn_radiuserr2": -0.5000, "syn_radiuslim": 0, "syn_count": 5, "syn_counterr1": null, "syn_counterr2": null, "syn_countlim": 1, "syn_blank": null}
            ]
            """;

    static final String SHA256 = sha256(FIXTURE_JSON.getBytes(StandardCharsets.UTF_8));

    /** The retrieval time in the metadata, to the microsecond; bundles carry it to the millisecond. */
    static final String RETRIEVED_AT_UTC = "2000-01-02T03:04:05.678912Z";
    static final String RETRIEVED_AT = "2000-01-02T03:04:05.678";

    static String metadataJson(String sha256, int recordCount) {
        return "{\"source\": \"synthetic\", \"fixtureFile\": \"" + FILE + "\", \"recordCount\": " + recordCount
                + ", \"retrievedAtUtc\": \"" + RETRIEVED_AT_UTC + "\", \"sha256\": \"" + sha256 + "\"}";
    }

    private SeedTestFixtures() {
    }

    /** Writes the synthetic fixture and its metadata into {@code directory}, and returns it. */
    static Path write(Path directory) {
        return write(directory, FIXTURE_JSON, metadataJson(SHA256, 2));
    }

    static Path write(Path directory, String fixtureJson, String metadataJson) {
        try {
            Files.createDirectories(directory);
            Files.write(directory.resolve(FILE), fixtureJson.getBytes(StandardCharsets.UTF_8));
            Files.write(directory.resolve(METADATA_FILE), metadataJson.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return directory;
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
