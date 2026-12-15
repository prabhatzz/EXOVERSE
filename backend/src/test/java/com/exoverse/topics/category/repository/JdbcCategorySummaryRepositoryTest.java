package com.exoverse.topics.category.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.category.api.dto.CategorySummaryDto;
import javax.sql.DataSource;
import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Verifies the category summary SQL against real MySQL 8.4 (a private Flyway-migrated database):
 * published-only counts, zero-count categories and the display order. All data is synthetic.
 */
class JdbcCategorySummaryRepositoryTest {

    private static JdbcTemplate jdbc;
    private static SchemaFixture db;
    private static JdbcCategorySummaryRepository repository;

    @BeforeAll
    static void migrateOnce() {
        DataSource dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        db = SchemaFixture.on(jdbc);
        repository = new JdbcCategorySummaryRepository(new NamedParameterJdbcTemplate(jdbc));
    }

    @BeforeEach
    void resetTables() {
        jdbc.update("DELETE FROM topic");
        jdbc.update("DELETE FROM category");
    }

    private long category(String slug, String name, int displayOrder) {
        return db.insert("category", "slug", slug, "name", name, "display_order", displayOrder);
    }

    private void topic(long categoryId, String slug, String status) {
        db.insert("topic", "slug", slug, "name", "Synthetic " + slug, "category_id", categoryId,
                "evidence_label", "OBSERVED", "publication_status", status);
    }

    @Test
    void countsOnlyPublishedTopicsSoDraftsAndRetiredTopicsStayInvisible() {
        long c = category("syn-cat", "Synthetic category", 1);
        topic(c, "syn-pub-1", "PUBLISHED");
        topic(c, "syn-pub-2", "PUBLISHED");
        topic(c, "syn-draft", "DRAFT");
        topic(c, "syn-retired", "RETIRED");

        assertThat(repository.findAllWithPublishedTopicCounts())
                .containsExactly(new CategorySummaryDto("syn-cat", "Synthetic category", 2));
    }

    @Test
    void keepsCategoriesWithoutPublishedTopicsWithACountOfZero() {
        long onlyDraft = category("syn-only-draft", "Synthetic only draft", 1);
        category("syn-empty", "Synthetic empty", 2);
        topic(onlyDraft, "syn-draft", "DRAFT");

        assertThat(repository.findAllWithPublishedTopicCounts())
                .extracting(CategorySummaryDto::slug, CategorySummaryDto::publishedTopicCount)
                .containsExactly(Tuple.tuple("syn-only-draft", 0L), Tuple.tuple("syn-empty", 0L));
    }

    @Test
    void ordersByDisplayOrderThenNameThenSlug() {
        category("syn-c", "Beta", 2);
        category("syn-b", "Alpha", 2);
        category("syn-a", "Alpha", 2);
        category("syn-z", "Zeta", 1);

        assertThat(repository.findAllWithPublishedTopicCounts()).extracting(CategorySummaryDto::slug)
                .containsExactly("syn-z", "syn-a", "syn-b", "syn-c");
    }

    @Test
    void noCategoriesGivesAnEmptyList() {
        assertThat(repository.findAllWithPublishedTopicCounts()).isEmpty();
    }
}
