-- =============================================================================================
-- V2__topic_search_indexes.sql: FULLTEXT search indexes for F3.2 Topic Search API.
--
-- Sources: Technical Blueprint v0.3 section 6 ("Indexing recommendations") and section 2 G5
-- ("MySQL FULLTEXT on name, aliases and short description, with LIKE fallback for short terms"),
-- retained in Blueprint v0.4; V1__core_schema.sql header ("Search indexes (FULLTEXT) arrive
-- with F3.2").
--
-- Conventions:
--   * Schema only. No scientific topic, alias or measurement seed data lives in Flyway;
--     reviewed scientific content uses the separate seed bundle workflow.
--   * long_description is intentionally excluded from FULLTEXT per Blueprint v0.3 section 6.
--   * F3.2 escaped LIKE prefix fallback applies only to topic.name and topic_alias.alias, not to
--     short_description (FULLTEXT-only on that column). Sub-3-character queries that exist only in
--     short_description therefore do not match.
--   * topic_alias(topic_id) is already covered as the leading column of uk_alias_topic_alias
--     (topic_id, alias) in V1, so no redundant single-column FK index is added.
-- =============================================================================================

ALTER TABLE topic
    ADD FULLTEXT INDEX ft_topic_name_short_desc (name, short_description);

ALTER TABLE topic_alias
    ADD FULLTEXT INDEX ft_topic_alias_alias (alias);
