# TRAPPIST-1e Visitor Experience and Backend Plan

**Status:** planning document for review. Documentation only. No application code, API, DTO, schema, migration, media asset or infrastructure is changed by this document, and nothing here is approved until the owner approves it.

**Principle:** Simple by default. Scientific depth on demand.

**Prepared against:** branch `feature/trappist-1e-experience-design`, cut from the local `develop` tip `37d4731` (includes F3.1, merged as PR #16). Inspected on 2026-12-01.

## How to read this document

Every statement carries one of four labels.

| Label | Meaning |
| --- | --- |
| **VERIFIED** | Checked this session in the repository, a document in `docs/`, or the fixture. |
| **EXISTING** | Implemented in the repository today (a subset of VERIFIED, used for code). |
| **PROPOSED** | A design suggestion. Not approved. |
| **UNRESOLVED** | A decision, source or fact that is missing. Listed in section 9.3. |

All example sentences are illustrative wording. No number in this document is an approved scientific value. Fixture values are *candidate* values: they are exactly what the NASA Exoplanet Archive returned, and they stay candidates until the supporting paper has been checked (section 4).

### Source documents and limits of this review

| Document | Used as | Note |
| --- | --- | --- |
| `CLAUDE.md` | Working rules | VERIFIED |
| `docs/UI_UX_REFERENCE.md` | Visitor-first UX direction | VERIFIED. Pending amendment, not normative |
| SRS v2.0 | Requirements, milestone table (section 12) | VERIFIED |
| Technical Blueprint v0.4 | Architecture, Release 2 milestones, Q17 | VERIFIED. Delta-style: contains no M0 to M8 detail |
| Technical Blueprint v0.3 | M3 feature cards F3.0 to F3.6, API table, M5 cards, M4 and M6 summaries | **Not in the repository.** I read a copy of the v0.3 `.docx` from the owner's Downloads folder (permission given earlier in this project). It is used here as the inherited baseline only, and every v0.3-derived statement should be re-checked if v0.3 is added to `docs/` |
| Visual Guide v2.0, Homepage Breakdown v0.2 | Evidence labels, visual class, media specs | VERIFIED |
| `docs/EXOVERSE_PERFORMANCE_AND_SCALABILITY.md` | Performance and media guidance | VERIFIED |
| NASA fixture and metadata | `backend/src/test/resources/fixtures/nasa/` | VERIFIED. SHA-256 `b717c411…06ec5` matches the metadata file |
| "Measurement-selection documentation" | Named in the brief | **Does not exist in the repository.** There is no `docs/seed/` folder and no V2 migration. Selection of primaries is therefore still an open task (U1) |

---

## 1. Backend implementation audit and remaining work

### 1.1 What was verified on `develop`

- **EXISTING:** Spring Boot 4.2.0 / Java 21 application; `GlobalExceptionHandler` (ProblemDetail, `TOPIC_NOT_FOUND`); CORS configuration; Actuator `health` and `info`; Flyway `V1__core_schema.sql` (15 tables); the topic read stack (`TopicController`, `TopicService`, three repositories, `TopicMapper`, nine DTOs, six entities, `MeasurementHash`, `SourceIdentity`); the NASA TAP fixture, metadata, validator and fetcher (test sources only).
- **EXISTING:** `.github/workflows/backend-ci.yml` (build and test on pull requests and pushes to `develop`) and `branch-policy.yml`. Docker Compose runs MySQL 8.4 only. *(Note, 20 December 2026: outdated. Since PR #46, Compose in `infrastructure/docker/` runs two stacks: MySQL, the API and the Vite development server; or, with `docker-compose.prod.yml`, MySQL, the API and Nginx. See Blueprint v0.4 §6.3.)*
- **Test run:** `./mvnw -B clean verify` on this branch: see section 1.5.
- **Not present (VERIFIED):** any V2 migration; any seed data; any `frontend/` code (the folder holds `.gitkeep`); any `package.json`; any Dockerfile or `.dockerignore`; any frontend CI; any controller other than `TopicController`.

### 1.2 Conflicts between documents and code (reported, not resolved)

| # | Finding | Why it matters |
| --- | --- | --- |
| C1 | SRS v2 M1 is "Monorepo, React, Spring Boot, MySQL, Compose, Flyway". The repository has the backend, Compose and Flyway, but **no React app**. M1 is complete for the backend only | The brief calls M1 "backend and repository foundation", which matches. The React part of SRS M1 is not done and is not recorded anywhere as deferred *(Note, 15 December 2026: outdated. The React frontend now exists, with the search, topic and experience features of F3.4 to F3.6. C2 and C4 still hold. C3 has not been re-verified.)* |
| C2 | v0.3 states container images "exist from M2". The repository has **no Dockerfile**, and CI builds and tests only | Affects M8 planning. No container build is verified *(Note, 20 December 2026: outdated. `backend/Dockerfile` and `frontend/Dockerfile` (PRs #42, #43) and `frontend/Dockerfile.dev` (PR #46) exist. Backend CI and Frontend CI build all three images without pushing them. Publishing to GHCR remains M8 work.)* |
| C3 | v0.3 F3.1 acceptance: "200 with the documented JSON for trappist-1e". With no V2 seed, every `GET /api/v1/topics/{slug}` on a migrated database returns **404** | F3.1 is only partly complete (see table) |
| C4 | v0.3 M3 exit gate: "demoed end to end from a clean `docker compose up` with the network disconnected". Compose has no backend or frontend service | Gate cannot be met yet *(Note, 20 December 2026: the Compose part is outdated. Since PR #46, Compose runs the API and the frontend, and `infrastructure/docker/offline-demo.mjs` rehearses the disconnected demonstration. The gate still cannot be met: the approved TRAPPIST-1e seed bundle does not exist (see C3), and no demonstration has run on a disconnected machine. Which Compose configuration the gate refers to is an open owner decision. See `EXOVERSE_STATUS_AND_DECISIONS.md` §2 and §3.)* |
| C5 | `media_asset` allows `image_class` **only on IMAGE rows** (`ck_media_image_class`). A VIDEO row must have `image_class` NULL | Higgsfield video backgrounds could not carry the "artist's impression" class. See U10 |
| C6 | FR-03 requires "what is known" and "what remains unknown". `TopicDetailDto` has only `hook` and `overview` for these | See section 3 |

### 1.3 Milestone-based audit

Status values: **COMPLETE**, **PARTIALLY COMPLETE**, **NOT IMPLEMENTED**, **BLOCKED / NEEDS A DECISION**. Backend work only; frontend items are listed separately in 1.4.

| Item (source) | Status | Existing implementation | Missing | Dependencies | API / DB / test requirements | Recommended next milestone |
| --- | --- | --- | --- | --- | --- | --- |
| **M1** Backend and repository foundation (SRS 12) | **COMPLETE** (backend scope) | Maven wrapper, Spring Boot, Flyway, MySQL Compose, CORS, health endpoint, error handler | React app (C1; built since, see the C1 note); Dockerfile (C2) | none | n/a | Frontend scaffold belongs with F3.4 |
| **M2** CI (SRS 12) | **COMPLETE** for backend; **PARTIALLY COMPLETE** against the Blueprint | `mvn verify` on PRs to `develop`; branch policy | Frontend CI; dependency scan; container build; schema/Flyway check is covered by tests only | M1 | Add frontend job when `frontend/` exists | With F3.4 |
| **F3.0** API lab and fixture | **COMPLETE** | Committed five-row `ps` fixture with request URL, retrieval time (2026-11-27), SHA-256; validator and tests incl. empty, malformed, other-planet cases; no production network path | Seed values "checked against the cited reference by you" (acceptance) is **not done** | M1 | Fixture is read-only | Verification is part of U1 |
| **F3.1** Core schema and Topic Read API | **PARTIALLY COMPLETE** | V1 (15 tables, named CHECKs, generated `primary_guard`, nullable-ENUM guards); `GET /api/v1/topics/{slug}`; DTOs without entities; 404 and 400 mapping; N+1 proven by statistics tests; source-verification seed rules (`SeedInvariants`) | **V2 seed** (blocked, U1); curated facts (Q17); image class and media fields on `MediaDto`; "what we know/unknown" content; `agreement` is only `SINGLE` or null | F3.0 | V2 seed must satisfy `SeedInvariants`; add `SeedDataTest` | Finish F3.1 by V2 before F3.2 |
| **F3.2** Search API (`/topics/search`) | **NOT IMPLEMENTED** | `topic_alias` table exists; no FULLTEXT indexes (V1 header says they arrive with F3.2) | Endpoint, migration with FULLTEXT, validation (q too short = 400), paging, measured <200 ms | V2 (needs topics and aliases) | Alias, partial and empty hits; `EXPLAIN` evidence | M3, after V2 |
| **F3.3** Related topics API | **NOT IMPLEMENTED** | `relationship_type`, `topic_relationship` tables exist, no data | Seeds, endpoint (limit max 25, both directions, ordered) | V2 (needs at least the four seed topics) | Bound and order tests; composite index check | M3, after F3.2 |
| **F3.4 to F3.6** (search UI, topic page, 3D launch) | See 1.4 | `experience` tables exist | `GET /experiences/{slug}` (backend half of F3.6) is **NOT IMPLEMENTED** | V2, Q17 (for F3.5) | experience seed and `experience_type` vocabulary (V1 left it as free text until F3.6) | F3.6 |
| **M3 exit gate** | **NOT MET** | | F3.2 to F3.6, V2, e2e test, clean Compose demo | | | |
| **M4** Explore and graph | **NOT IMPLEMENTED** | `category` table exists | `GET /topics` (paged), `GET /categories`, `GET /graph/{slug}?depth&limit`, ten curated topics | M3 | Pagination, max page size, depth and node caps, no DRAFT reachable | M4 |
| **M5** NASA data integration (F5.0 to F5.8) | **NOT IMPLEMENTED** | Reusable assets only: fixture, `NasaTapResponseValidator`, `MeasurementHash`, `SourceIdentity`, `SeedInvariants` | The six M5 tables (runs, staged records and measurements, review decisions, provider), all adapters, review and publish transaction, scheduling, `GET /topics/{slug}/measurements`, NASA Images adapter | M3, M4; terms-and-limits ADRs (F5.0) | Idempotent re-run, rollback on failure, admin endpoints absent in prod profile | M5 |
| **Content track** (30 topics) | **NOT IMPLEMENTED** | none | Topics, sources, alt text, visual class | M3, M5 | Every published number sourced | Before M7 closes |
| **Media support** (SRS FR-08, Perf 7) | **PARTIALLY COMPLETE** (schema only) | `media_asset`, `topic_media`, `experience_media`; `image_class` rule; unique `storage_key` | `MediaDto` fields; variants/thumbnails; delivery location before M8 (U9); video visual class (C5); credit/attribution field (only `creator` and `license` exist) | M3, M5 (F5.6) | Alt text, licence, credit required before publish | M5 (F5.6), media seeds earlier by hand |
| **M6** 3D experience (backend half) | **NOT IMPLEMENTED** | none | `GET /experiences`, `GET /experiences/{slug}` | F3.6 | Lazy asset URLs only | M6 |
| **M7** Polish (backend half) | **NOT IMPLEMENTED** | Health endpoint; error handler | `GET /providers` for the Sources page; error polish | M5 | | M7 |
| **M8** AWS launch | **NOT IMPLEMENTED** | none | Dockerfile, deploy workflows, staging and production, HTTPS, RDS, S3/CDN, backups, monitoring, load tests, data migration export | M5, M7 | Perf doc section 11 stages | M8 |
| **Release 2** (M9 to M18) | **NOT IMPLEMENTED** | none (by design) | All | M8 | Out of scope here | Later |
| **Q17** Curated facts and API | **BLOCKED / NEEDS A DECISION** | Proposal in section 3 | Owner approval | | Blocks topic-page frontend | Before F3.5 |

### 1.4 Frontend work, kept separate

All **NOT IMPLEMENTED**: React/Vite scaffold, F3.4 search UI, F3.5 topic page, F3.6 launch button and R3F scene, M6 viewer and comparisons, M7 polish. They are not backend work and are not audited further.

### 1.5 Test run

Command, run from the `backend/` directory: `./mvnw -B clean verify`. Result on 2026-12-01 (re-run to confirm, at commit `37d4731` plus the two untracked documents, with no source changes): Maven reported `Tests run: 249, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`, and the Surefire reports in `backend/target/surefire-reports` total the same 249 tests (0 errors, 0 skipped, 0 failures). The database tests used a MySQL 8.4 Testcontainer.

---

## 2. Visitor-friendly fact inventory

### 2.1 Rules applied

- Publish only what is backed by a published, reviewed measurement or a cited source. Missing in our database is not the same as unknown to science: a missing item is **omitted**; "not yet known" appears only when a source says so.
- Orbital period is not rotation period. Mass is not weight. An equilibrium temperature is not a measured surface temperature. No oceans, continents, weather, atmosphere or habitability are asserted.
- Derived facts are traceable to inputs, formula and assumptions, and carry the DERIVED value kind.
- Evidence label, research status, visual class and value kind stay separate. The "proposed" kind and label below are the reviewer's decisions to make, not mine.

### 2.2 Candidate values in the fixture (not approved)

`default_flag = 1` row is Agol et al. 2021. "—" means the cell is empty in that row. No value below has been compared with its paper.

| Property | Gillon 2017 | Grimm 2018 | Agol 2021 (default) | Ducrot 2020 | Hirano 2020 |
| --- | --- | --- | --- | --- | --- |
| Radius (R⊕) | 0.918 ± 0.039 | 0.910 +0.026/−0.027 | 0.920 +0.013/−0.012 | — | — |
| Mass (M⊕) | 0.62 ± 0.58 | 0.772 +0.079/−0.075 | 0.692 ± 0.022 | — | — |
| Orbital period (days) | 6.099615 ± 0.000011 | — | 6.101013 ± 0.000035 | 6.09956479 ± 0.00000178 | 6.09705 +0.00096/−0.00093 |
| Semi-major axis (au) | 0.02817 +0.00083/−0.00087 | 0.02928285 ± 0.00000034 | 0.02925 ± 0.0025 (**fixture value; the paper gives ± 0.00025**, see `TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md`) | 0.02924 +0.00025/−0.00023 | — |
| Eccentricity | 0.085 | 0.0051 ± 0.00058 | — | — | — |
| Inclination (°) | 89.86 +0.10/−0.12 | — | 89.793 ± 0.048 | 89.663 ± 0.092 | — |
| Equilibrium temp. (K) | 251.3 ± 4.9 | — | — | 249.7 ± 2.4 | — |
| Density (g/cm³) | 4.4 ± 4.2 | 5.646 +0.419/−0.386 | 4.901605 +0.165/−0.182 | — | — |
| Insolation (S⊕) | 0.662 ± 0.051 | — | 0.646 ± 0.025 | 0.645 ± 0.025 | — |
| Host star radius (R☉) | 0.117 | — | 0.1192 | 0.1234 | — |
| Host star Teff (K) | 2559 | — | 2566 | 2520 | — |
| Distance (`sy_dist`) | — | — | — | — | — |

Observations that matter for publication:

- **Distance is empty in all five rows.** Distance from Earth is not available from the fixture.
- Orbital period: the values are not all the same quantity. Agol's 6.101013 d is an osculating Jacobi period at the start of its N-body simulation (its Table 2 caption), not a mean transit period; that is the likely reason it is 0.0014 d (about 125 s) above Ducrot's, and it is a reading of the caption, not a statement by the authors. Gillon (6.099615) and Ducrot (6.09956479) are both mean-period fits and differ by 0.00005 d (4.5 σ), so "Studies differ" would apply if both were published. All four period rows round to 6.1 days, so a rounded visitor sentence is robust but the exact value depends on which paper and which kind of period (see `TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md`, section 3.3).
- Density: Agol (4.90 +0.17/−0.18) and Grimm (5.65 +0.42/−0.39) do not overlap at their stated bounds. "Studies differ" applies.
- Equilibrium temperature exists only in Gillon and Ducrot, **not** in the default Agol row. Choosing a primary is a reviewer decision, never a silent one.
- Eccentricity: the rows are different kinds of quantity, so they do not disagree in the sense of one value contradicting another. Gillon's 0.085 is a 2 σ **upper limit** (the archive stores it in the value column with its limit flag set); Grimm's 0.0051 ± 0.00058 is a fit under strong assumptions; Agol gives no single value. No eccentricity primary is proposed (section 3.5 of the verification document).

### 2.3 Facts

Recommended default set (3 to 6, "Imagine This World"): **F1, F2, F3, F5, F6** once their gates clear, plus **F4** only if its inputs are seeded. Gravity (F7) and temperature (F8) are comparison-level content, not default cards.

| ID | Visitor-friendly sentence (illustrative) | Measurement and source | Proposed value kind / evidence label | Calculation and assumptions | Verification and publication suitability |
| --- | --- | --- | --- | --- | --- |
| **F1** Year length | "A year here lasts about 6 Earth days." | `pl_orbper`. Approved candidate primary: Ducrot 2020, 6.09956479 ± 0.00000178 d (a mean transit period from a global fit). Agol's 6.101013 d is an **osculating** period at an epoch, a different quantity, and is not the primary | MEASURED / ESTABLISHED (reviewer to confirm; fitted from transit timing) | None. Say "orbit", never "day" | **Gate:** paper check, including confirming how Ducrot defines its period (verification document V2). The rounded "about 6 days" holds for every paper. Publishable after V2 verification |
| **F2** Size | "Slightly smaller than Earth: about 92% of Earth's radius." | `pl_rade`; Agol 0.92 +0.013/−0.012; others 0.910 to 0.918 | MEASURED / ESTABLISHED | Already a ratio to Earth radius; no constant needed | **Gate:** paper check. Robust: all rows are 0.91 to 0.92. Publishable after V2 |
| **F3** Mass | "About 70% of Earth's mass." (mass, not weight) | `pl_bmasse`; Agol 0.692 ± 0.022; Grimm 0.772; Gillon 0.62 ± 0.58 | MEASURED / ESTABLISHED | None | **Gate:** paper check. Studies overlap (Agol vs Grimm about 1 σ). Use "roughly". Publishable after V2 |
| **F4** Starlight received | "It receives about 65% of the starlight Earth gets from the Sun." | `pl_insol`; Agol 0.646 ± 0.025; Ducrot 0.645; Gillon 0.662 | DERIVED (computed by the authors from star and orbit) / ESTABLISHED | Source's own inputs and assumptions must be read from the paper, not assumed | **Gate:** paper check and the source's method. Must not imply temperature or habitability |
| **F5** Distance and light-travel time | "Its light takes about N years to reach us." | **Missing** (`sy_dist` empty). Needs a verified distance with source | Distance MEASURED (parallax); light time DERIVED | Light-years = parsecs × a defined constant. Light-travel time in years equals distance in light-years | **Blocked (U4).** Candidate only: Gaia DR3 (the same astrometry as EDR3) gives about 40.7 ly by inverse parallax, not yet VERIFIED or approved (see `TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md`, section 5). Use "about 40 light-years" until approved |
| **F6** Star in the sky | "From this world its star would look about four times wider than our Sun looks from Earth." | Star radius R★ = 0.1192 ± 0.0013 R☉ (Agol 2021 Table 7; fixture 0.1192) and semi-major axis a = 0.02925 ± 0.00025 au (Agol Table 6; the fixture's ±0.0025 is a 10× archive error, see `TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md`) | DERIVED / ESTABLISHED | Angular diameter = 2 × R★ ÷ a. R★ = 0.1192 × 0.0046505 au = 5.543×10⁻⁴ au (R☉ ÷ au = 695,700 km ÷ 149,597,870.7 km). Half-angle = 5.543×10⁻⁴ ÷ 0.02925 = 0.018952 rad; diameter = 0.037903 rad × (180/π) = **2.172°**. The Sun from Earth: 2 × 0.0046505 = 0.0093009 rad = 0.5329° (nominal R☉, 1 au). Ratio = 2.172 ÷ 0.5329 = **4.075**, which equals 0.1192 ÷ 0.02925 (the solar-radius constant cancels). Uncertainty from *a* alone: 0.00025 ÷ 0.02925 = **0.85%** (not 8.5%); from R★ alone: 0.0013 ÷ 0.1192 = 1.09%. Combined in quadrature, assuming they are independent: 1.39%, so **4.08 ± 0.06** (2.17° ± 0.03°). **This is a partial propagation only**: *a* and R★ may be correlated (both depend on the stellar mass; the correlation is not known), and it assumes a circular orbit at mean distance (eccentricity is not established; Agol's Section 8 is reported to say ≲ 0.01), which is not included. "About four times" is supported by the corrected inputs | **Gate:** stellar properties must be seeded and verified on the TRAPPIST-1 topic; needs the Sun's angular size and the solar radius as reviewed constants. Strong and defensible, but a candidate only |
| **F7** Gravity ratio | "At its measured radius, gravity would be about 82% of Earth's." | Agol mass and radius | DERIVED / ESTABLISHED | g/g⊕ = (M/M⊕) ÷ (R/R⊕)² = 0.692 ÷ 0.8464 = 0.818. Propagated uncertainty about ±0.034, assuming independent mass and radius errors (their correlation is not known). Reference level is the planet's transit radius, **not** a known solid surface | **Hold (U6).** Allowed by UX reference as a "gravity ratio" only with the reference level stated. Whether a solid surface exists is unknown, so no "surface weight" |
| **F8** Equilibrium temperature | "A calculated estimate: about 250 K, before any atmosphere is considered." | Gillon 251.3 ± 4.9; Ducrot 249.7 ± 2.4 | ESTIMATED or DERIVED / ESTABLISHED (reviewer) | Calculated from star and orbit with an assumed albedo and heat redistribution. The **source's** assumptions must be shown; if a paper does not state them, say so | **Gate:** paper check, assumptions, and a reviewer choice between two rows (default row has none). Not a surface temperature. No comparison with Earth's surface temperature |
| **F9** Planet type | "An Earth-sized world." | Radius ratio only | n/a | "Rocky" requires a cited statement, not a density guess. Density rows disagree (section 2.2) | **Hold:** "Earth-sized" is supported by F2. "Rocky" needs a source (U7) |
| **F10** Rotation, day and night | none | **No rotation data in the fixture.** Tidal locking is not established and must not be assumed | n/a | n/a | **Omit.** If a source states rotation is unconstrained, the "What remains unknown" section may say so, with that citation |
| **F11** Atmosphere | none | No atmosphere data in the fixture | n/a | n/a | **Omit** until a reviewed, cited source exists. "Under investigation" is a research status, set only by a reviewer (U8) |
| **F12** Surface and environment | none | No surface data | n/a | n/a | **Omit.** Any surface picture is a hypothetical artist's impression (section 5) |
| **F13** Discovery | "Found in 2017, as one of several planets orbiting the star TRAPPIST-1." | `disc_year` = 2017, facility "Multiple Observatories"; Gillon et al. 2017 (DOI verified in an earlier session) | Event, not a measurement / OBSERVED or ESTABLISHED (reviewer) | None | **Gate:** the number of planets and wording come from the paper, not the fixture. Check the paper's title and abstract. Publishable after verification |

### 2.4 Unknown versus missing

| Property | In our database? | Known to science? | Handling |
| --- | --- | --- | --- |
| Distance | No | Measured (to be sourced) | Missing: omit until sourced |
| Rotation period | No | Unestablished (needs citation) | Omit; unknown only with a source |
| Atmosphere | No | Under study (needs citation) | Omit; unknown only with a source |
| Solid surface, oceans, weather | No | Unknown | Never asserted. Unknown only with a source |
| Eccentricity | Rows disagree | Disputed in the fixture | Do not show a single value without a reviewer choice |

---

## 3. Q17: curated-fact content model and API (PROPOSED)

Blueprint Q17 asks for a content model and API. This section proposes; **nothing is approved and no schema, DTO or endpoint is changed.** It uses only existing concepts (`value_kind`, `evidence_label`, `measurement_hash`) and introduces no independent confidence field.

### 3.1 Fact types

`DISTANCE`, `SIZE`, `MASS`, `PLANET_TYPE`, `YEAR_LENGTH`, `ROTATION`, `TEMPERATURE`, `GRAVITY`, `STARLIGHT`, `ATMOSPHERE`, `SURFACE`, `DISCOVERY`, `UNUSUAL`, plus `KNOWN` and `UNKNOWN` statements for the "What we know / What remains unknown" sections (closing C6). An `UNKNOWN` fact **must** cite a source that states the property is unconstrained. This implements the UX rule mechanically.

### 3.2 Data model (PROPOSED, smallest viable)

| Table | Purpose | Key columns |
| --- | --- | --- |
| `topic_fact` | One reviewed card or statement | `topic_id`, `fact_type`, `display_order`, `sentence` (the reviewed text exactly as shown), `comparison_ref_key` (nullable), `template_key` and `template_version` (nullable for hand-written), `input_hash`, `publication_status`, `reviewed_at`, `reviewed_by` |
| `topic_fact_basis` | What the fact depends on | `fact_id`, `role` (for example `MASS`, `RADIUS`), exactly one of `measurement_id` or `source_id` or `reference_constant_id` |
| `reference_constant` | Reviewed Earth, Neptune, Jupiter, Sun values | `key`, `value`, `unit`, `uncertainty`, `source_id`, `verification_status` |

Derivation rules (for example "gravity ratio") stay **in code, versioned by `rule_key` and version string**, not in the database. They are pure functions with unit tests; storing formulas as data would be over-engineering.

### 3.3 Staying in sync with the science

1. `input_hash` = SHA-256 over the sorted `measurement_hash` values of the measurements the fact uses (EXISTING column and `MeasurementHash` class), the constants' versions, and the template/rule versions.
2. At read time the service compares `input_hash` with the hash of the **current** primary measurements of the topic. A mismatch means the data changed after review: the fact is **not served** and is flagged `NEEDS_REVIEW`. It never serves a sentence that disagrees with its data.
3. A superseded or retired measurement therefore automatically withdraws any fact built on it until re-reviewed.

### 3.4 Authoring: templates with human review (recommended)

- **Quantitative facts** (size, mass, year, starlight, gravity, temperature, distance): generated from a **controlled template** by code, using the backing measurement's value, unit and a fixed rounding rule. A reviewer approves the generated sentence; the stored `sentence` is the reviewed text. No free typing of numbers.
- **Qualitative facts** (discovery, known, unknown, unusual): hand-written, reviewed, and tied by `topic_fact_basis` to a cited `source_id`.
- No AI-generated text. If ever proposed, it must be marked and reviewed first (SRS 6.1).
- Review and publication reuse the staging, review and publish path planned for M5 (v0.3 F5.5). Until M5 exists, facts for the first topic are seeded by a reviewed migration with the same validation as V2 (`SeedInvariants` extended to facts).

### 3.5 Certainty indicator (derived, never stored) (PROPOSED)

Computed by the service from the backing `value_kind` and `evidence_label`. The wording below is illustrative and needs approval (U3). "Calculated" is not in the UX reference's example list; it is proposed because a derived value is neither measured nor merely estimated.

| Backing value kind | Evidence label | Indicator |
| --- | --- | --- |
| MEASURED | OBSERVED or ESTABLISHED | Measured |
| DERIVED | OBSERVED or ESTABLISHED | Calculated |
| ESTIMATED | OBSERVED or ESTABLISHED | Estimated |
| THEORETICAL or MODEL_PREDICTED | any | Model-based |
| any | HYPOTHESIS or SPECULATIVE | Possible |
| any other combination | | no indicator, and the fact is held for review |

A derived fact takes the **weakest** indicator of its inputs, in the order Measured, Calculated, Estimated, Model-based, Possible. The indicator is never colour-only. The detailed evidence label, value kind and research status remain visible in Explore the Science.

### 3.6 API requirements (PROPOSED, extending `GET /api/v1/topics/{slug}`)

Gaps found in the current DTOs (VERIFIED):

| DTO | Today | Missing |
| --- | --- | --- |
| `TopicDetailDto` | slug, name, category, evidenceLabel, researchStatus, note, hook, overview, keyProperties, discoveryTimeline, sources, media | `facts[]`; known and unknown statements; reference constants used |
| `KeyPropertyDto` | value, valueText, unit, uncertainty, limit, valueKind, evidenceLabel, reference, measurementCount, agreement | Nothing blocking Explore the Science. `agreement` is only SINGLE or null until M5 |
| `MediaDto` | **empty record** | url and variants, mediaType, visualClass (the `visual_class` column from M6; amended 12 December 2026), caption, alt text, creator, licence, width, height, role (hero, gallery, background video) |

Proposed `FactDto` fields: `type`, `sentence`, `supportingValue` (value, unit, uncertainty), `comparison` (reference label, ratio, scale note), `certainty` (derived), `basis[]` (property keys and references), `derivation` (rule key and plain-language text), `assumptions[]`. No database ids, no provider data.

**Efficiency:** facts ride in the **same** response, bounded (at most 8), fetched with one extra join query (fact, basis, measurement). That is one additional statement on a read path that currently needs three plus lazy sources. The N+1 statistics tests must be extended; the actual count is to be measured, not assumed.

---

## 4. Scientific verification requirements

Before any fact is seeded or published:

1. **Paper check per value.** Every nine-property value (radius, mass, period, semi-major axis, eccentricity, inclination, equilibrium temperature, density, insolation) is compared with the cited paper's table, including unit, uncertainty sign and the paper's own assumptions. Until then every value is a candidate, and no row may be marked `VERIFIED`.
2. **Source identity.** Each source has a DOI, arXiv id or canonical URL (rule enforced by `SourceIdentity`). Citation verification confirms bibliographic identity only, not the numbers.
3. **Primary selection.** A reviewer chooses one primary per property. Code never picks, and nothing is averaged. Where uncertainties do not overlap, "Studies differ" is shown (period, density).
4. **Reference constants** (Earth, Neptune, Jupiter, Sun, au, parsec): each needs a source and unit before it is used (U5).
5. **Derived facts:** formula, inputs, assumptions, and propagated uncertainty are stored or reproducible by a unit-tested rule. Mass and radius error correlation is stated as unknown where it is.
6. **Distance** needs a measured value and source (U4).
7. **Claims about atmosphere, rotation, surface and planet type** need a citation that states them (U7, U8).
8. **TRAPPIST-1d and 1f:** the draft OBSERVED labels are **not approved**; supporting citations must be established first.
9. `SeedInvariants` (existing) runs on any seed: published rows and their sources must be VERIFIED. It is extended to facts when Q17 is approved.

---

## 5. Higgsfield storyboard and prompts

**Higgsfield is an external creative tool, not a runtime dependency of Exoverse.** Nothing here generates or buys an asset. Every Higgsfield output is an **artist's impression** (visual class `ARTIST_IMPRESSION`), because none is derived from data. The class **scientific visualization** is reserved for data-driven renders (section 6). Output must never be described as an observation, a photograph or confirmed conditions.

**Facts I may give the tool (all candidate, from the fixture):** a small, cool red host star (Teff about 2,560 K, radius about 0.12 R☉); a planet about 0.92 Earth radii; a close orbit (about 0.029 au); the star would appear roughly four times wider than the Sun does from Earth (F6, derived). **Facts I must not give it:** surface type, atmosphere, oceans, clouds, continents, weather, life, light sources on the night side, or a specific colour of the planet.

**Unverified Higgsfield terms:** maximum resolution and duration, commercial-use rights, attribution and AI-disclosure requirements, and data handling are **not verified**. They must be read from Higgsfield's current terms and recorded before any asset is generated (U9).

Common prompt rules: no text or logos; no astronaut, structure, city or vessel unless a separate asset is explicitly approved; generate several variants, keep the seed and the exact prompt in the asset's record.

| ID | Placement and purpose | Format / ratio / resolution | Higgsfield prompt (suggested) | Style and camera | Class and review |
| --- | --- | --- | --- | --- | --- |
| **H1** Hero artwork | Topic hero, first paint; sets mood | Still. Master 16:9 3840×2160, delivered AVIF with WebP fallback at 1280, 1920, 2560 px wide. Separate **4:5 1080×1350** composition for phones (not a crop). Reserve dimensions to prevent layout shift; blurred placeholder | "Artist's impression of a small planet slightly smaller than Earth, seen as a lit disc against black space, close to a small, dim, deep-red dwarf star that looks several times wider than our Sun. Surface details unresolved and featureless at this distance: no identifiable continents, oceans, clouds or city lights. Cinematic, restrained, scientific-documentary lighting, no text." | Static. Slow parallax only if reduced motion is off | ARTIST_IMPRESSION. Caption "Artist's impression". Review: no invented surface; star size consistent with F6 |
| **H2** Cinematic approach | Optional short background in "Imagine This World" (not hero) | Video, 16:9 1920×1080, 6 to 10 s seamless loop, MP4 (H.264) plus WebM, **muted**, target well under about 3 MB (to be set by the media budget), plus a poster still | "Slow cinematic approach toward a small distant planet and a dim red star, deep space, no text. The planet is a lit disc whose surface cannot be seen." | Slow push-in, no cuts. Stops on a still frame when reduced motion is on | Image class for video is **not storable today (C5, U10).** Poster is an image with the class. Review as H1 |
| **H3** Host-star interaction | Supports F6 and the orbit comparison | Still 16:9 3840×2160, same delivery as H1 | "Artist's impression looking from near a small planet toward its dim red dwarf star, which fills a wide patch of sky about four times the Sun's apparent width. No surface in view, only a dark limb and the star's glow. No flares unless sourced." | Static | ARTIST_IMPRESSION. Star width must match F6 within its uncertainty |
| **H4** Possible environment | "Imagine" section, labelled hypothetical | Still 16:9 | "A speculative view of a barren rocky horizon under a large, dim red sun, in a clearly hypothetical illustration style. No water, plants, clouds, ice caps or structures." | Static | **Recommend deferring** (U7): a rocky surface is not established. If made, use the visualization mark with the word "Hypothetical" (Visual Guide 14.3), caption "Hypothetical, surface unknown", and never place it in the facts grid |
| **H5** Atmospheric lighting | Not recommended | n/a | none | n/a | **Do not produce.** Atmosphere is unknown (F11); any glow, haze or sky colour would assert one |
| **H6** Space sequence / orbit background | Behind the orbital comparison | Video, 16:9 1920×1080 or still, 8 s loop | "Abstract starfield with a distant dim red star and slow drift, no planets, no text." | Very slow drift | Contains no claim about the planet, so it is decorative. Label as illustration where shown |

**Licensing and attribution (all assets):** record tool name, date, prompt, variant seed, creator (the owner), licence and any required disclosure in `media_asset` (`creator`, `license`, `caption`, `alt_text`) once approved. A written alt text is required for every asset. Review checklist: no unsourced surface or atmosphere, correct image class, caption states "Artist's impression", licence recorded, no logos or text, file size within budget.

**Where assets are served before M8** is undecided (U9): the Performance document puts S3 and CDN at M8 and forbids pulling them earlier without measured justification.

---

## 6. Three.js / React Three Fiber interaction plan

Higgsfield supplies the cinematic stills. Interactive, **data-driven** visuals come from the API and are expected to be classed **scientific visualizations** (`SCIENTIFIC_VISUALIZATION`), each naming its inputs. The class is set by reviewed classification (specification §11), not assumed here. 3D assets (models, textures and other scene assets) load only after the visitor explicitly enters the experience. Only the viewer code may be prefetched as the section nears the viewport, where measurement shows a clear benefit and never under Save-Data (Perf 4.2; amended 14 December 2026, VIS-C2). Three.js is never in the initial bundle. R3F is introduced only at M6 per CLAUDE.md.

| ID | Interaction | Required data | Assumptions and accuracy | Accessibility | Static fallback |
| --- | --- | --- | --- | --- | --- |
| **T1** Size comparison | Planet beside Earth (then Neptune, Jupiter) | `radius` (value and uncertainty); reviewed constants for Earth, Neptune, Jupiter | To scale by radius only; surface appearance is **not** shown and any planet picture is an artist's impression. **Does not need Three.js:** to-scale SVG circles driven by the DTO are enough and cheaper | Text equivalent ("about 92% of Earth's radius"), keyboard focusable, no hover-only labels | The SVG itself |
| **T2** Orbit | The orbit around the star, with a "1 year = N seconds" label | Period, semi-major axis, star radius, orbit inclination optional | **Circular, simplified** (no eccentricity primary is established). The planet is far too small to see at orbit scale, so its dot is **exaggerated and labelled**. Time is scaled and stated | Play/pause, reduced motion starts paused, a table of period and distance, respects `prefers-reduced-motion` | 2D diagram with the same labels |
| **T3** Star in the sky (F6) | Slider comparing the star's apparent width with the Sun's | Derived angular size, with uncertainty | Mean distance, circular orbit; "about four times" (4.08 ± 0.06, partial propagation, see F6) with the uncertainty shown | Numeric readout; no hover-only | Two to-scale discs |
| **T4** Starlight received (F4) | Bar: Earth = 100%, this planet about 65% | `insolation` and its source | Uses the source's value only; no habitability wording | Text value and bar semantics | Static bar |
| **T5** Rotation and day/night | **Not supported.** No rotation data, and tidal locking is not established | none | Must not be built unless a reviewed source supports a specific claim | n/a | Omit |
| **T6** Weight comparison | Enter an Earth weight, see the equivalent | Gravity ratio (F7), Earth g constant | Needs a documented reference level. The transit radius is **not** a known solid surface, so this is **blocked (U6)**. If later allowed: show the reference level, the assumptions and the mass-versus-weight explanation, and never call it "surface weight" | Form labels, live-region result | Hidden, not an empty box |
| **T7** Light-travel (F5) | "Light left N years ago" | Verified distance | Needs U4 | Text | Text |

Visual accuracy rules: label to-scale versus not-to-scale on every scene, show units, never hide uncertainty, and give every scene the references of its values (v0.3 M6 acceptance). Performance rules: lazy loading, poster before load, pause when hidden, tiered quality, no promised frame rate before device testing (Perf 4.2).

---

## 7. Visitor journey and page hierarchy

Follows the approved order. Sections appear only when the topic has content for them.

| # | Section | Content source | Needs | Default state |
| --- | --- | --- | --- | --- |
| 1 | **Hero** | name, category, evidence label, research status chip, `hook`, H1 | `MediaDto` with visual class | Visible |
| 2 | **Imagine This World** | `facts[]` (3 to 6 cards: sentence, familiar comparison, small exact value with unit and uncertainty, certainty indicator) | Q17 | Visible |
| 3 | **Interactive Comparisons** | T1, T3, T4 (T2 with the orbit); T6 only if allowed | reviewed constants | Visible, only supported comparisons |
| 4 | **Primary visual / 3D** | R3F scene or video with static fallback, labelled | F3.6 and M6 | Lazy |
| 5 | **What we know** / **What remains unknown** | `KNOWN` and `UNKNOWN` facts, each with a source | Q17 | Visible |
| 6 | **Explore the Science** | `keyProperties` with exact value, unit, uncertainty, value kind and evidence label shown separately, references, measurement count, agreement, "Studies differ", "Updated", limitations | EXISTING DTO; multi-source panel waits for M5 | **Collapsed** (button with `aria-expanded`) |
| 7 | **Discovery and history** | `discoveryTimeline` | EXISTING | Visible |
| 8 | **Related topics** | related-topics API | F3.3 | Visible if non-empty |
| 9 | **Sources** | `sources` | EXISTING | Visible |

Normal visitors never need Explore the Science to understand the planet. The existing measurement model (never average, never silently replace a study) is unchanged.

---

## 8. Performance, accessibility and media requirements

**Architecture (unchanged):** React and TypeScript frontend, Spring Boot as the only public backend, MySQL and Flyway, modular monolith. No microservices, Kubernetes, Kafka, Redis, S3 or CDN is introduced. Higgsfield is never called at runtime.

| Area | Requirement | Source |
| --- | --- | --- |
| API | One topic response; facts bounded to at most 8; no entities in responses; no N+1; measure query count and add `EXPLAIN` evidence | Perf 5, 6; CLAUDE.md |
| Caching | None until measured and with invalidation rules. Never cache DRAFT or RETIRED | Perf 8 |
| Initial load | Shell, name and essential facts first. 3D, charts and video are lazy | Perf 4.1 |
| Targets (proposed, to validate) | LCP ≤ 2.5 s, INP ≤ 200 ms, CLS ≤ 0.1 | Perf 4.3 |
| Hero image | The only above-the-fold media; AVIF with WebP fallback at about 640, 1280, 1920, 2560 px; dimensions reserved; blurred placeholder | Perf 4.1; Homepage Breakdown |
| Video | Below the fold, muted, no autoplay on data-saver or reduced motion, poster always present, size budget set in M6 | Perf 4.2; UX reference |
| Accessibility | Alt text on every asset; certainty never colour-only; no hover-only essentials; disclosure keyboard and screen-reader operable; `prefers-reduced-motion` honoured; touch targets; text equivalents for every scene | UX reference; SRS definition of done |
| Honest labelling | Visual class mark and "Artist's impression" caption on every Higgsfield asset; "to scale" statements on comparisons | Visual Guide 14.3 |
| Media metadata | storage key, type, visual class, caption, alt text, creator, licence, width, height stored in MySQL; binaries outside topic JSON | Perf 7 |

---

## 9. Dependencies, decisions and roadmap

### 9.1 Dependency chain

V2 seed prerequisites (U1, U4, U5) → V2 and `SeedDataTest` → F3.2 → F3.3 → Q17 approval (U2, U3) → facts schema, API and seed → F3.4 and F3.5 (frontend) → media seeds and F3.6 → M5 → M6 comparisons → M7 → M8.

### 9.2 Proposed roadmap (no milestone is redefined)

| Step | Work | Reason it is placed here |
| --- | --- | --- |
| 1 | Owner decisions U1 to U6 | Unblock V2 and Q17 |
| 2 | Paper-level verification of the nine properties; primary selection document; topic metadata approval | CLAUDE.md "never trust automatically" |
| 3 | V2 seed with `SeedDataTest` (finish F3.1) | F3.1 acceptance is unmet without it |
| 4 | F3.2 search, F3.3 related topics | Existing v0.3 order |
| 5 | **Facts schema and API (Q17)** as a backend prerequisite of F3.5, new migration V3 or later | UX reference says the topic page is blocked only by Q17 and is not deferred to M6 or M7. **This placement is a proposal and needs approval** because v0.3 does not list it |
| 6 | Frontend scaffold, F3.4, F3.5 | C1 |
| 7 | Media seeds, F3.6, then M5 to M8 as planned | Unchanged |

### 9.3 Unresolved decisions

| ID | Decision or missing information | Blocks |
| --- | --- | --- |
| **U1** | Approve paper verification and per-property primary selection. The selection document named in the brief does not exist | V2, all facts |
| **U2** | Approve the Q17 content model, template authoring and the `input_hash` rule | Facts API |
| **U3** | Approve the certainty-indicator mapping and the word "Calculated" | Facts UI |
| **U4** | Final distance value and wording. A Gaia DR3 (= EDR3) record was retrieved from mirrors and gives a **candidate** of 12.4669 ± 0.0111 pc (statistical only); the source review is incomplete (`TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md`, section 5.6). `sy_dist` is still empty in the fixture | F5, T7 |
| **U5** | Reviewed reference constants (Earth, Neptune, Jupiter, Sun, au, parsec) and their sources | F6, F7, T1, T3 |
| **U6** | Whether a gravity or weight feature is allowed, and the reference-level wording. Recommendation: defer | F7, T6 |
| **U7** | Whether "rocky" and any surface statement may appear, and whether H4 is made. Recommendation: defer | F9, F12, H4 |
| **U8** | Atmosphere and rotation statements need cited sources. None are in the repository | F10, F11 |
| **U9** | Higgsfield terms (commercial rights, disclosure, limits) and where media is served before M8 | All assets |
| **U10** | Schema change so a video can carry an image class (a forward migration relaxing `ck_media_image_class`), or poster-only classing. *Decided 12 December 2026 (O5):* video and 3D model files carry a visual class (now four classes, including illustrative visualization), and audio uses its own audio kind. The M6 migration renames the column `image_class` to `visual_class` (O7). The class of each video (for example H6) is decided per asset at review. A video created before that migration is classified through the reviewed process for existing records (specification §11.5). The schema change waits for the reviewed migration plan (Blueprint v0.4 section 9.3; `Exoverse — Visual and Interaction Specification.md`, section 11.3) | H2, H6 |
| **U11** | Record that React scaffold and Dockerfile are not done (C1, C2) and decide where they go | F3.4, M8 |
| **U12** | Where the facts feature sits in the milestone plan (step 5) | Scheduling |
| **U13** | TRAPPIST-1d and 1f labels remain unapproved and need citations | Seed of those topics |
| **U14** | Decided provisionally by the owner: period primary is Ducrot 2020, and no eccentricity primary. Still subject to the outstanding paper checks (verification document V1 to V5) | V2 |

### 9.4 What this document does not do

It does not write V2, change any milestone, mark any measurement verified, generate media, add a dependency, or commit anything.
