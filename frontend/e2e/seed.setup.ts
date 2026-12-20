import { test as setup } from "@playwright/test";
import { runSql } from "./db";

/**
 * Runs after the backend has started (Flyway has migrated `exoverse_e2e`) and before the journey.
 * The rows are synthetic test fixtures, clearly named as such: no approved seed bundle exists yet,
 * and scientific content is never invented for tests.
 *
 * Connections journey: World → Fixture Node Alpha → Fixture Node Beta, through one synthetic VERIFIED
 * source. The two fixture topics sit in their own collection, and their names and hooks avoid the words
 * "synthetic" and "e2e", so the other journeys' search results and collection counts stay as they were.
 *
 * Evidence filter journey: 22 published HYPOTHESIS topics and 2 SPECULATIVE ones in their own collection,
 * so the filtered list runs to a second page of 20, plus a HYPOTHESIS draft that must never be listed and
 * one HYPOTHESIS "outlier" in the connections collection that the collection filter must remove. Their
 * names and hooks follow the same rule as above.
 *
 * Experience journey: one published PLANET_VIEWER experience (the only approved type) on the synthetic
 * World. Its title and description say it is a fixture; the viewer itself shows a plain sphere and uses
 * no data from the row.
 */
setup("load the synthetic journey fixture", () => {
  runSql(`
    DELETE FROM experience_topic;
    DELETE FROM experience;
    DELETE FROM topic_relationship;
    DELETE FROM relationship_type;
    DELETE FROM topic;
    DELETE FROM source;
    DELETE FROM category;
    INSERT INTO category (slug, name, display_order) VALUES
      ('e2e-synthetic-collection', 'Synthetic E2E Collection', 1),
      ('e2e-empty-collection', 'Empty E2E Collection', 2),
      ('e2e-connections-collection', 'Synthetic E2E Connections', 3),
      ('e2e-evidence-collection', 'Evidence Fixture Collection', 4);
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      SELECT fixture.slug, fixture.name, category.id, 'A fixture topic for the connections journey; not real content.', 'OBSERVED', 'PUBLISHED'
      FROM category, (SELECT 'e2e-fixture-node-alpha' AS slug, 'Fixture Node Alpha' AS name
                      UNION ALL SELECT 'e2e-fixture-node-beta', 'Fixture Node Beta') AS fixture
      WHERE category.slug = 'e2e-connections-collection';
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      WITH RECURSIVE n (i) AS (SELECT 1 UNION ALL SELECT i + 1 FROM n WHERE i < 22)
      SELECT CONCAT('e2e-evidence-h', LPAD(i, 2, '0')), CONCAT('Evidence Fixture H', LPAD(i, 2, '0')), category.id,
             'A fixture topic for the evidence filter journey; not real content.', 'HYPOTHESIS', 'PUBLISHED'
      FROM n, category WHERE category.slug = 'e2e-evidence-collection';
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      SELECT fixture.slug, fixture.name, category.id, 'A fixture topic for the evidence filter journey; not real content.',
             fixture.evidence, fixture.status
      FROM category, (SELECT 'e2e-evidence-s01' AS slug, 'Evidence Fixture S01' AS name, 'SPECULATIVE' AS evidence, 'PUBLISHED' AS status
                      UNION ALL SELECT 'e2e-evidence-s02', 'Evidence Fixture S02', 'SPECULATIVE', 'PUBLISHED'
                      UNION ALL SELECT 'e2e-evidence-h00-draft', 'Evidence Fixture H00 Draft', 'HYPOTHESIS', 'DRAFT') AS fixture
      WHERE category.slug = 'e2e-evidence-collection';
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      SELECT 'e2e-evidence-outlier', 'Evidence Fixture Outlier', id,
             'A fixture topic for the evidence filter journey; not real content.', 'HYPOTHESIS', 'PUBLISHED'
      FROM category WHERE slug = 'e2e-connections-collection';
    INSERT INTO source (reference_label, title, source_type, url, verification_status) VALUES
      ('Synthetic E2E source', 'Synthetic source for the end-to-end test', 'DATASET', 'https://example.invalid/e2e-source', 'VERIFIED');
    INSERT INTO relationship_type (code, label, inverse_label) VALUES
      ('E2E_SYNTHETIC', 'Synthetic link to', 'Synthetic link from');
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      SELECT 'e2e-synthetic-world', 'Synthetic E2E World', id, 'A synthetic topic for the end-to-end test.', 'OBSERVED', 'PUBLISHED'
      FROM category WHERE slug = 'e2e-synthetic-collection';
    INSERT INTO topic (slug, name, category_id, evidence_label, publication_status)
      SELECT 'e2e-synthetic-draft', 'Synthetic E2E Draft', id, 'OBSERVED', 'DRAFT'
      FROM category WHERE slug = 'e2e-synthetic-collection';
    -- World → Alpha, Alpha → Beta, and Alpha → the draft, which must never be shown.
    INSERT INTO topic_relationship (source_topic_id, target_topic_id, relationship_type_id, explanation, source_id)
      SELECT a.id, b.id, rt.id, 'Synthetic relationship for the end-to-end test.', s.id
      FROM (SELECT 'e2e-synthetic-world' AS a_slug, 'e2e-fixture-node-alpha' AS b_slug
            UNION ALL SELECT 'e2e-fixture-node-alpha', 'e2e-fixture-node-beta'
            UNION ALL SELECT 'e2e-fixture-node-alpha', 'e2e-synthetic-draft') AS edge
      JOIN topic a ON a.slug = edge.a_slug
      JOIN topic b ON b.slug = edge.b_slug
      JOIN relationship_type rt ON rt.code = 'E2E_SYNTHETIC'
      JOIN source s ON s.url = 'https://example.invalid/e2e-source';
    INSERT INTO experience (slug, title, experience_type, evidence_label, description, publication_status) VALUES
      ('e2e-synthetic-planet-viewer', 'Synthetic E2E Planet Viewer', 'PLANET_VIEWER', 'THEORETICAL',
       'A synthetic experience for the end-to-end test; not real content.', 'PUBLISHED');
    INSERT INTO experience_topic (experience_id, topic_id)
      SELECT e.id, t.id FROM experience e, topic t
      WHERE e.slug = 'e2e-synthetic-planet-viewer' AND t.slug = 'e2e-synthetic-world';
  `);
});
