package com.exoverse.db;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.SchemaFixture;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Pins the structure of V1__core_schema.sql: tables, keys, foreign-key actions, indexes,
 * checks, enum vocabularies and defaults. Specification: F3.1 final schema (v0.3 section 6 and 23,
 * Blueprint v0.4 section 3.2, SRS v2 FR-04, FR-08, FR-31, FR-32).
 */
class MigrationSchemaTest {

    private static JdbcTemplate jdbc;

    @BeforeAll
    static void migrate() {
        jdbc = SchemaFixture.migrated().jdbc;
    }

    private static Set<String> strings(String sql) {
        return new TreeSet<>(jdbc.query(sql, (rs, i) -> rs.getString(1)));
    }

    private static String columnType(String table, String column) {
        return jdbc.queryForObject(
                "SELECT column_type FROM information_schema.columns "
                        + "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?",
                String.class, table, column);
    }

    private static Set<String> set(String... values) {
        return new TreeSet<>(List.of(values));
    }

    @Test
    void flywayAppliesTheCoreSchemaAsVersionOne() {
        List<String> versions = jdbc.query(
                "SELECT version FROM flyway_schema_history WHERE success = 1 ORDER BY installed_rank",
                (rs, i) -> rs.getString(1));
        assertThat(versions).startsWith("1");
    }

    @Test
    void createsExactlyTheFifteenM3CoreTables() {
        assertThat(strings("SELECT table_name FROM information_schema.tables "
                + "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' "
                + "AND table_name <> 'flyway_schema_history'"))
                .containsExactlyInAnyOrder(
                        "category", "media_asset", "topic", "topic_alias", "property_definition",
                        "source", "topic_source", "topic_media", "topic_measurement",
                        "relationship_type", "topic_relationship", "discovery_event",
                        "experience", "experience_topic", "experience_media");
    }

    @Test
    void usesInnoDbAndUtf8mb4() {
        assertThat(strings("SELECT CONCAT(engine, '/', table_collation) FROM information_schema.tables "
                + "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' "
                + "AND table_name <> 'flyway_schema_history'"))
                .containsExactly("InnoDB/utf8mb4_0900_ai_ci");
    }

    @Test
    void primaryKeysMatchTheSpecification() {
        assertThat(strings("SELECT CONCAT(table_name, ':', GROUP_CONCAT(column_name ORDER BY seq_in_index)) "
                + "FROM information_schema.statistics WHERE table_schema = DATABASE() AND index_name = 'PRIMARY' "
                + "AND table_name <> 'flyway_schema_history' GROUP BY table_name"))
                .containsExactlyInAnyOrder(
                        "category:id", "media_asset:id", "topic:id", "topic_alias:id",
                        "property_definition:id", "source:id", "topic_source:topic_id,source_id",
                        "topic_media:topic_id,media_id", "topic_measurement:id", "relationship_type:id",
                        "topic_relationship:id", "discovery_event:id", "experience:id",
                        "experience_topic:experience_id,topic_id", "experience_media:experience_id,media_id");
    }

    @Test
    void foreignKeysAndTheirActionsMatchTheSpecification() {
        assertThat(strings("SELECT CONCAT(rc.constraint_name, '|', rc.table_name, '.', kcu.column_name, '->', "
                + "rc.referenced_table_name, '|', rc.delete_rule, '|', rc.update_rule) "
                + "FROM information_schema.referential_constraints rc "
                + "JOIN information_schema.key_column_usage kcu "
                + "ON kcu.constraint_schema = rc.constraint_schema AND kcu.constraint_name = rc.constraint_name "
                + "AND kcu.table_name = rc.table_name WHERE rc.constraint_schema = DATABASE()"))
                .containsExactlyInAnyOrder(
                        "fk_topic_category|topic.category_id->category|RESTRICT|RESTRICT",
                        "fk_topic_hero_media|topic.hero_media_id->media_asset|SET NULL|RESTRICT",
                        "fk_alias_topic|topic_alias.topic_id->topic|CASCADE|RESTRICT",
                        "fk_topic_source_topic|topic_source.topic_id->topic|CASCADE|RESTRICT",
                        "fk_topic_source_source|topic_source.source_id->source|RESTRICT|RESTRICT",
                        "fk_topic_media_topic|topic_media.topic_id->topic|CASCADE|RESTRICT",
                        "fk_topic_media_media|topic_media.media_id->media_asset|RESTRICT|RESTRICT",
                        "fk_tm_topic|topic_measurement.topic_id->topic|RESTRICT|RESTRICT",
                        "fk_tm_property|topic_measurement.property_id->property_definition|RESTRICT|RESTRICT",
                        "fk_tm_source|topic_measurement.source_id->source|RESTRICT|RESTRICT",
                        "fk_tm_superseded_by|topic_measurement.superseded_by_id->topic_measurement|RESTRICT|RESTRICT",
                        "fk_rel_source_topic|topic_relationship.source_topic_id->topic|RESTRICT|RESTRICT",
                        "fk_rel_target_topic|topic_relationship.target_topic_id->topic|RESTRICT|RESTRICT",
                        "fk_rel_type|topic_relationship.relationship_type_id->relationship_type|RESTRICT|RESTRICT",
                        "fk_rel_source|topic_relationship.source_id->source|RESTRICT|RESTRICT",
                        "fk_event_topic|discovery_event.topic_id->topic|RESTRICT|RESTRICT",
                        "fk_event_source|discovery_event.source_id->source|RESTRICT|RESTRICT",
                        "fk_exp_topic_experience|experience_topic.experience_id->experience|CASCADE|RESTRICT",
                        "fk_exp_topic_topic|experience_topic.topic_id->topic|RESTRICT|RESTRICT",
                        "fk_exp_media_experience|experience_media.experience_id->experience|CASCADE|RESTRICT",
                        "fk_exp_media_media|experience_media.media_id->media_asset|RESTRICT|RESTRICT");
    }

    @Test
    void measurementDatasetIdHasNoForeignKeyUntilM5() {
        assertThat(strings("SELECT column_name FROM information_schema.key_column_usage "
                + "WHERE table_schema = DATABASE() AND table_name = 'topic_measurement' "
                + "AND referenced_table_name IS NOT NULL"))
                .doesNotContain("dataset_id");
        assertThat(columnType("topic_measurement", "dataset_id")).isEqualTo("bigint");
    }

    @Test
    void uniqueKeysMatchTheSpecification() {
        assertThat(strings("SELECT CONCAT(index_name, '|', table_name, '|', GROUP_CONCAT(column_name ORDER BY seq_in_index)) "
                + "FROM information_schema.statistics WHERE table_schema = DATABASE() AND non_unique = 0 "
                + "AND index_name LIKE 'uk\\_%' GROUP BY table_name, index_name"))
                .containsExactlyInAnyOrder(
                        "uk_category_slug|category|slug",
                        "uk_media_storage_key|media_asset|storage_key",
                        "uk_topic_slug|topic|slug",
                        "uk_alias_topic_alias|topic_alias|topic_id,alias",
                        "uk_property_key|property_definition|property_key",
                        "uk_source_doi|source|doi",
                        "uk_source_arxiv|source|arxiv_id",
                        "uk_tm_hash|topic_measurement|measurement_hash",
                        "uk_tm_primary_guard|topic_measurement|topic_id,property_id,primary_guard",
                        "uk_relationship_type_code|relationship_type|code",
                        "uk_rel_edge|topic_relationship|source_topic_id,target_topic_id,relationship_type_id",
                        "uk_experience_slug|experience|slug");
    }

    @Test
    void secondaryIndexesMatchTheSpecification() {
        assertThat(strings("SELECT CONCAT(index_name, '|', table_name, '|', GROUP_CONCAT(column_name ORDER BY seq_in_index)) "
                + "FROM information_schema.statistics WHERE table_schema = DATABASE() AND non_unique = 1 "
                + "AND index_name LIKE 'idx\\_%' GROUP BY table_name, index_name"))
                .containsExactlyInAnyOrder(
                        "idx_topic_category_status_name|topic|category_id,publication_status,name",
                        "idx_tm_topic_status_primary|topic_measurement|topic_id,publication_status,is_primary",
                        "idx_tm_topic_property_status|topic_measurement|topic_id,property_id,publication_status",
                        "idx_rel_source_priority|topic_relationship|source_topic_id,display_priority",
                        "idx_rel_target|topic_relationship|target_topic_id",
                        "idx_event_topic_year|discovery_event|topic_id,event_year");
    }

    @Test
    void checkConstraintsMatchTheSpecification() {
        assertThat(strings("SELECT constraint_name FROM information_schema.check_constraints "
                + "WHERE constraint_schema = DATABASE()"))
                .containsExactlyInAnyOrder(
                        "ck_category_slug",
                        "ck_media_image_class", "ck_media_width_positive", "ck_media_height_positive",
                        "ck_media_size_nonneg",
                        "ck_topic_slug", "ck_topic_note_requires_status", "ck_topic_evidence_required",
                        "ck_experience_evidence_required", "ck_tm_evidence_required", "ck_tm_value_kind_required",
                        "ck_property_key", "ck_property_number_unit",
                        "ck_source_identity", "ck_source_precision_pair", "ck_source_precision_month",
                        "ck_source_precision_year",
                        "ck_tm_value_exclusive", "ck_tm_pub_one_value", "ck_tm_pub_unit",
                        "ck_tm_published_verified", "ck_tm_pub_date", "ck_tm_primary_published",
                        "ck_tm_limit_no_uncertainty", "ck_tm_unc_plus_nonneg", "ck_tm_unc_minus_nonneg",
                        "ck_tm_hash_hex", "ck_tm_raw_sha_hex",
                        "ck_rel_not_self",
                        "ck_event_has_when", "ck_event_year_agrees",
                        "ck_experience_slug");
    }

    @Test
    void evidenceLabelUsesTheV04VocabularyEverywhere() {
        String expected = "enum('OBSERVED','ESTABLISHED','THEORETICAL','HYPOTHESIS','SPECULATIVE')";
        assertThat(columnType("topic", "evidence_label")).isEqualTo(expected);
        assertThat(columnType("topic_measurement", "evidence_label")).isEqualTo(expected);
        assertThat(columnType("experience", "evidence_label")).isEqualTo(expected);
    }

    @Test
    void reviewerSetColumnsAreNullableEnumsGuardedByChecksBecauseMySqlDefaultsAnOmittedNotNullEnum() {
        // A NOT NULL ENUM without DEFAULT silently stores its first value (OBSERVED / MEASURED) when
        // an INSERT omits it. Nullable plus a CHECK turns an omission into a rejected statement.
        for (String column : List.of("topic.evidence_label", "experience.evidence_label",
                "topic_measurement.evidence_label", "topic_measurement.value_kind")) {
            String[] parts = column.split("\\.");
            List<String> row = jdbc.query(
                    "SELECT is_nullable, column_default FROM information_schema.columns WHERE table_schema = DATABASE() "
                            + "AND table_name = ? AND column_name = ?",
                    (rs, i) -> rs.getString(1) + "/" + rs.getString(2), parts[0], parts[1]);
            assertThat(row).as(column).containsExactly("YES/null");
        }
    }

    @Test
    void obsoleteV03EvidenceStatusColumnDoesNotExist() {
        assertThat(strings("SELECT column_name FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND column_name = 'evidence_status'")).isEmpty();
    }

    @Test
    void researchStatusIsASeparateTopicColumn() {
        assertThat(columnType("topic", "research_status")).isEqualTo("enum('NONE','UNDER_INVESTIGATION')");
        assertThat(columnType("topic", "research_status_note")).isEqualTo("varchar(255)");
    }

    @Test
    void valueKindIncludesModelPredictedButOnlyOnMeasurements() {
        assertThat(columnType("topic_measurement", "value_kind"))
                .isEqualTo("enum('MEASURED','DERIVED','ESTIMATED','THEORETICAL','MODEL_PREDICTED')");
    }

    @Test
    void statusEnumsMatchTheSpecification() {
        assertThat(columnType("topic", "publication_status")).isEqualTo("enum('DRAFT','PUBLISHED','RETIRED')");
        assertThat(columnType("topic_measurement", "publication_status"))
                .isEqualTo("enum('DRAFT','PUBLISHED','RETIRED')");
        assertThat(columnType("experience", "publication_status")).isEqualTo("enum('DRAFT','PUBLISHED','RETIRED')");
        assertThat(columnType("topic_measurement", "verification_status"))
                .isEqualTo("enum('UNVERIFIED','VERIFIED','DISPUTED')");
        assertThat(columnType("source", "verification_status"))
                .isEqualTo("enum('UNVERIFIED','VERIFIED','DISPUTED')");
        assertThat(columnType("topic_measurement", "limit_flag")).isEqualTo("enum('NONE','UPPER','LOWER')");
        assertThat(columnType("property_definition", "value_type")).isEqualTo("enum('NUMBER','TEXT')");
    }

    @Test
    void sourceMediaAndEventEnumsMatchTheSpecification() {
        assertThat(columnType("source", "source_type")).isEqualTo(
                "enum('JOURNAL_ARTICLE','PREPRINT','DATASET','ARCHIVE_RECORD','IMAGE_CREDIT','AGENCY_PAGE')");
        assertThat(columnType("source", "published_on_precision")).isEqualTo("enum('YEAR','MONTH','DAY')");
        assertThat(columnType("media_asset", "media_type")).isEqualTo("enum('IMAGE','VIDEO','MODEL_3D')");
        assertThat(columnType("media_asset", "image_class"))
                .isEqualTo("enum('OBSERVATION','SCIENTIFIC_VISUALIZATION','ARTIST_IMPRESSION')");
        assertThat(columnType("discovery_event", "event_type"))
                .isEqualTo("enum('PROPOSAL','PREDICTION','DETECTION','OBSERVATION','MISSION_MILESTONE')");
    }

    @Test
    void experienceTypeIsFreeTextUntilF36DefinesTheVocabulary() {
        assertThat(columnType("experience", "experience_type")).isEqualTo("varchar(40)");
    }

    @Test
    void mediaAssetUsesImageClassNotImageKind() {
        assertThat(strings("SELECT column_name FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = 'media_asset'"))
                .contains("image_class").doesNotContain("image_kind");
    }

    @Test
    void measurementNumbersAreNullableAndHaveNoDefaultSoMissingNeverBecomesZero() {
        for (String column : List.of("value_number", "value_text", "uncertainty_plus", "uncertainty_minus")) {
            List<String> row = jdbc.query(
                    "SELECT is_nullable, column_default FROM information_schema.columns "
                            + "WHERE table_schema = DATABASE() AND table_name = 'topic_measurement' AND column_name = ?",
                    (rs, i) -> rs.getString(1) + "/" + rs.getString(2), column);
            assertThat(row).as(column).containsExactly("YES/null");
        }
        assertThat(columnType("topic_measurement", "value_number")).isEqualTo("decimal(24,10)");
        assertThat(columnType("topic_measurement", "uncertainty_plus")).isEqualTo("decimal(24,10)");
        assertThat(columnType("topic_measurement", "uncertainty_minus")).isEqualTo("decimal(24,10)");
    }

    @Test
    void primaryGuardIsAStoredGeneratedColumn() {
        assertThat(strings("SELECT extra FROM information_schema.columns WHERE table_schema = DATABASE() "
                + "AND table_name = 'topic_measurement' AND column_name = 'primary_guard'"))
                .containsExactly("STORED GENERATED");
    }

    @Test
    void measurementHashAndChecksumAreFixedLengthColumns() {
        assertThat(columnType("topic_measurement", "measurement_hash")).isEqualTo("char(64)");
        assertThat(columnType("topic_measurement", "raw_sha256")).isEqualTo("char(64)");
    }

    @Test
    void noM5IngestionOrM9AccountTablesExist() {
        assertThat(strings("SELECT table_name FROM information_schema.tables WHERE table_schema = DATABASE()"))
                .doesNotContain("external_provider", "external_dataset", "ingestion_run", "staged_record",
                        "staged_measurement", "topic_external_ref", "app_user", "saved_topic",
                        "exploration_history", "ai_request_log");
    }
}
