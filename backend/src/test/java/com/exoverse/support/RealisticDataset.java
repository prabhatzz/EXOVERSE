package com.exoverse.support;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/**
 * A synthetic dataset of realistic size and shape in a private, freshly migrated database (performance
 * document, sections 6 and 12: M4 needs "realistic dataset tests"). Nothing in it is scientific data:
 * every name says "Synthetic" and every number is computed from a row number.
 *
 * <p>The atlas is planned for tens to hundreds of topics; this holds {@value #TOPICS}, so a plan or a page
 * that works here has room to spare. The shape matters as much as the size: one collection holds half the
 * topics and one holds none, every name is shared by two topics (so only the slug can order them), some
 * topics are DRAFT or RETIRED, and one topic, the hub, is linked from {@value #HUB_LINKS} others.
 */
public final class RealisticDataset {

    public static final int TOPICS = 2_000;
    public static final int ALIASES = 2 * TOPICS;
    public static final int HUB_LINKS = 300;
    public static final int RELATIONSHIPS = 3 * TOPICS + HUB_LINKS;
    public static final int MEASUREMENTS = 5 * TOPICS;

    /** Holds half of all topics. */
    public static final String LARGE_CATEGORY = "syn-collection-1";
    /** Holds a twelfth of them. */
    public static final String SMALL_CATEGORY = "syn-collection-5";
    public static final String EMPTY_CATEGORY = "syn-collection-8";

    /** Published, with far more connections than any response may carry. */
    public static final String HUB = "syn-topic-0002";
    /** Published, with the six connections every topic has. */
    public static final String ORDINARY = "syn-topic-1003";
    /** A word in the short description of every fourth topic and nowhere else. */
    public static final String COMMON_WORD = "lanternlike";

    /** Rows n = 1 to 10,000, without a recursive query, whose depth MySQL limits to 1,000. */
    private static final String NUMBERS = """
            WITH d (x) AS (VALUES ROW(0), ROW(1), ROW(2), ROW(3), ROW(4), ROW(5), ROW(6), ROW(7), ROW(8), ROW(9)),
                 numbers (n) AS (SELECT 1 + a.x + 10 * b.x + 100 * c.x + 1000 * e.x FROM d a, d b, d c, d e)
            """;

    public final DataSource dataSource;
    public final JdbcTemplate jdbc;

    private RealisticDataset(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbc = new JdbcTemplate(dataSource);
    }

    public static RealisticDataset create() {
        RealisticDataset dataset = new RealisticDataset(MySqlTestDatabase.freshMigratedDataSource());
        dataset.insertAll();
        return dataset;
    }

    /** A SELECT, as MySQL's statement summary normalizes it, and how often it ran. */
    public record Executed(String sql, long times) {
    }

    /**
     * Runs {@code work}, on whatever connections it uses, and returns every SELECT it caused in this database.
     * Tests run one after another, so clearing the server's statement summary disturbs nobody. The driver's own
     * {@code SELECT @@...} is left out.
     */
    public List<Executed> selectsOf(Runnable work) {
        jdbc.execute("TRUNCATE TABLE performance_schema.events_statements_summary_by_digest");
        work.run();
        return jdbc.query("""
                SELECT DIGEST_TEXT, COUNT_STAR
                FROM performance_schema.events_statements_summary_by_digest
                WHERE SCHEMA_NAME = DATABASE()
                  AND DIGEST_TEXT LIKE 'SELECT%' AND DIGEST_TEXT NOT LIKE 'SELECT @@%'
                ORDER BY FIRST_SEEN
                """, (rs, row) -> new Executed(rs.getString(1), rs.getLong(2)));
    }

    /**
     * How many rows one query makes MySQL read, from tables, indexes and its own temporary tables. Unlike a
     * timing, it does not depend on the machine. It comes from the session's {@code Handler_read} counters:
     * the statement summary's {@code SUM_ROWS_EXAMINED} leaves out what the branches of a UNION read, which is
     * most of the work of these queries.
     */
    public long rowsReadBy(Consumer<NamedParameterJdbcTemplate> query) {
        try (Connection connection = dataSource.getConnection()) {
            JdbcTemplate session = new JdbcTemplate(new SingleConnectionDataSource(connection, true));
            session.execute("FLUSH STATUS");
            query.accept(new NamedParameterJdbcTemplate(session));
            return session.query("SHOW SESSION STATUS LIKE 'Handler_read%'", (rs, row) -> rs.getLong(2))
                    .stream().mapToLong(Long::longValue).sum();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private void insertAll() {
        for (int i = 1; i <= 8; i++) {
            jdbc.update("INSERT INTO category (slug, name, display_order) VALUES (?, ?, ?)",
                    "syn-collection-" + i, "Synthetic collection " + i, i);
        }
        // Half the topics in collection 1, the rest spread over 2 to 7. Every twelfth is unpublished.
        jdbc.update("""
                INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
                """ + NUMBERS + """
                SELECT CONCAT('syn-topic-', LPAD(n, 4, '0')),
                       CONCAT('Synthetic body ', LPAD(MOD((n DIV 2) * 389, 1009), 4, '0')),
                       c.id,
                       CONCAT('A synthetic row for volume tests', IF(MOD(n, 4) = 0, ', lanternlike.', '.')),
                       ELT(1 + MOD(n, 5), 'OBSERVED', 'ESTABLISHED', 'THEORETICAL', 'HYPOTHESIS', 'SPECULATIVE'),
                       CASE MOD(n, 24) WHEN 0 THEN 'DRAFT' WHEN 12 THEN 'RETIRED' ELSE 'PUBLISHED' END
                FROM numbers
                JOIN category c ON c.slug = CONCAT('syn-collection-', IF(MOD(n, 2) = 0, 1, 2 + MOD(n DIV 2, 6)))
                WHERE n <= ?
                """, TOPICS);
        jdbc.update("""
                INSERT INTO topic_alias (topic_id, alias)
                SELECT t.id, CONCAT(k.prefix, SUBSTRING(t.slug, 11))
                FROM topic t JOIN (SELECT 'SYN-' AS prefix UNION ALL SELECT 'Synthetic designation ') k
                """);
        jdbc.update("""
                INSERT INTO source (reference_label, title, source_type, doi, verification_status)
                """ + NUMBERS + """
                SELECT CONCAT('Synthetic source ', n), CONCAT('Synthetic title ', n), 'DATASET',
                       CONCAT('10.9999/syn.volume.', n), 'VERIFIED'
                FROM numbers WHERE n <= 40
                """);
        jdbc.update("""
                INSERT INTO relationship_type (code, label, inverse_label) VALUES
                  ('SYN_NEAR', 'synthetic near', 'synthetic near, inverse'),
                  ('SYN_PART', 'synthetic part of', 'synthetic contains')
                """);
        // Every topic links to three others, so every topic has six connections.
        relate("SYN_NEAR", """
                JOIN (SELECT 1 AS step UNION ALL SELECT 7 UNION ALL SELECT 31) steps
                JOIN topic b ON b.slug = CONCAT('syn-topic-', LPAD(1 + MOD(n - 1 + step, 2000), 4, '0'))
                """, "n <= 2000", "step");
        relate("SYN_PART", "JOIN topic b ON b.slug = '" + HUB + "'", "n BETWEEN 101 AND " + (100 + HUB_LINKS), "n");
        for (int i = 1; i <= 5; i++) {
            jdbc.update("""
                    INSERT INTO property_definition (property_key, label, canonical_unit, value_type, display_order)
                    VALUES (?, ?, 'synthetic units', 'NUMBER', ?)
                    """, "syn_volume_" + i, "Synthetic quantity " + i, i);
        }
        jdbc.update("""
                INSERT INTO topic_measurement (topic_id, property_id, value_number, unit, value_kind, evidence_label,
                                               source_id, verification_status, publication_status, is_primary,
                                               measurement_hash, published_at)
                SELECT t.id, p.id, t.id + p.display_order / 10, 'synthetic units', 'ESTIMATED', 'THEORETICAL', s.id,
                       'VERIFIED', 'PUBLISHED', TRUE, SHA2(CONCAT(t.slug, p.property_key), 256), '2026-01-01'
                FROM topic t
                JOIN property_definition p
                JOIN source s ON s.doi = CONCAT('10.9999/syn.volume.', 1 + MOD(t.id, 40))
                """);
        // The optimizer's statistics, which MySQL otherwise refreshes some time later.
        jdbc.execute("ANALYZE TABLE category, topic, topic_alias, source, relationship_type, topic_relationship, "
                + "property_definition, topic_measurement");
        expect("topic", TOPICS);
        expect("topic_alias", ALIASES);
        expect("topic_relationship", RELATIONSHIPS);
        expect("topic_measurement", MEASUREMENTS);
    }

    private void relate(String type, String target, String range, String priority) {
        jdbc.update("""
                INSERT INTO topic_relationship (source_topic_id, target_topic_id, relationship_type_id, explanation,
                                                source_id, display_priority)
                """ + NUMBERS + """
                SELECT a.id, b.id, rt.id, 'A synthetic relationship for volume tests.', s.id, %s
                FROM numbers
                JOIN topic a ON a.slug = CONCAT('syn-topic-', LPAD(n, 4, '0'))
                %s
                JOIN relationship_type rt ON rt.code = '%s'
                JOIN source s ON s.doi = CONCAT('10.9999/syn.volume.', 1 + MOD(n, 40))
                WHERE %s
                """.formatted(priority, target, type, range));
    }

    private void expect(String table, int rows) {
        Map<String, Object> counted = jdbc.queryForMap("SELECT COUNT(*) AS n FROM " + table);
        if (((Number) counted.get("n")).intValue() != rows) {
            throw new IllegalStateException(table + " should hold " + rows + " rows, but holds " + counted.get("n"));
        }
    }
}
