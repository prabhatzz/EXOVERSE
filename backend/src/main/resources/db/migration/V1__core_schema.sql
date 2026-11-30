-- =============================================================================================
-- V1__core_schema.sql: the 15 M3 core tables.
--
-- Sources: Technical Blueprint v0.3 section 6 (tables, keys, indexes) and section 23
-- (measurement model), Blueprint v0.4 section 3.2 (evidence_label, research_status,
-- value_kind), SRS v2.0 FR-04, FR-08, FR-31, FR-32, and the approved F3.1 schema decisions.
--
-- Not in this migration, by design:
--   * M5 tables: external_provider, external_dataset, ingestion_run, staged_record,
--     staged_measurement, topic_external_ref, and the provider columns on media_asset.
--     topic_measurement.dataset_id exists but has no foreign key until M5.
--   * M9 tables: app_user, saved_topic, exploration_history.
--   * Search indexes (FULLTEXT) arrive with F3.2; relationship data arrives with F3.3.
--
-- Conventions:
--   * Flyway never edits an applied migration; later changes are new versions.
--   * Every content-bearing foreign key is ON DELETE RESTRICT so provenance cannot be
--     deleted by accident. Pure join rows and topic_alias are removed with their parent.
--   * Missing values are NULL. No measurement column has a default, so an omitted value can
--     never become zero.
--   * evidence_label and value_kind are reviewer-set and must never be defaulted. MySQL
--     silently stores the FIRST enum value (OBSERVED / MEASURED, the strongest claims) when an
--     INSERT omits a NOT NULL ENUM column that has no DEFAULT, even in strict mode. So these
--     four columns (topic, experience and topic_measurement evidence_label, and
--     topic_measurement value_kind) are declared NULL and guarded by a named CHECK
--     (ck_*_required ... IS NOT NULL): an omitted or NULL value is rejected, and the ENUM
--     vocabulary is unchanged. Every INSERT (seed, importer) must name them explicitly.
--   * Regex checks use REGEXP_LIKE(..., 'c') because the default collation is
--     case-insensitive and these rules must be case-sensitive.
-- =============================================================================================

-- 1. category ---------------------------------------------------------------------------------
CREATE TABLE category (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    slug          VARCHAR(120) NOT NULL,
    name          VARCHAR(120) NOT NULL,
    display_order INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_category_slug UNIQUE (slug),
    CONSTRAINT ck_category_slug CHECK (REGEXP_LIKE(slug, '^[a-z0-9-]{1,120}$', 'c'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 2. media_asset ------------------------------------------------------------------------------
-- Created before topic because topic.hero_media_id points here. image_class is the SRS v2
-- FR-08 name ("image class"); it is required for images and forbidden for other media.
CREATE TABLE media_asset (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    storage_key     VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    media_type      ENUM ('IMAGE', 'VIDEO', 'MODEL_3D') NOT NULL,
    image_class     ENUM ('OBSERVATION', 'SCIENTIFIC_VISUALIZATION', 'ARTIST_IMPRESSION') NULL,
    caption         VARCHAR(500) NULL,
    alt_text        VARCHAR(500) NULL,
    creator         VARCHAR(255) NULL,
    license         VARCHAR(255) NOT NULL,
    width           INT          NULL,
    height          INT          NULL,
    file_size_bytes BIGINT       NULL,
    model_format    VARCHAR(40)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_media_storage_key UNIQUE (storage_key),
    CONSTRAINT ck_media_image_class CHECK (
        (media_type = 'IMAGE' AND image_class IS NOT NULL)
        OR (media_type <> 'IMAGE' AND image_class IS NULL)),
    CONSTRAINT ck_media_width_positive CHECK (width IS NULL OR width > 0),
    CONSTRAINT ck_media_height_positive CHECK (height IS NULL OR height > 0),
    CONSTRAINT ck_media_size_nonneg CHECK (file_size_bytes IS NULL OR file_size_bytes >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 3. topic ------------------------------------------------------------------------------------
-- evidence_label (v0.4 section 3.2) replaces v0.3's evidence_status. research_status is a
-- separate axis ("Under investigation", SRS FR-32) and never a synonym for HYPOTHESIS.
CREATE TABLE topic (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    slug                 VARCHAR(120) NOT NULL,
    name                 VARCHAR(255) NOT NULL,
    category_id          BIGINT       NOT NULL,
    short_description    VARCHAR(500) NULL,
    long_description     TEXT         NULL,
    evidence_label       ENUM ('OBSERVED', 'ESTABLISHED', 'THEORETICAL', 'HYPOTHESIS', 'SPECULATIVE') NULL,
    research_status      ENUM ('NONE', 'UNDER_INVESTIGATION') NOT NULL DEFAULT 'NONE',
    research_status_note VARCHAR(255) NULL,
    publication_status   ENUM ('DRAFT', 'PUBLISHED', 'RETIRED') NOT NULL DEFAULT 'DRAFT',
    hero_media_id        BIGINT       NULL,
    created_at           DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at           DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    CONSTRAINT uk_topic_slug UNIQUE (slug),
    INDEX idx_topic_category_status_name (category_id, publication_status, name),
    CONSTRAINT fk_topic_category FOREIGN KEY (category_id) REFERENCES category (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_topic_hero_media FOREIGN KEY (hero_media_id) REFERENCES media_asset (id)
        ON DELETE SET NULL ON UPDATE RESTRICT,
    CONSTRAINT ck_topic_slug CHECK (REGEXP_LIKE(slug, '^[a-z0-9-]{1,120}$', 'c')),
    CONSTRAINT ck_topic_note_requires_status CHECK (research_status_note IS NULL OR research_status <> 'NONE'),
    CONSTRAINT ck_topic_evidence_required CHECK (evidence_label IS NOT NULL)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 4. topic_alias ------------------------------------------------------------------------------
CREATE TABLE topic_alias (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    topic_id BIGINT       NOT NULL,
    alias    VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_alias_topic_alias UNIQUE (topic_id, alias),
    CONSTRAINT fk_alias_topic FOREIGN KEY (topic_id) REFERENCES topic (id)
        ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 5. property_definition ----------------------------------------------------------------------
-- Names one kind of fact once. A NUMBER property must name a unit; unitless quantities use
-- the explicit text 'dimensionless' rather than NULL.
CREATE TABLE property_definition (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    property_key   VARCHAR(80)  NOT NULL,
    label          VARCHAR(120) NOT NULL,
    canonical_unit VARCHAR(60)  NULL,
    value_type     ENUM ('NUMBER', 'TEXT') NOT NULL DEFAULT 'NUMBER',
    display_order  INT          NOT NULL DEFAULT 0,
    description    VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_property_key UNIQUE (property_key),
    CONSTRAINT ck_property_key CHECK (REGEXP_LIKE(property_key, '^[a-z0-9_]{1,80}$', 'c')),
    CONSTRAINT ck_property_number_unit CHECK (
        value_type <> 'NUMBER' OR (canonical_unit IS NOT NULL AND CHAR_LENGTH(TRIM(canonical_unit)) > 0))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 6. source -----------------------------------------------------------------------------------
-- A scientific reference (not a provider). Every source must have a stable identity: a DOI,
-- an arXiv id or a URL. published_on is stored as a full DATE for sorting, and
-- published_on_precision says how much of it is real: YEAR stores January 1, MONTH stores the
-- first of the month. The API shows the date at its true precision.
CREATE TABLE source (
    id                     BIGINT       NOT NULL AUTO_INCREMENT,
    reference_label        VARCHAR(120) NOT NULL,
    title                  VARCHAR(500) NOT NULL,
    publisher              VARCHAR(255) NULL,
    source_type            ENUM ('JOURNAL_ARTICLE', 'PREPRINT', 'DATASET', 'ARCHIVE_RECORD', 'IMAGE_CREDIT', 'AGENCY_PAGE') NOT NULL,
    doi                    VARCHAR(255) NULL,
    arxiv_id               VARCHAR(40)  NULL,
    url                    VARCHAR(1000) NULL,
    retrieved_on           DATE         NULL,
    published_on           DATE         NULL,
    published_on_precision ENUM ('YEAR', 'MONTH', 'DAY') NULL,
    license_note           VARCHAR(500) NULL,
    verification_status    ENUM ('UNVERIFIED', 'VERIFIED', 'DISPUTED') NOT NULL DEFAULT 'UNVERIFIED',
    PRIMARY KEY (id),
    CONSTRAINT uk_source_doi UNIQUE (doi),
    CONSTRAINT uk_source_arxiv UNIQUE (arxiv_id),
    CONSTRAINT ck_source_identity CHECK (doi IS NOT NULL OR arxiv_id IS NOT NULL OR url IS NOT NULL),
    CONSTRAINT ck_source_precision_pair CHECK ((published_on IS NULL) = (published_on_precision IS NULL)),
    CONSTRAINT ck_source_precision_month CHECK (
        published_on_precision IS NULL OR published_on_precision <> 'MONTH' OR DAY(published_on) = 1),
    CONSTRAINT ck_source_precision_year CHECK (
        published_on_precision IS NULL OR published_on_precision <> 'YEAR'
        OR (MONTH(published_on) = 1 AND DAY(published_on) = 1))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 7. topic_source -----------------------------------------------------------------------------
CREATE TABLE topic_source (
    topic_id  BIGINT NOT NULL,
    source_id BIGINT NOT NULL,
    PRIMARY KEY (topic_id, source_id),
    CONSTRAINT fk_topic_source_topic FOREIGN KEY (topic_id) REFERENCES topic (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_topic_source_source FOREIGN KEY (source_id) REFERENCES source (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 8. topic_media ------------------------------------------------------------------------------
CREATE TABLE topic_media (
    topic_id      BIGINT NOT NULL,
    media_id      BIGINT NOT NULL,
    display_order INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (topic_id, media_id),
    CONSTRAINT fk_topic_media_topic FOREIGN KEY (topic_id) REFERENCES topic (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_topic_media_media FOREIGN KEY (media_id) REFERENCES media_asset (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 9. topic_measurement ------------------------------------------------------------------------
-- One value of one property of one topic, as reported by one reference. Append-only: a
-- correction is a new row (superseded_by_id), a withdrawal is RETIRED, never a delete.
--   * uncertainty_minus holds a non-negative magnitude. NASA's err2 is negative; the
--     importer and seed convert it to its absolute value.
--   * Numbers and uncertainties have no default: unknown stays NULL, never 0.
--   * A published row must be VERIFIED (ck_tm_published_verified).
--   * Known limitation: "a row cannot supersede itself" (superseded_by_id <> id) cannot be a
--     CHECK, because MySQL rejects a CHECK constraint that refers to an AUTO_INCREMENT column
--     ("cannot refer to an auto-increment column", observed on MySQL 8.4). The publishing
--     service must enforce it; v0.3 deliberately rules out triggers (section 23). Nothing in
--     M3 writes superseded_by_id.
--   * primary_guard is 1 only for a current published primary; the unique key on
--     (topic_id, property_id, primary_guard) then allows at most one such row, while any
--     number of NULL-guard rows (alternates, superseded, retired, draft) may coexist.
CREATE TABLE topic_measurement (
    id                  BIGINT         NOT NULL AUTO_INCREMENT,
    topic_id            BIGINT         NOT NULL,
    property_id         BIGINT         NOT NULL,
    value_number        DECIMAL(24, 10) NULL,
    value_text          VARCHAR(500)   NULL,
    unit                VARCHAR(60)    NULL,
    uncertainty_plus    DECIMAL(24, 10) NULL,
    uncertainty_minus   DECIMAL(24, 10) NULL,
    limit_flag          ENUM ('NONE', 'UPPER', 'LOWER') NOT NULL DEFAULT 'NONE',
    original_value      VARCHAR(100)   NULL,
    original_unit       VARCHAR(60)    NULL,
    value_kind          ENUM ('MEASURED', 'DERIVED', 'ESTIMATED', 'THEORETICAL', 'MODEL_PREDICTED') NULL,
    evidence_label      ENUM ('OBSERVED', 'ESTABLISHED', 'THEORETICAL', 'HYPOTHESIS', 'SPECULATIVE') NULL,
    source_id           BIGINT         NOT NULL,
    dataset_id          BIGINT         NULL,
    dataset_version     VARCHAR(80)    NULL,
    external_record_id  VARCHAR(255)   NULL,
    provider_row_date   DATE           NULL,
    retrieved_at        DATETIME(3)    NULL,
    raw_sha256          CHAR(64)       NULL,
    verification_status ENUM ('UNVERIFIED', 'VERIFIED', 'DISPUTED') NOT NULL DEFAULT 'UNVERIFIED',
    publication_status  ENUM ('DRAFT', 'PUBLISHED', 'RETIRED') NOT NULL DEFAULT 'DRAFT',
    is_primary          BOOLEAN        NOT NULL DEFAULT FALSE,
    superseded_by_id    BIGINT         NULL,
    selection_note      VARCHAR(500)   NULL,
    measurement_hash    CHAR(64)       NOT NULL,
    published_at        DATETIME(3)    NULL,
    primary_guard       TINYINT GENERATED ALWAYS AS (
        CASE WHEN is_primary AND publication_status = 'PUBLISHED' AND superseded_by_id IS NULL
             THEN 1 ELSE NULL END) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uk_tm_hash UNIQUE (measurement_hash),
    CONSTRAINT uk_tm_primary_guard UNIQUE (topic_id, property_id, primary_guard),
    INDEX idx_tm_topic_status_primary (topic_id, publication_status, is_primary),
    INDEX idx_tm_topic_property_status (topic_id, property_id, publication_status),
    CONSTRAINT fk_tm_topic FOREIGN KEY (topic_id) REFERENCES topic (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_tm_property FOREIGN KEY (property_id) REFERENCES property_definition (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_tm_source FOREIGN KEY (source_id) REFERENCES source (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_tm_superseded_by FOREIGN KEY (superseded_by_id) REFERENCES topic_measurement (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_tm_value_kind_required CHECK (value_kind IS NOT NULL),
    CONSTRAINT ck_tm_evidence_required CHECK (evidence_label IS NOT NULL),
    CONSTRAINT ck_tm_value_exclusive CHECK (value_number IS NULL OR value_text IS NULL),
    CONSTRAINT ck_tm_pub_one_value CHECK (
        publication_status <> 'PUBLISHED' OR ((value_number IS NULL) <> (value_text IS NULL))),
    CONSTRAINT ck_tm_pub_unit CHECK (
        publication_status <> 'PUBLISHED' OR value_number IS NULL OR unit IS NOT NULL),
    CONSTRAINT ck_tm_published_verified CHECK (
        publication_status <> 'PUBLISHED' OR verification_status = 'VERIFIED'),
    CONSTRAINT ck_tm_pub_date CHECK (publication_status <> 'PUBLISHED' OR published_at IS NOT NULL),
    CONSTRAINT ck_tm_primary_published CHECK (
        NOT is_primary OR (publication_status = 'PUBLISHED' AND superseded_by_id IS NULL)),
    CONSTRAINT ck_tm_limit_no_uncertainty CHECK (
        limit_flag = 'NONE' OR (uncertainty_plus IS NULL AND uncertainty_minus IS NULL)),
    CONSTRAINT ck_tm_unc_plus_nonneg CHECK (uncertainty_plus IS NULL OR uncertainty_plus >= 0),
    CONSTRAINT ck_tm_unc_minus_nonneg CHECK (uncertainty_minus IS NULL OR uncertainty_minus >= 0),
    CONSTRAINT ck_tm_hash_hex CHECK (REGEXP_LIKE(measurement_hash, '^[0-9a-f]{64}$', 'c')),
    CONSTRAINT ck_tm_raw_sha_hex CHECK (raw_sha256 IS NULL OR REGEXP_LIKE(raw_sha256, '^[0-9a-f]{64}$', 'c'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 10. relationship_type -----------------------------------------------------------------------
CREATE TABLE relationship_type (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    code          VARCHAR(40)  NOT NULL,
    label         VARCHAR(120) NOT NULL,
    inverse_label VARCHAR(120) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_relationship_type_code UNIQUE (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 11. topic_relationship ----------------------------------------------------------------------
CREATE TABLE topic_relationship (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    source_topic_id      BIGINT       NOT NULL,
    target_topic_id      BIGINT       NOT NULL,
    relationship_type_id BIGINT       NOT NULL,
    explanation          VARCHAR(500) NULL,
    source_id            BIGINT       NULL,
    display_priority     INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_rel_edge UNIQUE (source_topic_id, target_topic_id, relationship_type_id),
    INDEX idx_rel_source_priority (source_topic_id, display_priority),
    INDEX idx_rel_target (target_topic_id),
    CONSTRAINT fk_rel_source_topic FOREIGN KEY (source_topic_id) REFERENCES topic (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_rel_target_topic FOREIGN KEY (target_topic_id) REFERENCES topic (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_rel_type FOREIGN KEY (relationship_type_id) REFERENCES relationship_type (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_rel_source FOREIGN KEY (source_id) REFERENCES source (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_rel_not_self CHECK (source_topic_id <> target_topic_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 12. discovery_event -------------------------------------------------------------------------
-- event_type values are the SRS v2 section 6 list. event_year / event_date keep the precision
-- the source gives; when both are present their years must agree.
CREATE TABLE discovery_event (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    topic_id    BIGINT        NOT NULL,
    event_year  INT           NULL,
    event_date  DATE          NULL,
    event_type  ENUM ('PROPOSAL', 'PREDICTION', 'DETECTION', 'OBSERVATION', 'MISSION_MILESTONE') NOT NULL,
    description VARCHAR(1000) NOT NULL,
    source_id   BIGINT        NULL,
    PRIMARY KEY (id),
    INDEX idx_event_topic_year (topic_id, event_year),
    CONSTRAINT fk_event_topic FOREIGN KEY (topic_id) REFERENCES topic (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_event_source FOREIGN KEY (source_id) REFERENCES source (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_event_has_when CHECK (event_year IS NOT NULL OR event_date IS NOT NULL),
    CONSTRAINT ck_event_year_agrees CHECK (
        event_year IS NULL OR event_date IS NULL OR event_year = YEAR(event_date))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 13. experience ------------------------------------------------------------------------------
-- experience_type is free text (VARCHAR(40)) until F3.6 defines the vocabulary.
CREATE TABLE experience (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    slug               VARCHAR(120) NOT NULL,
    title              VARCHAR(255) NOT NULL,
    experience_type    VARCHAR(40)  NOT NULL,
    evidence_label     ENUM ('OBSERVED', 'ESTABLISHED', 'THEORETICAL', 'HYPOTHESIS', 'SPECULATIVE') NULL,
    description        TEXT         NULL,
    config             JSON         NULL,
    publication_status ENUM ('DRAFT', 'PUBLISHED', 'RETIRED') NOT NULL DEFAULT 'DRAFT',
    PRIMARY KEY (id),
    CONSTRAINT uk_experience_slug UNIQUE (slug),
    CONSTRAINT ck_experience_slug CHECK (REGEXP_LIKE(slug, '^[a-z0-9-]{1,120}$', 'c')),
    CONSTRAINT ck_experience_evidence_required CHECK (evidence_label IS NOT NULL)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 14. experience_topic ------------------------------------------------------------------------
CREATE TABLE experience_topic (
    experience_id BIGINT NOT NULL,
    topic_id      BIGINT NOT NULL,
    PRIMARY KEY (experience_id, topic_id),
    CONSTRAINT fk_exp_topic_experience FOREIGN KEY (experience_id) REFERENCES experience (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_exp_topic_topic FOREIGN KEY (topic_id) REFERENCES topic (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 15. experience_media ------------------------------------------------------------------------
CREATE TABLE experience_media (
    experience_id BIGINT      NOT NULL,
    media_id      BIGINT      NOT NULL,
    role          VARCHAR(60) NULL,
    PRIMARY KEY (experience_id, media_id),
    CONSTRAINT fk_exp_media_experience FOREIGN KEY (experience_id) REFERENCES experience (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_exp_media_media FOREIGN KEY (media_id) REFERENCES media_asset (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
