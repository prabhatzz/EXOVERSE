package com.exoverse.seed;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** The relationship rules over the whole tables, against real MySQL 8.4. All data is synthetic. */
class RelationshipInvariantRulesTest {

    private DataSource dataSource;
    private JdbcTemplate jdbc;
    private SchemaFixture db;
    private long categoryId;
    private long verified;
    private long type;
    private long a;
    private long b;

    @BeforeEach
    void freshMigratedDatabase() {
        dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        db = SchemaFixture.on(jdbc);
        categoryId = db.insert("category", "slug", "syn-category", "name", "Synthetic category");
        verified = source("10.9999/syn.verified", "VERIFIED");
        type = db.insert("relationship_type", "code", "SYN_TYPE", "label", "synthetic", "inverse_label",
                "synthetic inverse");
        a = db.topic("syn-a", categoryId, "PUBLISHED");
        b = db.topic("syn-b", categoryId, "PUBLISHED");
    }

    private long source(String doi, String status) {
        return db.insert("source", "reference_label", "Synthetic", "title", "Synthetic " + doi,
                "source_type", "JOURNAL_ARTICLE", "doi", doi, "verification_status", status);
    }

    private long edge(long from, long to, long typeId, String explanation, Long sourceId) {
        return db.insert("topic_relationship", "source_topic_id", from, "target_topic_id", to,
                "relationship_type_id", typeId, "explanation", explanation, "source_id", sourceId,
                "display_priority", 1);
    }

    private Map<String, List<String>> violations() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return RelationshipInvariantRules.violations(connection);
        }
    }

    @Test
    void anEmptyDatabaseAndAWellFormedEdgeHaveNoViolations() throws SQLException {
        assertThat(violations()).isEmpty();

        edge(a, b, type, "Synthetic explanation.", verified);

        assertThat(violations()).isEmpty();
    }

    @Test
    void aMissingOrNonVerifiedSourceOnAnEdgeBetweenPublishedTopicsIsAViolation() throws SQLException {
        long c = db.topic("syn-c", categoryId, "PUBLISHED");
        long d = db.topic("syn-d", categoryId, "PUBLISHED");
        edge(a, b, type, "Synthetic explanation.", null);
        edge(a, c, type, "Synthetic explanation.", source("10.9999/syn.unverified", "UNVERIFIED"));
        edge(a, d, type, "Synthetic explanation.", source("10.9999/syn.disputed", "DISPUTED"));

        assertThat(violations()).containsOnlyKeys(RelationshipInvariantRules.SOURCE_NOT_VERIFIED);
        assertThat(violations().get(RelationshipInvariantRules.SOURCE_NOT_VERIFIED)).hasSize(3);
    }

    @Test
    void theSourceRuleIgnoresEdgesThatAreNotPubliclyReachable() throws SQLException {
        long draft = db.topic("syn-draft", categoryId, "DRAFT");
        edge(a, draft, type, "Synthetic explanation.", null);

        assertThat(violations()).isEmpty();
    }

    @Test
    void aReciprocalEdgeWithTheSameTypeIsReportedOnce() throws SQLException {
        edge(a, b, type, "Synthetic explanation.", verified);
        edge(b, a, type, "Synthetic reverse.", verified);

        assertThat(violations()).containsOnlyKeys(RelationshipInvariantRules.RECIPROCAL_SAME_TYPE);
        assertThat(violations().get(RelationshipInvariantRules.RECIPROCAL_SAME_TYPE))
                .containsExactly("syn-a <-> syn-b (SYN_TYPE)");
    }

    @Test
    void reciprocalEdgesOfDifferentTypesAreNotAViolation() throws SQLException {
        long other = db.insert("relationship_type", "code", "SYN_OTHER", "label", "other", "inverse_label",
                "other inverse");
        edge(a, b, type, "Synthetic explanation.", verified);
        edge(b, a, other, "Synthetic reverse.", verified);

        assertThat(violations()).isEmpty();
    }

    @Test
    void aMissingOrBlankExplanationIsAViolation() throws SQLException {
        long c = db.topic("syn-c", categoryId, "PUBLISHED");
        edge(a, b, type, null, verified);
        edge(a, c, type, "   ", verified);

        assertThat(violations()).containsOnlyKeys(RelationshipInvariantRules.EXPLANATION_BLANK);
        assertThat(violations().get(RelationshipInvariantRules.EXPLANATION_BLANK)).hasSize(2);
    }

    @Test
    void aTypeInUseWithABlankLabelOrAMissingOrBlankInverseLabelIsAViolation() throws SQLException {
        long noInverse = db.insert("relationship_type", "code", "SYN_NO_INVERSE", "label", "label");
        long blankInverse = db.insert("relationship_type", "code", "SYN_BLANK_INVERSE", "label", "label",
                "inverse_label", "  ");
        long blankLabel = db.insert("relationship_type", "code", "SYN_BLANK_LABEL", "label", " ", "inverse_label",
                "inverse");
        db.insert("relationship_type", "code", "SYN_UNUSED", "label", "label"); // unused: not reported
        long c = db.topic("syn-c", categoryId, "PUBLISHED");
        long d = db.topic("syn-d", categoryId, "PUBLISHED");
        edge(a, b, noInverse, "Synthetic explanation.", verified);
        edge(a, c, blankInverse, "Synthetic explanation.", verified);
        edge(a, d, blankLabel, "Synthetic explanation.", verified);

        assertThat(violations()).containsOnlyKeys(RelationshipInvariantRules.TYPE_LABEL_BLANK);
        assertThat(violations().get(RelationshipInvariantRules.TYPE_LABEL_BLANK))
                .containsExactly("SYN_BLANK_INVERSE", "SYN_BLANK_LABEL", "SYN_NO_INVERSE");
    }

    @Test
    void theMainSeedRulesAreUnaffectedByRelationshipData() throws SQLException {
        edge(a, b, type, null, null); // violates the relationship rules only

        try (Connection connection = dataSource.getConnection()) {
            assertThat(SeedInvariantRules.violations(connection)).isEmpty();
        }
        assertThat(violations()).isNotEmpty();
    }
}
