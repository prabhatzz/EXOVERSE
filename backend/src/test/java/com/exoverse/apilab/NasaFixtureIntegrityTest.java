package com.exoverse.apilab;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The committed NASA fixture is read-only evidence. Its bytes must still match the SHA-256 and
 * record count written in its metadata file, so a seed bundle that cites the fixture checksum
 * cannot silently drift from the fixture.
 */
class NasaFixtureIntegrityTest {

    private static byte[] resource(String name) throws Exception {
        try (InputStream in = NasaFixtureIntegrityTest.class.getResourceAsStream("/fixtures/nasa/" + name)) {
            assertThat(in).as(name).isNotNull();
            return in.readAllBytes();
        }
    }

    @Test
    void theFixtureBytesMatchTheChecksumAndRecordCountInItsMetadata() throws Exception {
        byte[] fixture = resource("trappist-1e-ps.json");
        JsonNode metadata = JsonMapper.builder().build().readTree(new String(resource("trappist-1e-ps-metadata.json"),
                java.nio.charset.StandardCharsets.UTF_8));

        String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(fixture));

        assertThat(sha).isEqualTo(metadata.get("sha256").asString());
        assertThat(NasaTapResponseValidator.validate(new String(fixture, java.nio.charset.StandardCharsets.UTF_8),
                "TRAPPIST-1 e")).isEqualTo(metadata.get("recordCount").asInt());
    }
}
