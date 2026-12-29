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
 * Experience journey: one published SYNTHETIC_PLANET_VIEWER experience on the synthetic World. That type is the
 * mark that lets the frontend draw its invented planet; the seed loader refuses it, so no approved bundle can
 * carry it. Its title and description say it is a fixture, and the viewer uses no data from the row.
 *
 * Real-world journey: a topic named TRAPPIST-1e with a published PLANET_VIEWER experience, the only approved type,
 * to prove that a real world never gets the invented planet. It is a name and an address and nothing else: no
 * measurement, source or claim. It sits in the connections collection, and its texts avoid the words the other
 * journeys search for.
 *
 * Measurements journey: two properties on World, whose names say they are fixtures. One has a published primary
 * value, a published alternate and a DRAFT value; the other a text value. The numbers are made up, in a made-up
 * unit, and describe nothing real.
 *
 * Visibility journey (M4: no unpublished topic is reachable): a DRAFT and a RETIRED topic in the synthetic
 * collection, each with an alias. Their names and aliases share the words "Quarantined" and "Veiled", which
 * no published topic uses, so a search for them must find nothing. Their descriptions do say "fixture", so
 * the Explore search journey's "evidence fixture" results would grow if either leaked. Both are linked to
 * and from World and Fixture Node Alpha through the VERIFIED source, so only their publication status
 * hides them from Related topics and from Alpha's connections.
 */
setup("load the synthetic journey fixture", () => {
  runSql(`
    DELETE FROM experience_topic;
    DELETE FROM experience;
    DELETE FROM topic_relationship;
    DELETE FROM relationship_type;
    DELETE FROM topic_measurement;
    DELETE FROM property_definition;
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
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      SELECT 'trappist-1e', 'TRAPPIST-1e', id, 'A placeholder row for the browser tests; not real content.', 'OBSERVED', 'PUBLISHED'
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
    INSERT INTO topic (slug, name, category_id, short_description, evidence_label, publication_status)
      SELECT fixture.slug, fixture.name, category.id, 'A non-published fixture topic for the visibility journey; not real content.',
             fixture.evidence, fixture.status
      FROM category, (SELECT 'e2e-synthetic-quarantined-draft' AS slug, 'Quarantined Draft Waypoint' AS name, 'OBSERVED' AS evidence, 'DRAFT' AS status
                      UNION ALL SELECT 'e2e-synthetic-quarantined-retired', 'Quarantined Retired Waypoint', 'HYPOTHESIS', 'RETIRED') AS fixture
      WHERE category.slug = 'e2e-synthetic-collection';
    INSERT INTO topic_alias (topic_id, alias)
      SELECT t.id, fixture.alias
      FROM topic t JOIN (SELECT 'e2e-synthetic-quarantined-draft' AS slug, 'Veiled Draft Marker' AS alias
                         UNION ALL SELECT 'e2e-synthetic-quarantined-retired', 'Veiled Retired Marker') AS fixture
        ON fixture.slug = t.slug;
    -- World → Alpha, Alpha → Beta, and Alpha → the draft, which must never be shown. The visibility journey's
    -- edges, none of which may be shown either: World → its draft, its retired topic → World, Alpha → the
    -- retired topic, and the draft → Alpha.
    INSERT INTO topic_relationship (source_topic_id, target_topic_id, relationship_type_id, explanation, source_id)
      SELECT a.id, b.id, rt.id, 'Synthetic relationship for the end-to-end test.', s.id
      FROM (SELECT 'e2e-synthetic-world' AS a_slug, 'e2e-fixture-node-alpha' AS b_slug
            UNION ALL SELECT 'e2e-fixture-node-alpha', 'e2e-fixture-node-beta'
            UNION ALL SELECT 'e2e-fixture-node-alpha', 'e2e-synthetic-draft'
            UNION ALL SELECT 'e2e-synthetic-world', 'e2e-synthetic-quarantined-draft'
            UNION ALL SELECT 'e2e-synthetic-quarantined-retired', 'e2e-synthetic-world'
            UNION ALL SELECT 'e2e-fixture-node-alpha', 'e2e-synthetic-quarantined-retired'
            UNION ALL SELECT 'e2e-synthetic-quarantined-draft', 'e2e-fixture-node-alpha') AS edge
      JOIN topic a ON a.slug = edge.a_slug
      JOIN topic b ON b.slug = edge.b_slug
      JOIN relationship_type rt ON rt.code = 'E2E_SYNTHETIC'
      JOIN source s ON s.url = 'https://example.invalid/e2e-source';
    INSERT INTO property_definition (property_key, label, canonical_unit, value_type, display_order) VALUES
      ('e2e_fixture_number', 'Fixture number', 'fixture units', 'NUMBER', 1),
      ('e2e_fixture_text', 'Fixture text', NULL, 'TEXT', 2);
    INSERT INTO topic_measurement (topic_id, property_id, value_number, value_text, unit, uncertainty_plus, uncertainty_minus,
                                   value_kind, evidence_label, source_id, verification_status, publication_status, is_primary,
                                   measurement_hash, published_at)
      SELECT t.id, p.id, m.number_value, m.text_value, p.canonical_unit, m.plus, m.minus, m.kind, m.evidence, s.id,
             m.verification, m.publication, m.is_primary, SHA2(CONCAT('e2e-', m.name), 256),
             IF(m.publication = 'PUBLISHED', '2026-01-01', NULL)
      FROM (SELECT 'primary' AS name, 'e2e_fixture_number' AS property_key, 12.5 AS number_value, NULL AS text_value,
                   0.5 AS plus, 0.25 AS minus, 'DERIVED' AS kind, 'ESTABLISHED' AS evidence,
                   'VERIFIED' AS verification, 'PUBLISHED' AS publication, TRUE AS is_primary
            UNION ALL SELECT 'alternate', 'e2e_fixture_number', 13.75, NULL, NULL, NULL, 'ESTIMATED', 'THEORETICAL', 'VERIFIED', 'PUBLISHED', FALSE
            UNION ALL SELECT 'draft', 'e2e_fixture_number', 98.75, NULL, NULL, NULL, 'ESTIMATED', 'THEORETICAL', 'UNVERIFIED', 'DRAFT', FALSE
            UNION ALL SELECT 'text', 'e2e_fixture_text', NULL, 'Fixture class', NULL, NULL, 'ESTIMATED', 'HYPOTHESIS', 'VERIFIED', 'PUBLISHED', TRUE) AS m
      JOIN topic t ON t.slug = 'e2e-synthetic-world'
      JOIN property_definition p ON p.property_key = m.property_key
      JOIN source s ON s.url = 'https://example.invalid/e2e-source';
    INSERT INTO experience (slug, title, experience_type, evidence_label, description, publication_status) VALUES
      ('e2e-synthetic-planet-viewer', 'Synthetic E2E Planet Viewer', 'SYNTHETIC_PLANET_VIEWER', 'THEORETICAL',
       'A synthetic experience for the end-to-end test; not real content.', 'PUBLISHED'),
      ('e2e-real-world-planet-viewer', 'Placeholder Planet Viewer', 'PLANET_VIEWER', 'THEORETICAL',
       'A placeholder experience for the browser tests; not real content.', 'PUBLISHED');
    INSERT INTO experience_topic (experience_id, topic_id)
      SELECT e.id, t.id FROM experience e, topic t
      WHERE (e.slug = 'e2e-synthetic-planet-viewer' AND t.slug = 'e2e-synthetic-world')
         OR (e.slug = 'e2e-real-world-planet-viewer' AND t.slug = 'trappist-1e');
    -- Rebuild both tables with their full-text indexes. After a MySQL restart, rows that are deleted and written
    -- again before the first search can be missing from the index, or counted twice (MySQL 8.4.13): searches then
    -- find fewer topics than there are, on this run and the next ones.
    ALTER TABLE topic FORCE;
    ALTER TABLE topic_alias FORCE;
  `);
});
