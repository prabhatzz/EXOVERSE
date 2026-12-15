import { test as setup } from "@playwright/test";
import { runSql } from "./db";

/**
 * Runs after the backend has started (Flyway has migrated `exoverse_e2e`) and before the journey.
 * The rows are synthetic test fixtures, clearly named as such: no approved seed bundle exists yet,
 * and scientific content is never invented for tests.
 */
setup("load the synthetic journey fixture", () => {
  runSql(`
    DELETE FROM topic;
    DELETE FROM category;
    INSERT INTO category (slug, name, display_order) VALUES
      ('e2e-synthetic-collection', 'Synthetic E2E Collection', 1),
      ('e2e-empty-collection', 'Empty E2E Collection', 2);
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      SELECT 'e2e-synthetic-world', 'Synthetic E2E World', id, 'A synthetic topic for the end-to-end test.', 'OBSERVED', 'PUBLISHED'
      FROM category WHERE slug = 'e2e-synthetic-collection';
    INSERT INTO topic (slug, name, category_id, evidence_label, publication_status)
      SELECT 'e2e-synthetic-draft', 'Synthetic E2E Draft', id, 'OBSERVED', 'DRAFT'
      FROM category WHERE slug = 'e2e-synthetic-collection';
  `);
});
