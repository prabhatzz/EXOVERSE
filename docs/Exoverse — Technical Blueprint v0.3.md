# Exoverse — Technical Blueprint v0.3

Nov 23, 2026 · @ramesh

Exoverse (formerly RabbitHole) is a modular-monolith full-stack app: React/TypeScript + Spring Boot + MySQL, fed by scientific data providers through one backend integration layer, and built in small vertical slices. v0.3 reconciles the roadmap into one set of milestones (M0 to M11), adds a measurement model that keeps every published value from every reference, re-verifies each provider against its official documentation, and reviews the whole design for consistency. No application code has been written.

## Change log: v0.2 to v0.3

v0.3 changes structure in three places (the roadmap, the measurement tables, the provider matrix) and corrects 18 inconsistencies; the product vision, visual direction, stack and modular monolith are unchanged.

| Area                | In v0.2                                                                       | In v0.3                                                                                                                                            | Section        |
|---------------------|-------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|----------------|
| Milestone numbering | Sections 11 to 14 still on v0.1 numbers; ingestion appeared as both M5 and M9 | One roadmap, M0 to M11 plus a content track; ingestion is M5 only                                                                                  | 11, 12, 13, 14 |
| Release labels      | "MVP" used for both releases in one section                                   | MVP = Release 1 = M0 to M8; Release 2 = M9 to M11; future enhancements unnumbered                                                                  | 3, 11          |
| Dependencies        | M0 before M1; M5 after M4; diagram in section 20                              | Traced from tasks: M0 blocks only M3's frontend; M5 needs M3, not M4; M7 needs M5; one diagram, in section 11                                      | 11, 20         |
| M3 vertical slice   | Six cards; hand-written seed                                                  | Seven cards with F3.0 API lab; final measurement schema in the first migration; gate runs with the network off                                     | 11             |
| M4                  | Gate: 30 topics                                                               | Gate: 10 topics; 30 is the content track's gate at M7                                                                                              | 11             |
| M5 data integration | Seven cards; composite table; 10 exoplanets; 3 to 4 weeks                     | Nine cards (F5.0 terms check, F5.8 measurements panel added); ps table; six exoplanets with every reference; 4 to 5 weeks                          | 20             |
| Measurement data    | topic_property: one value per property, overwritten, linked to a staging row  | property_definition + topic_measurement: many values per property, append-only, primary flag, superseded and retired states, provenance on the row | 6, 18, 23      |
| Status fields       | One mixed list (DRAFT, SOURCED, REVIEWED, PUBLISHED, DISPUTED)                | verification_status and publication_status                                                                                                         | 2, 6, 23       |
| ER diagram          | topic_property; staging link to published values                              | 24 tables; two measurement tables; limit_flag and review_decision on staged_measurement                                                            | 6              |
| REST API            | No way to read alternate values; /health                                      | GET /topics/{slug}/measurements, GET /providers, admin endpoints listed, /actuator/health, milestone per endpoint, new response fields             | 7              |
| Frontend            | Key facts only                                                                | MeasurementsPanel, display rules for differing and updated values                                                                                  | 8, 23          |
| Provider matrix     | Official and third-party facts mixed; many "not verified"                     | Rebuilt from official pages read on 23 Nov 2026; verified, not stated, to test; four v0.2 claims corrected or removed                              | 16             |
| Aliases             | From an assumed archive alias table                                           | Hand-entered; archive lookup is a separate optional service                                                                                        | 2, 16          |
| System diagram      | Production API calls providers                                                | Import workbench (local and staging in Release 1), reviewed-data migration to production                                                           | 4              |
| CI/CD and Docker    | Workflows listed without timing                                               | Workflow per milestone; imports and media per environment; pipeline monitoring                                                                     | 9, 10          |
| Learning roadmap    | Three columns, v0.1 numbers                                                   | Per milestone: what to understand, why, where applied; map of your 11 areas; Kafka concept lesson placed at M5                                     | 12             |
| Decisions           | D1 to D9 with stale milestones; D10 to D14 announced but missing              | Confirmed C1 to C7; recommendations D1 to D16 (D10 became C4); open questions Q1 to Q6                                                             | 14             |
| Risks               | R1 to R11                                                                     | Evidence corrected; R12 to R15 added                                                                                                               | 22             |
| New sections        | None                                                                          | 23 (versioning and provenance), 24 (consistency review)                                                                                            | 23, 24         |
| Removed             | n/a                                                                           | Nothing; moved items are listed in section 24                                                                                                      | 24             |

**Where each requested deliverable is**

| \#  | Deliverable                                      | Section                           |
|-----|--------------------------------------------------|-----------------------------------|
| 1   | Technical Blueprint v0.3                         | This document                     |
| 2   | Updated system architecture diagram              | 4; data flow in 15                |
| 3   | Final backend module architecture                | 5; adapter internals in 17        |
| 4   | Updated MySQL ER diagram                         | 6; staging tables explained in 18 |
| 5   | Final external API provider matrix               | 16                                |
| 6   | Scientific data versioning and provenance design | 23; workflow in 19                |
| 7   | Reconciled development roadmap                   | 11; phase view in 13              |
| 8   | UI/UX finalization plan                          | 13 (Phase 4 plan); frontend in 8  |
| 9   | GitHub repository and branching plan             | 9                                 |
| 10  | Docker and CI/CD architecture                    | 10                                |
| 11  | AWS staging and production deployment plan       | 10                                |
| 12  | Technology learning roadmap                      | 12; integration concepts in 21    |
| 13  | Risks, assumptions and unresolved decisions      | 14, 22, 24                        |

## 1. Review of the SRS and Visual Guide

Both documents are consistent and unusually well scoped for a solo project; I found no contradictions between them, only the gaps listed in section 2. The SRS already makes the key architecture calls (modular monolith, no Kafka/Redis/OpenSearch/Kubernetes in MVP), so this blueprint confirms them rather than changing them.

**Rename.** The product is now **Exoverse** (tagline "Worlds beyond our own"). Both uploaded documents still say RabbitHole; I have not edited them. Everywhere below, Exoverse replaces RabbitHole, and the names that derive from it are proposals: repo exoverse, Java base package com.exoverse, Docker images ghcr.io/\<you\>/exoverse-api and exoverse-web, database exoverse. I have not checked domain or trademark availability.

**Confirmed requirements (from the SRS, unchanged):**

- Cinematic, visual-first exploration of exoplanets, black holes, cosmic mysteries, theoretical physics and future spacecraft.

- React + TypeScript + Tailwind + React Three Fiber + GSAP; Spring Boot + JPA + Security + Flyway + Maven; MySQL; Docker, GitHub Actions, AWS.

- Guest browsing; accounts only for saved topics and history.

- Shared Topic model with properties, relationships, sources, media, discovery events and experiences.

- Every claim carries an evidence label (Observed, Established science, Under investigation, Theoretical, Speculative) and provenance.

- MVP: 30–50 curated topics, one planet viewer, one black-hole visualization, deployed with CI.

- Not blockers: Asterion simulator, operational wormhole, multiverse simulator, Kafka, Kubernetes.

**Confirmed design direction (from the Visual Guide):** lone-astronaut hero on near-black navy, cyan \#70D6E8 and violet \#9B8CFF accents, image-led translucent cards, 200–500 ms transitions, reduced-motion and non-WebGL fallbacks, no sidebar-dashboard look, image provenance labels on every visual.

**Recommendations (mine, not in your documents):** Java 21 LTS and Spring Boot 3.x; Vite for the React build; TanStack Query for server state; Zustand only if cross-page client state appears; Testcontainers for MySQL integration tests; JWT in an HttpOnly cookie (decision D5 in section 14).

## 2. Gaps, ambiguities and technical risks

The biggest risks are not technical: they are content (curating 30–50 sourced topics) and visuals (a credible astronaut hero and licensed imagery). Both can stall a solo developer longer than any code.

**Since v0.1:** multi-source data adds provider-specific risks (contract changes, rate limits, licensing, scientific misrepresentation), tracked as R1 to R15 in section 22. G2 and G11 are now resolved by the two status fields and the measurement model in section 23. G6 (aliases) is met by hand-entered rows in topic_alias; the Exoplanet Archive's alias lookup is not part of its TAP service, so it is not assumed.

| \#  | Gap or risk                                                                                                                                        | Why it matters                                                       | Proposed handling                                                                                                                                        |
|-----|----------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------|
| G1  | Evidence labels are defined for topics and claims, but the SRS does not say whether the label lives on the topic, the property, or both            | Wrong granularity either blocks nuance or creates inconsistent pages | Label on Topic (overall) and on each measurement (per value); topic label is the weakest-supported headline claim                                        |
| G2  | "Verification status" values are not defined                                                                                                       | Needed for the ingestion review workflow                             | Two separate fields from v0.3: verification_status (UNVERIFIED, VERIFIED, DISPUTED) and publication_status (DRAFT, PUBLISHED, RETIRED); see section 23   |
| G3  | Image types (observation, visualization, artist impression, simulation) are required in the Visual Guide but absent from the MediaAsset field list | Provenance label would have no column                                | Add image_kind enum to media_asset                                                                                                                       |
| G4  | Auth token strategy undecided                                                                                                                      | Affects CORS, CSRF and frontend code                                 | Recommend JWT in HttpOnly SameSite cookie with short expiry + refresh (D5)                                                                               |
| G5  | Search is "database-backed" with no spec                                                                                                           | Search is the first user action in the vertical slice                | MySQL FULLTEXT on name, aliases and short description, with LIKE fallback for short terms; revisit OpenSearch only if measured need                      |
| G6  | Aliases are missing (TRAPPIST-1e, TRAPPIST-1 e, TRAPPIST 1e)                                                                                       | A search for the headline example would miss                         | Add topic_alias table                                                                                                                                    |
| G7  | Licensing of NASA/ESA imagery varies by asset                                                                                                      | Legal and attribution risk                                           | Per-asset license field, store attribution text, start with NASA public-domain assets and your own renders                                               |
| G8  | Hero astronaut art source is undecided                                                                                                             | Visual signature of the whole product                                | Decision D7: commissioned, AI-generated and clearly labeled as illustration, or licensed                                                                 |
| G9  | AI guide cost, provider and abuse control undefined                                                                                                | Cost and key leakage                                                 | Deferred to M11 (Release 2); backend proxy, per-IP rate limit, daily budget cap                                                                          |
| G10 | No content-authoring workflow                                                                                                                      | 30–50 topics need a way in that is not hand-written SQL              | Flyway seed migrations for hand-written topics; reviewed imports for exoplanet values and NASA images from M5, carried to production as a data migration |
| G11 | Rating of exoplanet values mixes measured and model-derived numbers (e.g. equilibrium temperature)                                                 | Violates the scientific data policy if mixed                         | value_kind on properties: MEASURED, DERIVED, ESTIMATED, THEORETICAL                                                                                      |

**Technical risks**

- **3D performance on phones.** Mitigation: lazy-loaded chunk, low-detail model tier, frameloop="demand" where possible, static image fallback, pause when off-screen.

- **Black-hole visualization scope creep.** A physically accurate lensing shader is a research-grade task. Mitigation: MVP is a stylized, clearly labeled visualization (accretion disk plus a lensing approximation), not a simulation.

- **Knowledge graph overload.** Mitigation: server-enforced depth ≤ 2 and node cap (e.g. 25) per request.

- **Learning load.** Introducing Spring, JPA, Docker, AWS and Three.js at once would stall you. Mitigation: the learning roadmap in section 12 introduces one concept cluster per milestone.

- **Cost surprises on AWS.** Mitigation: a billing alarm before anything is deployed; cost table in section 10.

- **Single-developer bus factor.** Mitigation: ADRs (short decision records) in /docs/adr from day one.

## 3. Final MVP scope

**The MVP is Release 1: everything a guest needs, publicly deployed (milestones M0 to M8).** It includes a controlled NASA import (exoplanet measurements and images, reviewed before publication) as milestone M5. **Release 2** (M9 to M11) adds accounts, further data providers and the AI guide. **Future enhancements** are the expansion experiences. This is sequencing inside the SRS scope, not a scope change; earlier versions of this section called both releases together "the MVP", which v0.3 corrects.

**First vertical slice (the one you specified):** open Exoverse → search "TRAPPIST-1e" → React calls Spring Boot → MySQL returns verified data → topic page shows properties, evidence label and sources → related topics load → user launches the 3D planet viewer. It deliberately touches every layer so it sets the patterns for all later work.

| Area    | Release 1 (must)                                                                                                                                | Release 2 (should)                                                                                                         | Later                                                       |
|---------|-------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------|
| Pages   | Home, Explore, Topic detail, Experiences list, Experience viewer, About/Sources                                                                 | My Universe, login/register                                                                                                | Spacecraft Vault, What If                                   |
| Content | 30–50 curated topics across the 7 collections, each with sources and evidence label                                                             | Grow toward ~100 via ingestion                                                                                             | Thousands only if justified                                 |
| Graph   | Bounded related topics, expand one level                                                                                                        | Depth 2 expansion UI                                                                                                       | Visual graph canvas                                         |
| 3D      | Planet viewer, stylized black-hole visualization, static fallbacks                                                                              | Wormhole illustrative prototype                                                                                            | Asterion concept, multiverse                                |
| Backend | topics, sources, relationships, search, experiences, media, integration and ingestion (NASA Exoplanet Archive and NASA Images, reviewed import) | users (auth, saved topics, history), more providers in integration (JPL, MAST, Gaia, arXiv, Crossref), ai (grounded guide) | ESO and other ESA archives, only if a feature needs them    |
| Infra   | Docker Compose local, GitHub Actions CI, one AWS staging then production on EC2 + S3 + CloudFront                                               | Monitoring dashboards; RDS if not adopted earlier (decision D4)                                                            | Redis, OpenSearch, Kafka, Kubernetes, only if measured need |

**Explicitly out of scope for Release 1:** user-generated content, comments, payments, multilingual UI, native apps, real-time features, admin UI, full multiverse or Asterion simulations.

**Why accounts move to Release 2:** the public site is complete without them (guests can explore everything), and Spring Security + JWT is the largest single learning topic. Shipping a deployed public site first gives you a working portfolio piece earlier and de-risks the project.

**Content target for Release 1** (30 topics minimum): about 6 exoplanets (TRAPPIST-1e first, Proxima b, Kepler-452b, K2-18b, TOI-700 d, 55 Cancri e), 4 black-hole topics, 4 stars/galaxies, 5 cosmic mysteries (dark matter, dark energy, Fermi paradox, etc.), 4 theoretical-physics topics, 4 future-spacecraft topics, 3 universe/origins topics.

## 4. System architecture

One React single-page app, one Spring Boot deployable, one MySQL database, and S3 + CloudFront for heavy media. Everything else (AI, ingestion) hangs off the backend, never the browser. Diagrams are Mermaid source: paste into any Mermaid viewer or GitHub markdown to render.

flowchart LR  
U\[Browser: React + R3F\] --\>\|HTTPS static\| CF\[CloudFront\]  
CF --\> S3\[(S3: web build, 3D models, images)\]  
U --\>\|HTTPS /api/v1\| NG\[Nginx reverse proxy\]  
NG --\> API\[Spring Boot modular monolith\]  
API --\> DB\[(MySQL: published tables)\]  
subgraph IMP\[Import workbench: local and staging in Release 1, production from M9\]  
INT\[integration + ingestion modules\] --\> STG\[(Staging tables)\]  
INT --\> RAW\[(Raw responses + checksums)\]  
end  
PROV\[Providers: NASA Exoplanet Archive, NASA Images; later JPL, MAST, Gaia, arXiv, Crossref\] --\> INT  
STG --\>\|human review, then data migration + media sync\| DB  
API --\>\|M11\| LLM\[LLM provider API\]  
GH\[GitHub Actions\] --\>\|push image\| GHCR\[(GHCR)\]  
GH --\>\|deploy via OIDC + SSM\| EC2\[EC2 host: Docker Compose\]  
GHCR --\> EC2

**Frontend architecture.** Vite-built SPA served as static files from S3/CloudFront (production) or an Nginx container (local). Feature-folder structure, TanStack Query for server data, React Router for routes, Tailwind for styling, R3F code split so Three.js loads only when an experience opens. Detail in section 8.

**Backend architecture.** A single Spring Boot application with one top-level package per module and a rule that modules talk through public service interfaces, never each other's repositories. Detail in section 5.

**Database architecture.** One MySQL 8 schema, Flyway-managed migrations, normalized core tables, JSON columns only for experience configuration. Local: MySQL container. Production: RDS MySQL (timing per decision D4; an EC2-hosted MySQL container is acceptable for staging and a lean first launch). Detail in section 6.

**External API integrations.** Users never trigger a provider call. A backend integration module (provider adapters) fetches data in import jobs, and ingestion stages it for review and publishes it to MySQL (sections 15 to 19). M3 uses a saved response, M5 imports the NASA Exoplanet Archive and NASA Images, and later providers (JPL, MAST, Gaia, arXiv, Crossref) plug into the same layer. All calls pass through one resilient HTTP layer with timeouts, retry, rate limiting and a circuit breaker, so an upstream outage cannot take the site down.

**Where imports run.** The integration and ingestion modules are part of the one deployable, but in Release 1 their endpoints and scheduler are switched on only in the local and staging profiles. Reviewed results reach production as a versioned Flyway data migration plus a sync of approved image files, so the public site has no admin surface before accounts exist (decision D11). From M9 an ADMIN can run and review imports in production.

**AI integration architecture (Release 2).** Browser → POST /api/v1/ai/ask → ai module retrieves the current topic and its related topics, sources and evidence labels from MySQL → builds a prompt containing only that context → calls the LLM provider server-side → returns the answer plus the source IDs used. The prompt instructs the model to say "not in the curated sources" instead of guessing. Keys live in server env/Secrets Manager, never in the browser. Retrieval is plain SQL at first; embeddings only if needed.

sequenceDiagram  
participant B as Browser  
participant A as ai module  
participant T as topics module  
participant L as LLM API  
B-\>\>A: POST /ai/ask {topicSlug, question}  
A-\>\>T: getTopicWithSources(slug)  
T--\>\>A: facts, evidence labels, sources  
A-\>\>L: prompt = rules + context + question  
L--\>\>A: answer  
A--\>\>B: answer + sourceIds + disclaimer

**Media and 3D asset delivery.** Files never go in MySQL. The media_asset row stores the S3 key and metadata. Public images and .glb models sit in a private S3 bucket behind CloudFront (Origin Access Control), with long cache lifetimes and content-hashed filenames. The API returns the CloudFront URL plus size and a low/high quality variant so the client picks by device. Models are Draco/Meshopt-compressed GLB, target under 5 MB for mobile.

## 5. Backend module architecture

A modular monolith means one deployable with strict internal borders. The rule that makes it work: a module may call another module's public service, but never touch its entities or repositories. If you later split a module into a service, only that public interface changes.

| Module                    | Responsibility                                                                                                                               | Owns tables                                                                                     | Depends on                          |
|---------------------------|----------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------|-------------------------------------|
| topics                    | Topic read, property definitions, measurements and their primary selection, aliases, publication state, evidence label, external identifiers | topic, topic_alias, property_definition, topic_measurement, discovery_event, topic_external_ref | sources, media                      |
| sources                   | Scientific references (paper, dataset, image credit), provenance, verification status                                                        | source                                                                                          | none                                |
| relationships             | Related topics, bounded graph expansion                                                                                                      | topic_relationship, relationship_type                                                           | topics                              |
| search                    | Name and alias search                                                                                                                        | none (reads topic tables through topics)                                                        | topics                              |
| experiences               | Experience metadata, config, asset links                                                                                                     | experience, experience_topic, experience_media                                                  | media, topics                       |
| media                     | Asset metadata, attribution, provenance, CDN URL building                                                                                    | media_asset, topic_media                                                                        | none                                |
| users (M9)                | Register, login, saved topics, history                                                                                                       | app_user, saved_topic, exploration_history                                                      | topics                              |
| integration (new in v0.2) | Provider adapters and one resilient HTTP layer; no knowledge of Exoverse topics                                                              | external_provider, external_dataset                                                             | common                              |
| ingestion (revised)       | Run orchestration, staging, validation, duplicate detection, review, publishing                                                              | ingestion_run, staged_record, staged_measurement                                                | integration, topics, sources, media |
| ai (M11)                  | Grounded Q&A                                                                                                                                 | ai_request_log                                                                                  | topics, sources                     |
| common                    | Error format, pagination, config, security setup                                                                                             | none                                                                                            | none                                |

**Package layout** (feature-first, layers inside each module):

backend/src/main/java/com/exoverse/  
ExoverseApplication.java  
common/ config/ error/ pagination/ security/  
topics/  
api/ TopicController, dto/ (TopicSummaryDto, TopicDetailDto)  
service/ TopicService (public interface), TopicServiceImpl  
domain/ Topic, TopicMeasurement, PropertyDefinition, EvidenceStatus (entities, enums)  
repository/ TopicRepository  
mapper/ TopicMapper  
relationships/ ...same shape  
search/ experiences/ media/ sources/ users/ integration/ ingestion/ ai/  
backend/src/main/resources/db/migration/ V1\_\_core_schema.sql, V2\_\_seed_trappist_1e.sql ...  
backend/src/test/java/com/exoverse/... mirrors main

**Request flow** (the vertical slice):

sequenceDiagram  
participant R as React (TanStack Query)  
participant F as Security filter chain  
participant C as TopicController  
participant S as TopicService  
participant P as TopicRepository (JPA)  
participant D as MySQL  
R-\>\>F: GET /api/v1/topics/trappist-1e  
F-\>\>C: public route, no auth needed  
C-\>\>S: getBySlug(slug)  
S-\>\>P: findPublishedBySlug(slug)  
P-\>\>D: SELECT ... JOIN primary measurements, sources  
D--\>\>P: rows  
P--\>\>S: Topic entity  
S--\>\>C: TopicDetailDto (mapped, no entities leak)  
C--\>\>R: 200 JSON

**Layer responsibilities**

- **Controller:** HTTP only. Parse and validate input, call one service method, return a DTO and status code. No business logic, no repositories.

- **Service:** business rules and transactions (@Transactional(readOnly = true) for reads). Returns DTOs or domain objects, never HTTP types.

- **Repository:** Spring Data JPA interfaces; custom queries with @Query or EntityGraph to avoid N+1.

- **Entity:** maps to a table; never returned from the API.

- **DTO:** immutable Java record per use case; this is the API contract, so database changes do not leak out.

- **Validation:** Bean Validation annotations on request DTOs (@NotBlank, @Size, @Email), triggered by @Valid; business-rule checks in the service.

- **Exception handling:** one @RestControllerAdvice maps domain exceptions (TopicNotFoundException, ValidationException) to the error format in section 7.

**Authentication and authorization (Release 2).** Spring Security stateless filter chain. Public: all GET /topics, /graph, /experiences, /search. Authenticated: everything under /users/me. Passwords hashed with BCrypt (strength 12) or Argon2. Login issues a short-lived access JWT (15 min) plus a refresh token, both in HttpOnly, Secure, SameSite=Lax cookies. Roles: USER now, ADMIN from M9, when review moves into production. Rate limiting on /auth/\* and /ai/\*. CORS locked to the web origin.

## 6. MySQL database design

The schema is normalized (3NF) around one topic table. Category-specific facts are rows, not columns: property_definition names each kind of fact once, and topic_measurement holds every reported value of it, so a planet, a spacecraft and a theory share one page template and several papers can report the same property (section 23). Primary keys are BIGINT auto-increment, plus a unique slug for public URLs so internal IDs are never exposed. The diagram shows 24 tables: 15 arrive in M3, 6 in M5 and 3 in M9.

erDiagram  
CATEGORY \|\|--o{ TOPIC : classifies  
TOPIC \|\|--o{ TOPIC_ALIAS : has  
TOPIC \|\|--o{ TOPIC_MEASUREMENT : has  
PROPERTY_DEFINITION \|\|--o{ TOPIC_MEASUREMENT : defines  
SOURCE \|\|--o{ TOPIC_MEASUREMENT : reported_by  
EXTERNAL_DATASET \|o--o{ TOPIC_MEASUREMENT : delivered_by  
TOPIC_MEASUREMENT \|o--o{ TOPIC_MEASUREMENT : superseded_by  
TOPIC \|\|--o{ DISCOVERY_EVENT : has  
TOPIC \|\|--o{ TOPIC_RELATIONSHIP : source  
TOPIC \|\|--o{ TOPIC_RELATIONSHIP : target  
RELATIONSHIP_TYPE \|\|--o{ TOPIC_RELATIONSHIP : typed_by  
SOURCE \|\|--o{ TOPIC_RELATIONSHIP : cited_by  
SOURCE \|\|--o{ DISCOVERY_EVENT : cited_by  
SOURCE \|\|--o{ TOPIC_SOURCE : links  
TOPIC \|\|--o{ TOPIC_SOURCE : links  
MEDIA_ASSET \|\|--o{ TOPIC_MEDIA : used_in  
TOPIC \|\|--o{ TOPIC_MEDIA : shows  
TOPIC \|\|--o{ EXPERIENCE_TOPIC : featured_in  
EXPERIENCE \|\|--o{ EXPERIENCE_TOPIC : about  
EXPERIENCE \|\|--o{ EXPERIENCE_MEDIA : uses  
MEDIA_ASSET \|\|--o{ EXPERIENCE_MEDIA : used_in  
APP_USER \|\|--o{ SAVED_TOPIC : saves  
TOPIC \|\|--o{ SAVED_TOPIC : saved_as  
APP_USER \|\|--o{ EXPLORATION_HISTORY : visits  
TOPIC \|\|--o{ EXPLORATION_HISTORY : visited_as  
EXTERNAL_PROVIDER \|\|--o{ EXTERNAL_DATASET : offers  
EXTERNAL_PROVIDER \|\|--o{ INGESTION_RUN : runs_for  
EXTERNAL_DATASET \|\|--o{ INGESTION_RUN : fetched_in  
INGESTION_RUN \|\|--o{ STAGED_RECORD : produces  
EXTERNAL_DATASET \|\|--o{ STAGED_RECORD : comes_from  
STAGED_RECORD \|\|--o{ STAGED_MEASUREMENT : contains  
TOPIC \|o--o{ STAGED_RECORD : targets  
TOPIC \|\|--o{ TOPIC_EXTERNAL_REF : known_as  
EXTERNAL_PROVIDER \|\|--o{ TOPIC_EXTERNAL_REF : identifies  
EXTERNAL_PROVIDER \|o--o{ MEDIA_ASSET : delivered  
TOPIC {  
bigint id PK  
varchar slug UK  
varchar name  
bigint category_id FK  
varchar short_description  
text long_description  
enum evidence_status  
enum publication_status  
bigint hero_media_id FK  
datetime created_at  
datetime updated_at  
}  
CATEGORY {  
bigint id PK  
varchar slug UK  
varchar name  
int display_order  
}  
TOPIC_ALIAS {  
bigint id PK  
bigint topic_id FK  
varchar alias  
}  
PROPERTY_DEFINITION {  
bigint id PK  
varchar property_key UK  
varchar label  
varchar canonical_unit  
enum value_type  
int display_order  
varchar description  
}  
TOPIC_MEASUREMENT {  
bigint id PK  
bigint topic_id FK  
bigint property_id FK  
decimal value_number  
varchar value_text  
varchar unit  
decimal uncertainty_plus  
decimal uncertainty_minus  
enum limit_flag  
varchar original_value  
varchar original_unit  
enum value_kind  
enum evidence_status  
bigint source_id FK  
bigint dataset_id FK  
varchar dataset_version  
varchar external_record_id  
date provider_row_date  
datetime retrieved_at  
char raw_sha256  
enum verification_status  
enum publication_status  
boolean is_primary  
bigint superseded_by_id FK  
varchar selection_note  
char measurement_hash UK  
datetime published_at  
}  
TOPIC_RELATIONSHIP {  
bigint id PK  
bigint source_topic_id FK  
bigint target_topic_id FK  
bigint relationship_type_id FK  
varchar explanation  
bigint source_id FK  
int display_priority  
}  
RELATIONSHIP_TYPE {  
bigint id PK  
varchar code UK  
varchar label  
varchar inverse_label  
}  
SOURCE {  
bigint id PK  
varchar title  
varchar publisher  
enum source_type  
varchar doi UK  
varchar arxiv_id UK  
varchar url  
date retrieved_on  
date published_on  
varchar license_note  
enum verification_status  
}  
TOPIC_SOURCE {  
bigint topic_id PK  
bigint source_id PK  
}  
MEDIA_ASSET {  
bigint id PK  
varchar storage_key UK  
enum media_type  
enum image_kind  
varchar caption  
varchar alt_text  
varchar creator  
varchar license  
int width  
int height  
bigint file_size_bytes  
varchar model_format  
bigint provider_id FK  
varchar external_id  
varchar source_url  
datetime retrieved_at  
}  
TOPIC_MEDIA {  
bigint topic_id PK  
bigint media_id PK  
int display_order  
}  
DISCOVERY_EVENT {  
bigint id PK  
bigint topic_id FK  
int event_year  
date event_date  
enum event_type  
varchar description  
bigint source_id FK  
}  
EXPERIENCE {  
bigint id PK  
varchar slug UK  
varchar title  
enum experience_type  
enum evidence_status  
text description  
json config  
enum publication_status  
}  
EXPERIENCE_TOPIC {  
bigint experience_id PK  
bigint topic_id PK  
}  
EXPERIENCE_MEDIA {  
bigint experience_id PK  
bigint media_id PK  
varchar role  
}  
APP_USER {  
bigint id PK  
varchar email UK  
varchar password_hash  
varchar display_name  
enum role  
datetime created_at  
}  
SAVED_TOPIC {  
bigint user_id PK  
bigint topic_id PK  
datetime saved_at  
}  
EXPLORATION_HISTORY {  
bigint id PK  
bigint user_id FK  
bigint topic_id FK  
datetime visited_at  
}  
EXTERNAL_PROVIDER {  
bigint id PK  
varchar code UK  
varchar name  
varchar base_url  
enum protocol  
enum auth_type  
varchar terms_url  
varchar attribution_text  
varchar license_note  
}  
EXTERNAL_DATASET {  
bigint id PK  
bigint provider_id FK  
varchar code  
varchar name  
varchar version_label  
varchar docs_url  
varchar update_cadence  
}  
INGESTION_RUN {  
bigint id PK  
bigint provider_id FK  
bigint dataset_id FK  
enum trigger_type  
enum status  
varchar request_url  
json request_params  
datetime retrieved_at  
varchar raw_response_key  
char raw_response_sha256  
int fetched_count  
int staged_count  
int duplicate_count  
int rejected_count  
enum error_category  
text error_message  
datetime started_at  
datetime finished_at  
}  
STAGED_RECORD {  
bigint id PK  
bigint run_id FK  
bigint dataset_id FK  
enum record_type  
varchar external_record_id  
bigint target_topic_id FK  
char content_hash  
json payload  
enum validation_status  
json validation_messages  
enum review_status  
varchar reviewed_by  
datetime reviewed_at  
text review_note  
datetime published_at  
}  
STAGED_MEASUREMENT {  
bigint id PK  
bigint staged_record_id FK  
varchar property_key  
varchar original_value  
varchar original_unit  
decimal normalized_value  
varchar normalized_unit  
decimal uncertainty_plus  
decimal uncertainty_minus  
enum limit_flag  
enum value_kind  
varchar reference_label  
date reference_pub_date  
varchar reference_doi  
enum review_decision  
}  
TOPIC_EXTERNAL_REF {  
bigint id PK  
bigint topic_id FK  
bigint provider_id FK  
varchar id_type  
varchar external_id  
}

**When each table arrives.** M3: the 15 core tables, including property_definition and topic_measurement. M5: external_provider, external_dataset, ingestion_run, staged_record, staged_measurement, topic_external_ref, plus the provider columns on media_asset; the nullable dataset_id on topic_measurement gets its foreign key in the same migration. M9: app_user, saved_topic, exploration_history. M11: ai_request_log, omitted from the diagram. external_provider and external_dataset are seeded in every environment; the three staging tables hold rows only where imports run.

**Cardinalities.** Category 1→N Topic. Topic 1→N Alias, DiscoveryEvent and Measurement. PropertyDefinition 1→N Measurement, and Source 1→N Measurement, so one topic and property can have N measurements, each from its own source. Measurement 0..1→N Measurement through superseded_by_id. Topic N↔N Source and N↔N Media through join tables. Topic N↔N Topic through topic_relationship (directed, typed). User N↔N Topic through saved_topic; User 1→N history rows.

**Indexing recommendations**

| Table               | Index                                                                                                                                          | Reason                                                               |
|---------------------|------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------|
| topic               | UNIQUE(slug)                                                                                                                                   | Every topic page load                                                |
| topic               | (category_id, publication_status, name)                                                                                                        | Explore page filtered by collection, ordered by name                 |
| topic               | FULLTEXT(name, short_description)                                                                                                              | Search                                                               |
| topic_alias         | FULLTEXT(alias), INDEX(topic_id)                                                                                                               | Alias search, FK joins                                               |
| property_definition | UNIQUE(property_key)                                                                                                                           | Lookup by key during import and seeding                              |
| topic_measurement   | (topic_id, publication_status, is_primary)                                                                                                     | Topic page: load the primary value of every property in one query    |
| topic_measurement   | (topic_id, property_id, publication_status)                                                                                                    | Detail panel: all measurements of one property                       |
| topic_measurement   | UNIQUE(measurement_hash)                                                                                                                       | Idempotent publishing                                                |
| topic_measurement   | UNIQUE(topic_id, property_id, primary_guard), where primary_guard is a generated column that is 1 for a current primary row and NULL otherwise | At most one primary per topic and property, enforced by the database |
| topic_relationship  | (source_topic_id, display_priority) and (target_topic_id)                                                                                      | Outgoing and incoming neighbors                                      |
| topic_relationship  | UNIQUE(source_topic_id, target_topic_id, relationship_type_id)                                                                                 | No duplicate edges                                                   |
| exploration_history | (user_id, visited_at DESC)                                                                                                                     | "Recently explored"                                                  |

MySQL creates InnoDB indexes on foreign keys automatically; the explicit ones above cover the composite and search cases. Verify each with EXPLAIN before keeping it. Over-indexing slows writes and wastes memory.

**How the knowledge graph works in relational tables.** A graph is nodes plus edges. Nodes are rows in topic; edges are rows in topic_relationship (source, target, type, explanation, priority). "Related topics" is a query for edges where the topic is source or target, ordered by display_priority, limited to N. Expanding a node is the same query on a new topic ID. Depth-2 is two queries (or one join), capped by node count. A recursive CTE (WITH RECURSIVE) can do depth-N later, but the product rule is progressive expansion, so plain bounded queries are enough and far easier to learn. A graph database is not justified at this scale.

**Evidence classification and sources.** evidence_status is a MySQL ENUM (or a lookup table if you want labels editable without migrations): OBSERVED, ESTABLISHED, UNDER_INVESTIGATION, THEORETICAL, SPECULATIVE. It sits on the topic and on each measurement, so a topic can be "Under investigation" overall while its measured radius is "Observed". value_kind (MEASURED, DERIVED, ESTIMATED, THEORETICAL) separates observations from model output, as the SRS data policy requires. Each measurement, relationship and event points at a source row holding URL, DOI, dates and license note. verification_status (UNVERIFIED, VERIFIED, DISPUTED) and publication_status (DRAFT, PUBLISHED, RETIRED) are two separate fields, defined in section 23. Unknown values are stored as NULL, never as 0, so the UI can render "Not measured" honestly.

**Migrations.** Flyway, versioned SQL files, never edit an applied migration; fix forward with a new version.

## 7. Initial REST API specification

The API extends the SRS list with one change: related topics and graph take the **slug**, not the numeric ID, so URLs stay stable and IDs stay internal (the SRS used {id}; flagged as decision D6). All routes are under /api/v1, JSON only.

| Method    | Path                                            | Auth                                                                         | Purpose                                                             | Milestone |
|-----------|-------------------------------------------------|------------------------------------------------------------------------------|---------------------------------------------------------------------|-----------|
| GET       | /topics?category=&evidence=&page=&size=&sort=   | public                                                                       | Paged topic summaries for Explore                                   | M4        |
| GET       | /topics/{slug}                                  | public                                                                       | Full topic detail, with the primary measurement of each property    | M3        |
| GET       | /topics/{slug}/measurements?property=           | public                                                                       | Every measurement of one property, current and earlier (section 23) | M5        |
| GET       | /topics/search?q=&page=&size=                   | public                                                                       | Search names and aliases                                            | M3        |
| GET       | /topics/{slug}/related?limit=                   | public                                                                       | Bounded related topics                                              | M3        |
| GET       | /graph/{slug}?depth=1&limit=                    | public                                                                       | Nodes and edges for progressive expansion                           | M4        |
| GET       | /categories                                     | public                                                                       | Collections for filters and home cards                              | M4        |
| GET       | /experiences                                    | public                                                                       | Experience gallery                                                  | M6        |
| GET       | /experiences/{slug}                             | public                                                                       | Experience metadata and asset URLs                                  | M3        |
| GET       | /providers                                      | public                                                                       | Provider names and attribution text for the About/Sources page      | M7        |
| POST, GET | /admin/ingestion/..., /admin/staged-records/... | none in local and staging profiles, absent in production; ADMIN role from M9 | Import and review (section 19)                                      | M5        |
| POST      | /auth/register                                  | public                                                                       | Create account                                                      | M9        |
| POST      | /auth/login                                     | public                                                                       | Issue token cookies                                                 | M9        |
| POST      | /auth/refresh, /auth/logout                     | cookie                                                                       | Rotate or clear tokens                                              | M9        |
| GET       | /users/me/saved-topics                          | user                                                                         | List saved                                                          | M9        |
| POST      | /users/me/saved-topics                          | user                                                                         | Save a topic                                                        | M9        |
| DELETE    | /users/me/saved-topics/{slug}                   | user                                                                         | Unsave                                                              | M9        |
| GET       | /users/me/history?page=                         | user                                                                         | Recently explored                                                   | M9        |
| POST      | /ai/ask                                         | user or rate-limited guest                                                   | Grounded question                                                   | M11       |

Health is not under /api/v1: Spring Boot Actuator serves /actuator/health, and Nginx exposes only that Actuator path. Everything up to M8 is Release 1; M9 to M11 are Release 2.

**Example: search.** GET /api/v1/topics/search?q=trappist

{  
"items": \[  
{  
"slug": "trappist-1e",  
"name": "TRAPPIST-1e",  
"category": { "slug": "exoplanets-life", "name": "Exoplanets & Search for Life" },  
"hook": "A rocky, Earth-sized world in the habitable zone of an ultracool dwarf.",  
"evidenceStatus": "UNDER_INVESTIGATION",  
"heroImage": { "url": "https://cdn.exoverse.example/img/trappist-1e.webp", "alt": "Artist impression of TRAPPIST-1e", "imageKind": "ARTIST_IMPRESSION" }  
}  
\],  
"page": 0, "size": 20, "totalItems": 2, "totalPages": 1  
}

**Example: topic detail.** GET /api/v1/topics/trappist-1e

{  
"slug": "trappist-1e",  
"name": "TRAPPIST-1e",  
"category": { "slug": "exoplanets-life", "name": "Exoplanets & Search for Life" },  
"evidenceStatus": "UNDER_INVESTIGATION",  
"overview": "...",  
"keyProperties": \[  
{  
"key": "radius", "label": "Radius",  
"value": 0.92, "unit": "Earth radii",  
"uncertainty": { "plus": 0.03, "minus": 0.03 }, "limit": "NONE",  
"valueKind": "MEASURED", "evidenceStatus": "OBSERVED",  
"sourceId": 12, "referenceLabel": "Author et al. 2021",  
"measurementCount": 3, "agreement": "CONSISTENT", "primaryChangedOn": null  
},  
{  
"key": "surface_water", "label": "Surface water",  
"value": null, "valueKind": "THEORETICAL", "evidenceStatus": "SPECULATIVE",  
"sourceId": null, "measurementCount": 0, "agreement": "SINGLE"  
}  
\],  
"whatWeKnow": \["..."\],  
"whatRemainsUnknown": \["..."\],  
"media": \[\],  
"discoveryTimeline": \[{ "year": 2017, "type": "DETECTION", "description": "...", "sourceId": 12 }\],  
"sources": \[{ "id": 12, "title": "...", "sourceType": "JOURNAL_ARTICLE", "publisher": "...", "doi": "...", "url": "...", "publishedOn": "2021-01-01", "retrievedOn": "2026-11-20", "verificationStatus": "VERIFIED", "provider": { "name": "NASA Exoplanet Archive", "attribution": "..." } }\],  
"experience": { "slug": "planet-viewer-trappist-1e" },  
"relatedPreview": \[{ "slug": "trappist-1", "name": "TRAPPIST-1", "relationship": "ORBITS" }\]  
}

The example values above are placeholders; real numbers must come from a cited source during content curation, and I have not verified them.

**Example: measurements of one property.** GET /api/v1/topics/trappist-1e/measurements?property=radius (values are placeholders)

{  
"property": { "key": "radius", "label": "Radius", "unit": "Earth radii" },  
"agreement": "CONSISTENT",  
"current": \[  
{  
"id": 501, "primary": true,  
"value": 0.92, "uncertainty": { "plus": 0.03, "minus": 0.03 }, "limit": "NONE",  
"original": { "value": "0.920", "unit": "Earth radii" },  
"valueKind": "MEASURED", "verificationStatus": "VERIFIED",  
"source": { "id": 12, "label": "Author et al. 2021", "doi": "...", "publishedOn": "2021-01-01" },  
"delivery": { "provider": "NASA Exoplanet Archive", "dataset": "ps", "providerRowDate": "2025-05-01", "retrievedAt": "2026-11-20T09:00:00Z" },  
"selectionNote": "Archive default parameter set"  
}  
\],  
"history": \[  
{ "id": 377, "value": 0.91, "status": "SUPERSEDED", "supersededBy": 501, "source": { "id": 9, "label": "Author et al. 2018" } }  
\]  
}

**Example: graph expansion.** GET /api/v1/graph/trappist-1e?depth=1&limit=12

{  
"center": "trappist-1e",  
"nodes": \[{ "slug": "trappist-1e", "name": "TRAPPIST-1e", "category": "exoplanets-life" }, { "slug": "trappist-1", "name": "TRAPPIST-1", "category": "stars-galaxies" }\],  
"edges": \[{ "from": "trappist-1e", "to": "trappist-1", "type": "ORBITS", "explanation": "..." }\],  
"truncated": false  
}

**Validation rules.** page ≥ 0; size 1–50 (default 20); q 2–80 characters, trimmed; depth 1–2 (default 1); limit 1–25; category and evidence must be known codes (else 400); slugs match ^\[a-z0-9-\]{1,120}\$. Register: email valid and ≤ 254 chars, password 12–128 chars, display name 1–50.

**Error format** (one shape everywhere, loosely following RFC 9457 Problem Details):

{  
"timestamp": "2026-11-23T08:12:45Z",  
"status": 404,  
"error": "TOPIC_NOT_FOUND",  
"message": "No published topic with slug 'foo'.",  
"path": "/api/v1/topics/foo",  
"traceId": "a1b2c3",  
"fieldErrors": \[\]  
}

fieldErrors holds {field, message} entries on 400 validation failures. Status use: 400 invalid input, 401 unauthenticated, 403 forbidden, 404 not found, 409 conflict (duplicate email), 429 rate limited, 500 unexpected (message generic, details only in logs).

**Pagination and filtering.** Page-number pagination (page, size) with a response envelope of items, page, size, totalItems, totalPages: simple, maps directly onto Spring Data Pageable, and fine for a few hundred topics. If Explore moves to infinite scroll at a much larger scale, switch to keyset (cursor) pagination. Filtering is by explicit query parameters, not a generic query language. Sorting is whitelisted (name, updated), never raw column names.

**Versioning.** URL versioning (/api/v1). Additive changes (new fields) stay in v1; breaking changes get /api/v2 served alongside until the web client migrates. Documentation is generated with springdoc-openapi (Swagger UI at /swagger-ui in non-production).

**Provenance in public responses (v0.2).** In the topic detail response, each entry of sources gains sourceType, doi and, where the data came from a provider, a provider object (name and attribution text) plus retrievedOn; each media item carries imageKind, license and credit. The public API never proxies a provider. The import and review endpoints are listed in section 19 and exist only in non-production profiles until M9.

## 8. Frontend architecture

A Vite + React + TypeScript SPA organized by feature, not by file type. Server data goes through TanStack Query (caching, loading and error states for free), local UI state through useState/useReducer, and a store (Zustand) only if a real cross-page need appears. Redux is not recommended: nothing here needs it.

**Routes**

| Route                           | Page                                                                              | Release |
|---------------------------------|-----------------------------------------------------------------------------------|---------|
| /                               | Home                                                                              | 1       |
| /explore (?q=&category=&page=)  | Explore with search and filters; filters live in the URL so results are shareable | 1       |
| /topic/:slug                    | Topic detail                                                                      | 1       |
| /experiences                    | Experience gallery                                                                | 1       |
| /experience/:slug               | Full-screen viewer (lazy-loaded)                                                  | 1       |
| /about                          | Sources, scientific standards, attribution                                        | 1       |
| /my-universe, /login, /register | Personal area                                                                     | 2       |
| \*                              | Not found                                                                         | 1       |

**Folder structure**

frontend/src/  
app/ router.tsx, providers.tsx, layout/ (AppShell, TopNav, Footer)  
features/  
home/ explore/ topic/ experiences/ search/ auth/ (later)  
components/ hooks/ api/ types.ts  
components/ui/ Button, Card, Badge, Skeleton, ErrorState, EmptyState  
components/science/ EvidenceBadge, KeyFact, MeasurementsPanel, SourceList, ImageKindLabel  
three/ ExperienceCanvas, PlanetScene, BlackHoleScene, controls/, fallback/  
lib/ apiClient.ts, queryClient.ts, env.ts  
styles/ tokens.css (design tokens), tailwind config

**Container vs presentational.** TopicPage (container) fetches with useTopic(slug) and passes plain props to presentational components (TopicHero, KeyFactsGrid, EvidenceBadge, RelatedTopics, SourceList). Presentational components know nothing about HTTP, which makes them easy to test and reuse.

**Reusable topic detail template.** One TopicPage renders sections from the API payload in a fixed order: Hero (name, category, evidence badge, hook) → Key facts → Primary visual or 3D launcher → What we know → What remains unknown → How it works → Discovery timeline → Related topics → Sources. A section whose data is empty is hidden, so every category (planet, theory, spacecraft) uses the same component.

**Measurements (v0.3).** KeyFact shows the primary value with its uncertainty, unit, kind and short reference, and nothing else unless the API reports more than one measurement. Then it adds a text link ("3 measurements") and, when agreement is DIFFERS, the words "Studies differ". The link opens MeasurementsPanel, a lazily fetched, accessible table (query key \['measurements', slug, key\]) with current values newest first and earlier values collapsed. The component never computes agreement or picks a value: both come from the API. Display rules are in section 23.

**API integration.** A typed apiClient wrapper around fetch handles base URL, JSON, the standard error shape and cookie credentials. TypeScript types mirror the DTOs; an OpenAPI-generated client is an option once the spec stabilizes. Query keys follow \['topic', slug\], \['topics', filters\].

**3D experience architecture.** ExperienceCanvas is loaded with React.lazy so Three.js stays out of the main bundle. It owns the R3F \<Canvas\>, device capability detection (WebGL support, memory hint, prefers-reduced-motion), quality tier selection, an IntersectionObserver plus visibilitychange to pause rendering, and an error boundary that swaps in the static fallback. Scenes (PlanetScene, BlackHoleScene) are pure scene components that receive config from the experience API. Controls: orbit drag, wheel/pinch zoom, reset, and keyboard equivalents (arrows rotate, +/− zoom, R reset). GSAP is limited to the hero intro and page transitions, with reduced-motion switching it off.

**Loading, error and fallback states**

| Situation                                | Behavior                                                                           |
|------------------------------------------|------------------------------------------------------------------------------------|
| Loading                                  | Skeleton cards and hero placeholder matching final layout, no spinner-only screens |
| Empty search                             | Friendly message plus suggested searches ("habitable exoplanets", "black holes")   |
| Network or 5xx                           | ErrorState with retry; TanStack Query retries twice with backoff                   |
| 404 topic                                | Themed not-found with link back to Explore                                         |
| WebGL missing, low power, reduced motion | Static image or poster with the same caption and image-kind label                  |
| 3D chunk fails to load                   | Error boundary shows fallback and a retry button                                   |

**Responsive design.** Mobile-first Tailwind breakpoints: shorter hero crop and stacked cards on mobile, 2-column grids and a simplified info panel on tablet, full hero and richer 3D controls on desktop. No essential fact depends on hover; touch targets ≥ 44 px; low-detail model tier on mobile.

**Frontend testing.** Vitest + React Testing Library for components and hooks, MSW to mock the API, Playwright for the core journey (search → topic → related → launch 3D) and axe checks for accessibility.

## 9. GitHub repository and branching strategy

One monorepo named exoverse, description "Cinematic space exploration platform: worlds beyond our own. React, Spring Boot, MySQL." A monorepo keeps frontend, backend and infrastructure versioned together, which suits one developer and makes full-stack pull requests atomic.

exoverse/  
frontend/ Vite + React + TS  
backend/ Spring Boot (Maven)  
infra/ docker-compose.yml, nginx/, aws/ notes and IaC later  
docs/ adr/, api/, design/, learning-log/  
.github/  
workflows/ ci-frontend.yml, ci-backend.yml, docker-publish.yml, deploy-staging.yml, deploy-prod.yml, provider-smoke.yml  
ISSUE_TEMPLATE/ feature.md, bug.md  
pull_request_template.md  
README.md CONTRIBUTING.md LICENSE

**Branching.** Your proposed model (main, develop, feature, bugfix, hotfix) is Git Flow. It works, and it teaches merging well, so I recommend keeping it, with one honest caveat: for a solo project, trunk-based development (short branches straight into main) is simpler and what many teams use. Decision D3 in section 14 asks you to confirm; the CI table in section 10 works for either.

| Branch           | Purpose                           | Branches from | Merges into           | Deploys to |
|------------------|-----------------------------------|---------------|-----------------------|------------|
| main             | Production-ready, tagged releases | n/a           | n/a                   | Production |
| develop          | Integration of finished features  | main          | main via release PR   | Staging    |
| feature/\<name\> | One feature                       | develop       | develop via PR        | CI only    |
| bugfix/\<name\>  | Non-urgent fix                    | develop       | develop via PR        | CI only    |
| hotfix/\<name\>  | Urgent production fix             | main          | main and then develop | Production |

**Commit convention:** Conventional Commits, e.g. feat(topics): add GET /topics/{slug}, fix(search): escape LIKE wildcards, test(topics): cover not-found path, chore(ci): cache Maven. Types: feat, fix, docs, test, refactor, chore, ci, build.

**Feature workflow (the Git you will practice):**

1.  git switch develop && git pull: update your local integration branch.

2.  git switch -c feature/topic-detail-api: create and move to a new branch.

3.  Work in small steps: git add -p (stage chunks deliberately), git commit -m "feat(topics): ...".

4.  git fetch origin && git rebase origin/develop: replay your commits on top of the latest develop to keep history linear (only on branches nobody else uses).

5.  git push -u origin feature/topic-detail-api: publish and set upstream.

6.  Open a Pull Request into develop; CI runs; self-review the diff using the checklist below.

7.  Squash-merge in the GitHub UI, delete the branch, then git switch develop && git pull.

I will explain each command when we first run it: what it changes (working tree, index, local history or remote) and how to undo it (git restore, git reset, git revert, git reflog). Conflict resolution is practiced deliberately in milestone M1 by creating a controlled conflict between two branches.

**Pull Request process and checklist.** Template sections: What and why, Screenshots (UI), How tested, Linked issue, Checklist. Review checklist: tests added and passing; no secrets or console.log/System.out; DTOs not entities at the API boundary; loading/error/empty states for UI; evidence label and source for any scientific content; accessibility basics (focus, alt text, reduced motion); migration is additive and has a rollback note; docs updated.

**Main branch protection** (Settings → Branches): require a pull request, require the CI checks to pass, require branches to be up to date, block force-pushes and deletion, require linear history. As a solo developer, require zero approvals but keep the rule that nothing reaches main or develop without a green PR. Apply the same rules to develop.

**Issues, Projects and milestones.** GitHub Milestones = M0…M11 from section 11. Issue templates: Feature (objective, acceptance criteria, learning goals) and Bug (steps, expected, actual). A GitHub Projects board with columns Backlog, Ready, In progress, In review, Done; labels frontend, backend, db, infra, design, mvp, later.

**README.** Pitch and screenshot, architecture diagram, tech stack, quick start (docker compose up), project structure, scientific-content policy, roadmap, license, and attribution for imagery and data.

**Secrets and environment variables.** Never commit secrets. Local: .env files git-ignored, with .env.example committed. CI: GitHub Actions secrets and environment-scoped secrets (staging, production). AWS: GitHub OIDC role instead of long-lived keys; runtime secrets in AWS Systems Manager Parameter Store (free tier) rather than baked into images. Enable GitHub secret scanning and Dependabot.

## 10. CI/CD, Docker and AWS deployment

CI proves every change builds and passes tests; CD ships a tested Docker image to staging automatically and to production on approval. We build CI first (milestone M2), Docker locally before that (M1), and AWS at M8, just before the public launch, so you never learn all of it at once.

**Workflow triggers** (assuming Git Flow; D3)

| Event                         | Workflows                                          | What runs                                                                                        |
|-------------------------------|----------------------------------------------------|--------------------------------------------------------------------------------------------------|
| Push to feature/\*, bugfix/\* | ci-frontend, ci-backend (path-filtered)            | Install, typecheck, lint, unit tests; Maven compile and JUnit                                    |
| PR into develop               | Same, as required checks                           | Plus integration tests (Testcontainers MySQL), frontend production build, Docker build (no push) |
| Merge into develop            | docker-publish, deploy-staging                     | Build and push images tagged sha-\<commit\> and develop to GHCR; deploy to staging; smoke test   |
| PR into main                  | All CI plus e2e (Playwright against Compose stack) | Release candidate gate                                                                           |
| Merge or tag vX.Y.Z on main   | docker-publish, deploy-prod                        | Retag the already-tested image as vX.Y.Z; deploy to production after manual environment approval |

**Frontend CI steps:** npm ci → tsc --noEmit → ESLint → Vitest → vite build. **Backend CI steps:** mvn -B verify (compile, JUnit 5 + Mockito unit tests, then integration tests via Failsafe with Testcontainers). Cache npm and Maven dependencies to keep runs under about 5 minutes.

**Provider checks (v0.2).** No CI job calls a real provider: tests use committed fixtures and a local mock server. A separate weekly provider-smoke workflow may call the live APIs read-only to detect contract changes; it is non-blocking and never gates a merge.

**When each workflow is added.** M2: ci-frontend, ci-backend, including a Docker build without push. M3: integration tests with Testcontainers and the Playwright journey join CI. M5: provider-smoke. M8: docker-publish, deploy-staging, deploy-prod, which also applies the reviewed-data migration and syncs approved media to S3.

**Imports and media per environment.** Local: imports run; raw responses and approved images sit in a git-ignored Compose volume, and the local Nginx serves the images. Staging (from M8): the same, with a private S3 prefix for raw responses and media. Production: no imports before M9; it receives published rows through Flyway and image files through the deploy workflow.

**Docker (taught in M1).** Backend image: multi-stage build (Maven build stage, then a slim JRE 21 runtime stage, non-root user). Frontend image: multi-stage (Node build, then Nginx serving dist). docker-compose.yml runs mysql (named volume for data), api and web on one network; services reach each other by service name (jdbc:mysql://mysql:3306/exoverse), and only web publishes a port. Production Compose adds restart policies, health checks, resource limits and env-file secrets. Images are published to GHCR (GitHub Container Registry), which needs no AWS setup and is free for this scale.

flowchart LR  
Dev\[git push / PR\] --\> CI\[GitHub Actions CI\]  
CI --\>\|green, merge develop\| Build\[Build and push image to GHCR\]  
Build --\> Stg\[Deploy to staging EC2\]  
Stg --\> Smoke\[Health check + smoke test\]  
Smoke --\>\|release PR to main + approval\| Prod\[Deploy to production EC2\]  
Prod --\> Verify\[Health check\]  
Verify --\>\|fails\| Roll\[Redeploy previous image tag\]

**AWS architecture, initial:**

- **EC2** (t3.small) running Docker Compose: Nginx (TLS termination, reverse proxy to the API), Spring Boot container, and, for staging only, a MySQL container. Elastic IP attached.

- **RDS MySQL** (db.t4g.micro, single-AZ) for production once the app is stable; automated daily backups, 7-day retention.

- **S3** private bucket for the web build, models and images; **CloudFront** in front with Origin Access Control and a free ACM certificate; Route 53 or your registrar for DNS.

- **IAM:** one OIDC-trusted role for GitHub Actions allowed only to deploy (SSM Send Command on the instance, plus S3 sync and CloudFront invalidation for the bucket), an instance role to read its own Parameter Store secrets, and no long-lived access keys anywhere. Root account protected with MFA; daily work as an IAM Identity Center or IAM user.

- **Networking:** a VPC with the EC2 in a public subnet and security group allowing 80/443 from the internet and no public SSH (use SSM Session Manager); RDS in private subnets, accepting 3306 only from the EC2 security group.

**How a container gets deployed:** GitHub Actions authenticates to AWS with OIDC, sends an SSM command to the instance, the instance pulls the new image tag from GHCR, docker compose up -d replaces the container, a health check on /actuator/health verifies it, and the pipeline fails (and reverts to the previous tag) if it does not pass.

**Database migrations and rollback.** Flyway runs on application start. Rules: migrations are additive and backward compatible with the previous app version (add column, then backfill, then drop in a later release), so rolling back the app image never needs a schema rollback. Before each production deploy, take an RDS snapshot. A destructive change is a documented exception with a tested restore.

**Environments:** local (Compose), staging (mirrors production, deploys from develop), production. Staging can be stopped when idle to save money.

**Observability.** Initial: Spring Boot Actuator health, structured JSON logs to stdout, docker logs, CloudWatch agent for logs, CloudWatch alarms (CPU, health, billing), and an external uptime check. Later, only if justified: Prometheus + Grafana.

**Monitoring the data pipeline.** Every import is a row in ingestion_run with status, counts and error category, which is the first place to look. A failed run or a "contract changed" error writes an ERROR log line that a CloudWatch log alarm can match once imports run on AWS; the weekly provider-smoke workflow notifies through GitHub when a provider's format drifts. No extra monitoring service is needed.

**Approximate monthly cost** (my estimates from memory of AWS list prices, region and prices vary; confirm in the AWS Pricing Calculator before deploying):

| Item                                                                                              | Approx. USD/month |
|---------------------------------------------------------------------------------------------------|-------------------|
| EC2 t3.small, one environment, on-demand                                                          | 15–20             |
| Public IPv4 address                                                                               | about 4           |
| RDS db.t4g.micro + 20 GB storage (production)                                                     | 15–20             |
| S3 + CloudFront at portfolio traffic                                                              | 1–5               |
| Route 53 hosted zone                                                                              | 0.50              |
| CloudWatch logs and alarms                                                                        | 1–3               |
| Domain name                                                                                       | about 1 (12/year) |
| **Staging + production, both running**                                                            | **about 50–75**   |
| **Lean option:** production only, MySQL in a container on the same EC2, staging started on demand | **about 20–30**   |

**Cost controls:** set an AWS Budget alert at 10 and 25 USD before creating anything; stop staging when idle; use one small instance; delete unattached Elastic IPs and snapshots; keep CloudFront cache lifetimes long; check the Billing dashboard weekly. A free-tier account may cover part of this, but eligibility depends on when your account was created, so check it.

**Implement initially vs later.** Initially: GHCR, EC2 + Compose, S3 + CloudFront, OIDC deploy, health check, CloudWatch basics. Later and only if justified: RDS, Auto Scaling or load balancer, Redis, Prometheus/Grafana, ECS or Kubernetes.

## 11. Milestone backlog with acceptance criteria

This is the one roadmap: twelve milestones, M0 to M11, plus a content track. **The MVP is Release 1, which is M0 to M8 and ends with the public launch. Release 2 is M9 to M11. Future enhancements have no milestone number yet.** NASA ingestion is M5 and nothing else; M9 is accounts only. v0.2 still carried v0.1 numbers in this section and in sections 12 to 14, which is where the M5 versus M9 confusion came from. Sizes are rough guesses for one developer working part-time, not commitments.

| M   | Milestone                                                                                                                          | Release                             | Depends on                                            | Rough size         | Exit gate                                                                         |
|-----|------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------|-------------------------------------------------------|--------------------|-----------------------------------------------------------------------------------|
| M0  | Design baseline: sitemap, MVP wireframes, tokens, topic taxonomy                                                                   | 1                                   | Decisions D1, D8                                      | 1–2 weeks          | Wireframes for Home, Explore, Topic (with measurement states) and Viewer approved |
| M1  | Repo, Docker Compose, Spring + React skeletons, Flyway, Git practice                                                               | 1                                   | Decisions D1, D3. Not M0                              | 1–2 weeks          | docker compose up shows a page calling a health endpoint backed by MySQL          |
| M2  | CI on GitHub Actions, branch protection                                                                                            | 1                                   | M1                                                    | 3–5 days           | A red build blocks a merge; CI builds both Docker images                          |
| M3  | **Vertical slice:** TRAPPIST-1e end to end, with the API lab and the final measurement schema                                      | 1                                   | M2; M0 for the three frontend cards                   | 3–4 weeks          | Slice criteria below pass with the network off                                    |
| M4  | Explore, categories, graph expansion, content checklist, first 10 topics                                                           | 1                                   | M3                                                    | 2–3 weeks          | Explore and graph criteria pass; 10 topics published                              |
| M5  | **Scientific data integration:** provider framework, Exoplanet Archive ps import, NASA Images, review, publish, measurements panel | 1                                   | M3. Not M4                                            | 4–5 weeks          | M5 gate in section 20                                                             |
| M6  | 3D: experience shell, planet viewer, black-hole visualization                                                                      | 1                                   | M3, M0                                                | 3–4 weeks          | Fallbacks work; performance budget met                                            |
| C   | Content track: 30 sourced topics                                                                                                   | 1                                   | M4 checklist; M5 for exoplanet values and NASA images | Alongside M4 to M7 | 30 topics verified and published before the M7 gate                               |
| M7  | Home polish, About/Sources with provider attribution, accessibility and performance pass                                           | 1                                   | M4, M5, M6, C                                         | 2–3 weeks          | Lighthouse and axe targets met                                                    |
| M8  | AWS staging, then production: HTTPS, domain, backups, data migration applied                                                       | 1 (**public launch, MVP complete**) | M7; decision D4                                       | 2–3 weeks          | Rollback and restore rehearsed                                                    |
| M9  | Accounts: Spring Security, JWT cookies, saved topics, history, My Universe; ADMIN role turns on review in production               | 2                                   | M8; decision D5                                       | 3–4 weeks          | Auth tests pass, including negative cases                                         |
| M10 | Extended providers, each only if a feature needs it: a) JPL Horizons, b) MAST, c) Gaia, d) arXiv and Crossref                      | 2                                   | M5, M9; M10a also M6                                  | 1–2 weeks each     | Per provider, section 20                                                          |
| M11 | Grounded AI guide                                                                                                                  | 2                                   | M9, published content; decision D9                    | 3–4 weeks          | Answers cite stored sources; budget cap enforced                                  |

flowchart LR  
M0\[M0 Design\] --\> M3  
M1\[M1 Repo, Docker\] --\> M2\[M2 CI\]  
M2 --\> M3\[M3 Vertical slice\]  
M3 --\> M4\[M4 Explore, graph\]  
M3 --\> M5\[M5 Data integration\]  
M3 --\> M6\[M6 3D\]  
M0 --\> M6  
M4 --\> C\[C Content: 30 topics\]  
M5 --\> C  
M4 --\> M7\[M7 Polish\]  
M5 --\> M7  
M6 --\> M7  
C --\> M7  
M7 --\> M8\[M8 AWS launch: MVP\]  
M8 --\> M9\[M9 Accounts\]  
M9 --\> M10\[M10 Extra providers\]  
M5 --\> M10  
M6 -.-\>\|M10a only\| M10  
M9 --\> M11\[M11 AI guide\]  
C --\> M11

**What the dependency review changed** (tasks were traced, not just renumbered):

| Finding                                                                   | Consequence                                                                                                                |
|---------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------|
| Repo, Docker and CI need no wireframes                                    | M0 no longer blocks M1 and M2; it blocks only M3's frontend cards, so design and setup can overlap                         |
| The slice displays properties, so the measurement tables must exist in M3 | property_definition and topic_measurement are in the first migration; M5 adds to them and never rebuilds the slice's table |
| The import needs topics and the schema, not the Explore page              | M5 depends on M3, not M4. M4, M5 and M6 can run in any order; I recommend M4, M5, M6 (decision D16)                        |
| 30 topics cannot be finished before the importer exists                   | The 30-topic gate moves from M4 to the content track, checked at M7; M4's gate is 10 topics                                |
| The About/Sources page prints provider attribution                        | M7 depends on M5                                                                                                           |
| Production has no admin surface before accounts                           | M8 applies reviewed data as a migration produced in M5; production review waits for M9                                     |
| An orbit visualization needs the experience shell                         | M10a depends on M6 as well as M5 and M9                                                                                    |
| Deployment needs only container images, which exist from M2               | AWS could come earlier. I keep it at M8 for cost and learning load, and offer an early staging deploy as decision D15      |

**Size of the MVP:** adding the rough sizes of M0 to M8 gives about 19 to 27 weeks of part-time work. That is an estimate from guesses, so treat it as an order of magnitude.

**Future enhancements (no milestone yet):** Spacecraft Vault, What If, the Asterion concept, the wormhole and multiverse experiences, a visual graph canvas, ESO and other ESA archives. Redis, Kafka, OpenSearch and Kubernetes each need a measured trigger (section 12).

### M3 in full: the vertical slice, as feature cards

**F3.0 API lab and fixture.** Branch feature/api-lab.

- Objective: call the NASA Exoplanet Archive TAP service once, by hand, for TRAPPIST-1e's rows in ps; save the JSON response as a committed fixture; read the cited papers' values from it.

- Backend: a small test or command-line runner using the JDK HTTP client. No adapter, no scheduler, no production code path.

- Testing: a parser test that reads the fixture, including an empty and a malformed copy.

- Dependencies: M1. This is the only step in M3 that touches the network, and CI never repeats it.

- Acceptance: fixture committed with its request URL and retrieval time; the slice's seed values are copied from it and checked against the cited reference by you.

- Learning: what a public API is, HTTP GET and query strings, status codes, JSON parsing, REST compared with TAP/ADQL.

**F3.1 Topic read API.** Branch feature/topic-detail-api.

- Objective: GET /api/v1/topics/{slug} returns a published topic with the primary measurement of each property, its sources and evidence labels.

- Backend: Topic, PropertyDefinition, TopicMeasurement, Source entities; TopicRepository; TopicService; TopicController; TopicDetailDto records; GlobalExceptionHandler with TOPIC_NOT_FOUND.

- Database: Flyway V1\_\_core_schema.sql (the 15 core tables of section 6), V2\_\_seed_trappist_1e.sql (TRAPPIST-1e, TRAPPIST-1, two more planets, property definitions, sources; one verified primary measurement per property, taken from the F3.0 fixture).

- Testing: service unit test with Mockito; repository test and controller test (@WebMvcTest) with Testcontainers MySQL; 404 and unpublished-topic cases; a test that a second primary for the same property is refused.

- Dependencies: M1, F3.0.

- Acceptance: 200 with the documented JSON for trappist-1e; 404 in the standard error format for unknown or DRAFT slugs; each property shows unit, uncertainty, value kind and reference; measurementCount is correct; null stays null; no entity class in any controller signature.

- Learning: dependency injection, controller/service/repository, JPA mapping and lazy loading, N+1 and EntityGraph, DTOs, @Transactional, exception handling, one-to-many modeling, unique constraints.

**F3.2 Search API.** Branch feature/topic-search.

- Objective: GET /topics/search?q= finds TRAPPIST-1e by name, alias ("trappist 1e") and partial text.

- Database: topic_alias, FULLTEXT indexes migration.

- Testing: alias hit, partial hit, empty result, q too short (400).

- Acceptance: "trappist", "TRAPPIST-1 e" and "trappist-1e" all return the topic; results paged; response under 200 ms locally with seed data (measured, not assumed).

- Learning: FULLTEXT vs LIKE, indexes, EXPLAIN, query parameters, validation.

**F3.3 Related topics API.** Branch feature/related-topics.

- Objective: bounded related topics for a slug.

- Database: topic_relationship, relationship_type, seed edges.

- Acceptance: at most limit items (max 25), ordered by display priority, both directions included, each with relationship type and explanation.

- Learning: self-referencing many-to-many, joins, composite indexes.

**F3.4 Frontend foundation and search UI.** Branch feature/web-search.

- Frontend: AppShell, TopNav, search box with debounce, results dropdown, apiClient, TanStack Query provider.

- UI: keyboard navigable results, empty and error states.

- Testing: Vitest + RTL with MSW for the search component.

- Acceptance: typing "trappist" shows TRAPPIST-1e; Enter or click navigates to /topic/trappist-1e; works with keyboard only.

- Learning: React components and hooks, TypeScript types for API data, controlled inputs, debouncing, data fetching, CORS (why the browser blocks the first call and how the dev proxy fixes it).

**F3.5 Topic page.** Branch feature/web-topic-page.

- Frontend: TopicPage container, TopicHero, EvidenceBadge, KeyFactsGrid, SourceList, RelatedTopics, skeleton and 404 states.

- Acceptance: page matches the approved wireframe at mobile, tablet and desktop widths; evidence label shown as text plus icon; sources list shows retrieval date; image carries an image-kind label; related cards navigate.

- Testing: component tests for evidence badge and key facts (unit shown, null shown as unknown); one Playwright test of the full journey.

- Learning: routing, props, composition, accessibility basics.

**F3.6 Launch a 3D visualization (minimal).** Branch feature/web-planet-launch.

- Objective: a "Launch experience" button lazy-loads a simple R3F scene (textured sphere, orbit controls) for TRAPPIST-1e.

- Backend: GET /experiences/{slug} with seeded planet-viewer-trappist-1e.

- Acceptance: Three.js is absent from the initial bundle (verify with the build report); the scene appears only after the click; the fallback image appears when WebGL is disabled; label says "illustrative visualization".

- Learning: scene, camera, renderer, meshes and materials, the render loop, React.lazy, code splitting.

**M3 exit gate:** all seven cards (F3.0 to F3.6) merged through PRs with green CI, the test pyramid in place (unit, integration, one e2e), and the slice demoed end to end from a clean docker compose up with the network disconnected.

### Later milestones (summary cards, detailed when we reach them)

- **M4** (feature/explore-page, feature/categories, feature/graph-expand, feature/content-batch-1): Explore grid with filters and pagination, graph endpoint with depth and node cap, content curation checklist (each topic needs at least one source, evidence label, alt text, image kind). Acceptance: 10 topics published; every measurement sourced; no DRAFT topic reachable.

- **M5** (cards F5.0 to F5.8 in section 20): provider framework, ps import, NASA Images, staging, review, publishing, measurements endpoint and panel. Acceptance: the M5 gate in section 20.

- **M6** (feature/experience-shell, feature/planet-viewer, feature/blackhole-viz): quality tiers, pause when hidden, keyboard controls, reduced-motion. Acceptance: initial page JS under an agreed budget; viewer runs without errors on a mid-range phone; black-hole scene labeled "stylized visualization"; each scene names the reference of the values it uses.

- **Content track C** (feature/content-batch-2..n): the remaining topics up to 30, hand-written topics as seed migrations, exoplanet values through the M5 review. Acceptance: 30 topics, every one VERIFIED and PUBLISHED with sources, alt text and image kind.

- **M7**: Home hero (astronaut art, GSAP intro), About/Sources page built from GET /providers and the source list, axe and Lighthouse pass, 404 and error polish.

- **M8**: infrastructure setup, deploy workflows, HTTPS, reviewed data applied as a Flyway migration, media synced to S3, uptime check, backup restore test, rollback rehearsal.

- **M9**: app_user migration, register/login/refresh, security tests (401, 403, bad password), saved topics, history, My Universe; ADMIN role, review endpoints enabled in production, reviewed_by converted to a foreign key.

- **M10**: one adapter at a time behind the M5 framework (section 20), each starting with its terms-and-limits task.

- **M11**: AI module with a grounded prompt built only from published, verified content; rate limit and budget cap.

**Exercises per technology** are attached to the milestone where the technology first appears, listed in section 12.

## 12. Structured learning roadmap

Each technology is taught at the moment we first need it, using the same seven steps you asked for: what it is, the problem it solves, how it works inside, where it fits in Exoverse, a worked example, you implementing it step by step, and common mistakes plus interview angles. Nothing is added to look advanced.

| Milestone | Understand before you start                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | Why it matters                                                                                                                                                           | Where we apply it, and your exercise                                                                                                                                                                                           |
|-----------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| M0        | **System design:** client and server, monolith versus microservices, what a modular monolith is. **API:** REST resources and status codes. **Database:** entities, keys, normalization to 3NF. **Frontend:** design tokens, contrast and accessibility basics                                                                                                                                                                                                                                                                                                                                   | Every later decision refers back to these, and schema mistakes are the most expensive to fix                                                                             | Sections 4 to 7. Exercise: sketch the topic page's data needs and derive tables from them; normalize a messy topic sheet                                                                                                       |
| M1        | **Git and GitHub:** working tree, index and commit graph; branch, merge, rebase, conflicts; remotes and pull requests. **Docker:** image versus container, layers, Dockerfile, multi-stage builds, Compose, volumes, networks, container DNS, environment variables. **Backend:** Spring Boot project anatomy, auto-configuration, profiles. **Frontend:** Vite and TypeScript setup. **Database:** what a migration is (Flyway)                                                                                                                                                                | A reproducible environment is the base for everything, and Git is used in every later step                                                                               | Repo skeleton. Exercise: create and resolve a deliberate merge conflict; write a Dockerfile, break the database connection by misnaming the service, fix it; build a health endpoint                                           |
| M2        | **CI/CD:** workflow, job, step, runner; dependency caching; required checks; branch protection; secrets. **Testing:** the test pyramid in outline                                                                                                                                                                                                                                                                                                                                                                                                                                               | CI is the safety net that lets you change code without fear                                                                                                              | ci-frontend.yml, ci-backend.yml. Exercise: write a failing test, watch CI block the PR, fix it                                                                                                                                 |
| M3        | **Backend:** dependency injection, controller/service/repository layers, DTO versus entity, Bean Validation, exception handling, transactions. **Database:** primary and foreign keys, joins, one-to-many, JPA and Hibernate, lazy loading, the N+1 problem, unique constraints, generated columns. **Public APIs:** HTTP GET, query strings, JSON, REST versus TAP/ADQL. **Testing:** unit, integration and end-to-end; Mockito, Testcontainers, MSW, Playwright. **Frontend:** components, hooks, TanStack Query, routing, CORS. **3D:** scene, camera, renderer, render loop, code splitting | The slice sets the pattern every later feature copies                                                                                                                    | Cards F3.0 to F3.6. Exercise: reproduce an N+1 with SQL logging and fix it with a fetch join; write the same query as SQL and JPQL; write three test layers for one endpoint                                                   |
| M4        | **Database optimization:** B-tree and composite indexes, reading EXPLAIN, FULLTEXT search, offset versus keyset pagination, modeling a graph in SQL, recursive CTEs. **Frontend:** URL as state, list virtualisation only if measured                                                                                                                                                                                                                                                                                                                                                           | Explore and search are the first queries that can be slow, and index choices are a common interview topic                                                                | Explore, search, graph endpoints. Exercise: compare query plans before and after an index on 30 and on 10,000 generated rows; implement depth-2 expansion                                                                      |
| M5        | **Public API integration:** the 15 concepts in section 21 (authentication, rate limits, pagination, timeouts, retries, circuit breakers, idempotency, normalization, provenance). **System design:** adapter pattern, staging versus published data, append-only records. **Backend:** @Scheduled, @Async, thread pools. **Testing:** fixtures, mock servers, contract checks. **Kafka and event-driven architecture, as a concept lesson:** events versus commands, topics, partitions, offsets, consumer groups, delivery guarantees, the outbox pattern                                      | External data is the least reliable part of any system; this is where resilience is learned. Kafka is taught so you can judge when it is justified, which here it is not | Cards F5.0 to F5.8. Exercise: run the same import twice and prove nothing duplicates; optional lab on a throwaway branch pushes staged records through a local Kafka container, then we compare it with the table-based design |
| M6        | **3D engineering:** scene graph, geometry, materials and textures, GPU draw calls, frame budget, how R3F maps React to Three.js, shaders in outline, GLB and Draco compression, levels of detail, accessibility for canvas content                                                                                                                                                                                                                                                                                                                                                              | 3D is the product's signature and its biggest performance risk                                                                                                           | Experience shell and both scenes. Exercise: profile frame time; swap model quality tiers; add keyboard controls                                                                                                                |
| M7        | **Frontend quality:** semantic HTML, focus management, WCAG basics, Core Web Vitals, bundle analysis, image optimization, GSAP timelines. **Testing:** automated accessibility and performance checks                                                                                                                                                                                                                                                                                                                                                                                           | A portfolio site is judged in its first seconds and by its polish                                                                                                        | Home, About/Sources. Exercise: fix every axe finding; cut initial JS by a measured amount                                                                                                                                      |
| M8        | **AWS:** regions and availability zones, VPC, subnets, security groups, EC2, IAM roles and least privilege, OIDC federation, S3, CloudFront, TLS certificates, DNS, SSM, RDS, backups, CloudWatch, budgets. **CI/CD:** environments, approvals, image tags, rolling versus blue/green, rollback. **Docker:** production Compose, health checks, resource limits. **System design:** single points of failure, cost trade-offs                                                                                                                                                                   | Running software for real users is a different skill from writing it                                                                                                     | Section 10. Exercise: deploy staging by hand first, then automate it; rehearse a rollback; restore a backup into a new database                                                                                                |
| M9        | **Backend security:** the Spring Security filter chain, authentication versus authorization, password hashing, JWT, cookie flags, CSRF, CORS, XSS, rate limiting, roles. **Testing:** negative and abuse cases                                                                                                                                                                                                                                                                                                                                                                                  | Auth mistakes are the ones that hurt users                                                                                                                               | users module, admin review in production. Exercise: prove by test that one user cannot read another user's saved topics                                                                                                        |
| M10       | **Public APIs:** XML and VOTable parsing, extending an adapter without touching the pipeline, in-process caching with expiry                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | Shows whether the M5 design really absorbs a new provider                                                                                                                | One adapter per feature. Exercise: add one provider using fixtures only, before any live call                                                                                                                                  |
| M11       | **AI integration:** how LLM APIs work, grounding answers in stored data, prompt injection, cost control, evaluating answers. **System design:** keeping a third-party dependency behind a module boundary                                                                                                                                                                                                                                                                                                                                                                                       | An AI feature that invents science would break the product's promise                                                                                                     | ai module. Exercise: write questions the guide must refuse and check that it does                                                                                                                                              |

**Where each learning area is taught**

| Area you named                      | Milestones                                                                                               |
|-------------------------------------|----------------------------------------------------------------------------------------------------------|
| Backend engineering                 | M1, M3, M5, M9                                                                                           |
| Database design and optimization    | M0, M3, M4, M5                                                                                           |
| Public API integration              | M3 (lab), M5, M10                                                                                        |
| Docker and containerization         | M1, M2 (image build in CI), M8 (production Compose)                                                      |
| Kafka and event-driven architecture | M5 concept lesson and optional lab; in the product only on a measured trigger                            |
| AWS infrastructure                  | M8; the budget alarm is set before any resource exists                                                   |
| Git and GitHub                      | M1, then every pull request; protection rules in M2                                                      |
| CI/CD                               | M2 (CI), M3 (integration and e2e stages), M8 (CD)                                                        |
| Testing                             | M2 outline, M3 three layers, M5 fixtures and mock servers, M7 accessibility and performance, M9 security |
| System design                       | M0, M5, M8, M11                                                                                          |
| Frontend and 3D engineering         | M3, M4, M6, M7                                                                                           |

**Introduced only on a measured trigger**

| Technology         | Trigger that justifies it                                                                                                                                        | What we would teach                                                                             |
|--------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------|
| Redis              | A specific endpoint is measured slow or hot after indexing, e.g. repeated graph queries                                                                          | Cache-aside, TTLs, invalidation, why caching adds bugs                                          |
| Kafka              | A real asynchronous pipeline exists, e.g. ingestion fan-out (fetch → validate → enrich → index) or analytics events, and an in-process queue is no longer enough | Events, producers, consumers, topics, partitions, offsets, consumer groups, delivery guarantees |
| OpenSearch         | MySQL FULLTEXT can no longer deliver relevance, typo tolerance or facets                                                                                         | Inverted index, analyzers, scoring                                                              |
| Kubernetes         | Multiple services or scaling needs that Compose cannot meet                                                                                                      | Pods, deployments, services                                                                     |
| Prometheus/Grafana | Logs and health checks no longer answer production questions                                                                                                     | Metrics, scraping, dashboards, alerting                                                         |

I expect Kafka to remain a **concept lesson with a small optional lab** rather than part of the deployed product unless ingestion genuinely grows into a pipeline; I will tell you honestly if it is not justified, rather than adding it for the portfolio.

**Working rhythm for each lesson:** I explain the concept and show the target design, you implement in small steps on a feature branch, I review what you wrote and point out mistakes, then we merge by PR. I will not claim code works until it has been run: where I cannot run it (for example, your AWS account), I will say so and give you the verification steps instead.

## 13. Master roadmap: all 11 phases

Phases 1–3 are done once you approve this blueprint; the real work starts at phase 4. Each phase has an exit gate, and we do not start the next phase's implementation until it passes. Task-level detail for phases 6–9 is the backlog in section 11.

| \#  | Phase                              | Deliverables                                                              | Depends on | Milestones                               | Definition of Done                                                                  | Concepts to learn                             |
|-----|------------------------------------|---------------------------------------------------------------------------|------------|------------------------------------------|-------------------------------------------------------------------------------------|-----------------------------------------------|
| 1   | Requirements and SRS               | SRS v1, Visual Guide v1, this blueprint                                   | none       | Review, gaps G1–G11, rename              | Decisions in section 14 answered; SRS amended as listed in section 24               | Requirements writing, scope control           |
| 2   | System architecture                | Architecture diagrams, module map, ADRs                                   | 1          | Confirm modular monolith, stack, hosting | ADR-001..ADR-005 written                                                            | System design, trade-offs                     |
| 3   | Database and API design            | ER diagram, API spec, error and pagination standards                      | 2          | Finalize tables, endpoints, DTO shapes   | Flyway V1 draft reviewed, including the measurement tables; OpenAPI skeleton agreed | Normalization, REST                           |
| 4   | UI/UX finalization                 | MVP wireframes, design system, component inventory, asset list            | 1          | M0                                       | MVP screens approved at 3 breakpoints                                               | Design systems, accessibility                 |
| 5   | Repository and dev environment     | Repo, skeletons, Compose, Flyway, Git workflow, CI                        | 3          | M1, M2                                   | Clean clone runs with one command; CI required on PRs                               | Git, Docker, GitHub                           |
| 6   | Core full-stack development        | Vertical slice, Explore, search, graph                                    | 4, 5       | M3, M4                                   | Slice and M4 acceptance criteria pass                                               | Spring, JPA, React, SQL                       |
| 7   | 3D experiences and scientific data | Data integration, planet viewer, black-hole visualization, 30 topics      | 6          | M5, M6, content track                    | M5 gate passed; fallbacks work; every claim sourced and labeled                     | Public APIs, Three.js, scientific data policy |
| 8   | Testing and optimization           | Coverage on core logic, e2e journey, accessibility and performance budget | 6, 7       | M7, plus test hardening throughout       | Lighthouse and axe targets met; no failing or skipped tests                         | Test strategy, profiling                      |
| 9   | CI/CD implementation               | Full pipelines, image publishing, environment approvals                   | 5, 8       | M2 extended, M8 pipelines                | Merge to develop deploys staging automatically                                      | GitHub Actions, GHCR, OIDC                    |
| 10  | AWS staging and production         | Live HTTPS site, backups, monitoring, rollback                            | 9          | M8                                       | Public URL up; restore and rollback rehearsed                                       | AWS, networking, IAM                          |
| 11  | Documentation and portfolio        | README, architecture doc, demo video, ADRs, case study                    | 10         | After M8                                 | A stranger can run it locally and understand it in 10 minutes                       | Technical writing                             |

Phases 1 to 11 deliver the MVP (Release 1, milestones M0 to M8). Release 2 follows as M9 accounts, M10 extended providers and M11 the AI guide, and the future enhancements come after that. Phases are the view your brief asked for; milestones in section 11 are the plan we work from.

### Phase 4 (UI/UX finalization) plan

We design only what Release 1 needs now; the rest is designed when its milestone approaches. Tool choice (Figma, which you can connect, or code-based prototypes) is decision D8.

| Item                                                                                                     | When                                    | Notes                                                                                                                                                                  |
|----------------------------------------------------------------------------------------------------------|-----------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Sitemap and user journeys                                                                                | Now                                     | Home → Explore → Topic → Experience; guest-first                                                                                                                       |
| Wireframes: Home, Explore, Topic detail, Experiences list, Experience viewer, About                      | Now (MVP)                               | Desktop, tablet, mobile each. Topic detail includes the measurement states of section 23: one value, several values, "Studies differ", "Updated", and the detail panel |
| Design system: tokens from the Visual Guide, type scale, spacing, buttons, cards, badges, borders, icons | Now                                     | Verify contrast of muted text and accents before locking                                                                                                               |
| Component library inventory                                                                              | Now                                     | Matches the components/ui and components/science folders in section 8                                                                                                  |
| States: hover, focus, pressed, loading, empty, error                                                     | Now                                     | One sheet for all components                                                                                                                                           |
| Motion spec and 3D viewer interaction spec                                                               | Now (short)                             | 200–500 ms UI transitions; controls per Visual Guide                                                                                                                   |
| Image and 3D asset requirements and licensing list                                                       | Now                                     | Hero astronaut art is the long-lead item (D7)                                                                                                                          |
| My Universe, login, AI Guide panel                                                                       | Before M9 (accounts) and M11 (AI guide) | Not blocking Release 1                                                                                                                                                 |
| Spacecraft Vault, Asterion, wormhole, multiverse concepts                                                | Before expansion                        | Each must visibly state its speculative status                                                                                                                         |

I have not produced wireframes or visual references in this document. If you approve, the next deliverable is the Phase 4 pack: sitemap, MVP wireframes and the design system.

## 14. Decisions, assumptions and open questions

Three lists, kept apart: what you have confirmed, what I recommend and still need a yes or no on, and what only you can answer. D1, D3, D6, D8 and D13 block the first code (M1 to M3); the rest are needed by the milestone shown. No code will be written until you answer.

**Confirmed by you**

| \#  | Decision                                                                                                                                                                | Where you said it                   |
|-----|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------|
| C1  | The product is named Exoverse, tagline "Worlds beyond our own"                                                                                                          | Your name choice                    |
| C2  | Stack: React + TypeScript, Java + Spring Boot, MySQL, Docker, GitHub Actions, AWS, Three.js / React Three Fiber                                                         | v0.3 brief, section 5               |
| C3  | Modular monolith. Kafka, Redis, OpenSearch and Kubernetes only when justified                                                                                           | v0.2 and v0.3 briefs                |
| C4  | Multi-source data through backend adapters; the frontend never calls a provider. NASA Exoplanet Archive and NASA Images come first, behind manual review (this was D10) | v0.2 brief; v0.2 direction approved |
| C5  | The TRAPPIST-1e slice does not depend on a live API                                                                                                                     | v0.2 brief                          |
| C6  | Different measurements of one property are preserved, never overwritten                                                                                                 | v0.3 brief                          |
| C7  | Solo portfolio project and a structured learning journey; no application code before the plan is approved                                                               | All briefs                          |

**Recommended, awaiting your yes or no**

| \#  | Decision                                                                                  | Recommendation                                                                                                                             | Alternative                                                                                       | Needed by                   |
|-----|-------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------|-----------------------------|
| D1  | Identifiers that follow from the name: com.exoverse, repo exoverse, image names           | Confirm, after checking domain, GitHub and trademark availability yourself                                                                 | Different identifiers; renaming later is costly                                                   | Before M1                   |
| D2  | Release split: MVP public without accounts; accounts, extra providers and AI in Release 2 | Approve                                                                                                                                    | Accounts in Release 1 (adds about 3–4 weeks before launch)                                        | Before M1                   |
| D3  | Branching model                                                                           | Keep Git Flow (main, develop, feature, bugfix, hotfix) for learning                                                                        | Trunk-based with short branches into main                                                         | Before M1                   |
| D4  | Hosting shape and region                                                                  | EC2 + Compose; lean option first (about 20–30 USD/month), RDS when budget allows. Region closest to you, e.g. Mumbai (ap-south-1); confirm | Elastic Beanstalk or ECS                                                                          | Before M8                   |
| D5  | Auth token strategy                                                                       | JWT in HttpOnly SameSite cookies with refresh rotation                                                                                     | Bearer token in the Authorization header                                                          | Before M9                   |
| D6  | Public identifiers: slugs in topic and graph URLs instead of the SRS's numeric {id}       | Approve slugs                                                                                                                              | Keep numeric IDs                                                                                  | Before M3                   |
| D7  | Hero astronaut art: source and licensing                                                  | Original or commissioned art; if AI-generated, label it as illustration, never as a photograph, and keep NASA insignia out of it           | Licensed stock illustration                                                                       | Before M7 (start early)     |
| D8  | UI design tool for Phase 4                                                                | Figma, then code the components                                                                                                            | Design in code with Storybook                                                                     | Before M0                   |
| D9  | AI provider, monthly budget cap, guest access                                             | Decide at M11; likely signed-in users only with a hard cap                                                                                 | Open to guests with per-IP limits                                                                 | Before M11                  |
| D11 | Review without accounts in Release 1                                                      | Admin endpoints only in local and staging profiles; production receives reviewed data as a Flyway migration                                | Bring a minimal admin login forward into M5                                                       | Before M5                   |
| D12 | Which Exoplanet Archive table to import                                                   | ps, every reference row for the selected planets                                                                                           | pscomppars, simpler but mixes references in one row                                               | Before M3 (the fixture)     |
| D13 | Measurement model                                                                         | Append-only topic_measurement; reviewer chooses the primary, starting from the archive's default set                                       | One value per property, overwritten on update (v0.2)                                              | Before M3 (first migration) |
| D14 | Imported images                                                                           | Copy approved NASA images into our own storage with per-asset credit, licence and reviewer-chosen image kind                               | Hotlink provider URLs                                                                             | Before M5                   |
| D15 | When AWS first appears                                                                    | At M8, as planned                                                                                                                          | A small staging deploy right after M3, for earlier feedback at about 20–30 USD/month from then on | Before M4                   |
| D16 | Order of M4, M5, M6                                                                       | M4, then M5, then M6                                                                                                                       | Any order; M6 first if you want 3D early for motivation                                           | Before M4                   |

D10 from v0.2 is now C4. Library choices for M5 (HTTP client, Resilience4j, WireMock, Caffeine) are settled by short ADRs in card F5.0 and F5.1, not here.

**Open questions only you can answer**

| \#  | Question                                                                                                    | Why I need it                                           |
|-----|-------------------------------------------------------------------------------------------------------------|---------------------------------------------------------|
| Q1  | How many hours per week can you give this?                                                                  | Turns the rough sizes in section 11 into dates          |
| Q2  | How comfortable are you today with Java and with React?                                                     | Sets the pace of the M1 and M3 lessons                  |
| Q3  | Do you already have an AWS account and a domain?                                                            | Free-tier eligibility and D4                            |
| Q4  | Should the first lesson be Git plus Docker (my suggestion) or Spring Boot?                                  | Order inside M1                                         |
| Q5  | Is the Release 1 exoplanet list right: TRAPPIST-1e, Proxima b, Kepler-452b, K2-18b, TOI-700 d, 55 Cancri e? | It fixes the M5 import scope                            |
| Q6  | Who reviews the science besides you, if anyone?                                                             | The reviewer is the control that keeps wrong values out |

**Other assumptions I made, which you can overrule:** Java 21 LTS with Spring Boot 3.x; Vite instead of Next.js (the app is an SPA with no server-side rendering requirement in the SRS); TanStack Query for server state; Testcontainers for integration tests; GHCR instead of ECR for images; MySQL FULLTEXT for search; GitHub-hosted runners; English only; the numbering of the "Phase 6–9" in your second brief maps onto the roadmap in section 13 as UI/UX = phase 4, repo setup = phase 5, development = phases 6–8, CI/CD and AWS = phases 9–10.

**What is and is not verified.** Verified on 23 Nov 2026 against official pages: the provider facts in section 16. Not verified: AWS prices (section 10, from memory), every planet value in the examples (placeholders), domain and trademark availability, and anything marked "not stated" or "to test". Not done: wireframes or visuals, any code, any action in AWS or GitHub. The SRS and Visual Guide remain as uploaded; section 24 lists the amendments they need.

## 15. Multi-source data architecture

Providers are inputs, MySQL is the site's source of truth. Exoverse keeps working if every provider is down, because users only ever read data that was fetched, validated, reviewed and published earlier.

flowchart LR  
subgraph P\[External providers, read only\]  
NEA\[NASA Exoplanet Archive TAP\]  
NIL\[NASA Image and Video Library\]  
JPL\[JPL Horizons, SBDB, close approach\]  
MAST\[MAST, Gaia, ESO\]  
LIT\[arXiv, Crossref\]  
end  
subgraph B\[Spring Boot modular monolith\]  
INT\[integration: provider adapters + resilient HTTP\]  
ING\[ingestion: pipeline, staging, review\]  
CORE\[topics, sources, media, relationships\]  
API\[REST API /api/v1\]  
end  
RAW\[(Raw responses: file store + checksum)\]  
STG\[(MySQL staging tables)\]  
PUB\[(MySQL published tables)\]  
FE\[React frontend\]  
NEA --\> INT  
NIL --\> INT  
JPL -.-\>\|later\| INT  
MAST -.-\>\|later\| INT  
LIT -.-\>\|later\| INT  
INT --\> RAW  
INT --\> ING  
ING --\> STG  
STG --\>\|human approves\| CORE  
CORE --\> PUB  
PUB --\> API  
API --\> FE

Solid arrows are Release 1; dashed arrows are later providers that plug into the same layer.

**Design principles**

1.  **The frontend never calls a provider.** Reasons: API keys stay on the server, browsers hit CORS limits on most archives, provider rate limits would be shared by every visitor, and a live call carries no provenance or review.

2.  **Adapters absorb protocol differences.** TAP/ADQL, Atom XML, VOTable and JSON stay inside integration; the rest of the code sees one normalized record shape (section 17).

3.  **Every published value is traceable** to a raw response (checksum and retrieval time), a provider and dataset, and a scientific reference (section 18).

4.  **Nothing publishes itself.** Staged records need a human approval. AI-generated text is never ingested or published without review, and the AI guide (M11) only reads published, reviewed content.

5.  **Providers are switched on one at a time** by configuration. A provider with no adapter, no fixture tests and no documented license row in section 16 cannot ingest.

6.  **Images are copied, not hotlinked,** where the license allows it, into our own S3 bucket so pages do not break if a provider URL changes.

**Two ways external data is used.** Batch ingestion (scheduled or manually triggered) is the main path and is what all of Release 1 uses. Occasional on-demand lookups, for example an admin searching the NASA image library while curating a topic, are allowed but still go through the backend and never reach end users directly.

**When scheduled jobs and simple async are enough (and Kafka is not needed)**

| Need                                                                                           | Sufficient here                                                                                                        | What would justify more                                                                              |
|------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------|
| Run an import nightly or weekly                                                                | Spring @Scheduled cron job on the single backend instance; every run is a row in ingestion_run                         | Several backend instances that must not run the same job: add a database lock (ShedLock-style) first |
| Long import must not block an HTTP request                                                     | Admin trigger returns 202 Accepted; the work runs on a bounded @Async thread pool; progress is read from ingestion_run | A run takes hours and must resume after a crash: persist a cursor in the run row first               |
| Slow provider (arXiv allows 1 request per 3 seconds)                                           | Sequential fetching with a rate limiter; throughput is limited by the provider, so a queue adds nothing                | none                                                                                                 |
| Retry after a failure                                                                          | Retries with backoff inside the adapter, plus idempotent staging so re-running a whole job is safe                     | none                                                                                                 |
| Many independent consumers reacting to each new record, event replay, or cross-service fan-out | Not our situation: one app, one database                                                                               | This is the point where Kafka starts to make sense                                                   |

Expected volume is tens to a few thousand records per run, so a database table is a perfectly good job record and queue. Adding more providers does not change that.

## 16. Provider evaluation matrix

Two providers are in Release 1 (NASA Exoplanet Archive, NASA Image and Video Library); the rest are Release 2, optional or not planned. For v0.3 I re-read each provider's official documentation on 23 Nov 2026 and rebuilt the matrix from those pages only. Three labels are used throughout: a plain statement is **verified on the linked official page**; **not stated** means the official page I read is silent, so we must not assume it; **to test** means it can only be settled by a real call during the adapter's first task. Only 5 of the 12 services return plain REST/JSON; the others are TAP/ADQL, Atom XML, map tiles or JSON that wraps text, and MAST's request format is still to confirm.

**Table A: verified functionality, protocol, formats and authentication**

| Provider                                                                                                      | Verified official functionality                                                                                                                                                                                                                                                                                                                                               | Protocol and formats                                                                                                             | Authentication                                                                                                                      | Release                |
|---------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------|------------------------|
| [NASA Exoplanet Archive TAP](https://exoplanetarchive.ipac.caltech.edu/docs/TAP/usingTAP.html)                | Tables ps (one row per planet per reference) and pscomppars (one composite row per planet), plus stellarhosts and others. In ps: default_flag, pl_refname, pl_pubdate, releasedate, rowupdate, and per-value err1, err2 and lim columns ([column definitions](https://exoplanetarchive.ipac.caltech.edu/docs/API_PS_columns.html)). The alias lookup is **not** a TAP service | TAP with ADQL, synchronous and asynchronous. Formats: VOTable (default), CSV, TSV, JSON, IPAC. **Not REST**                      | Not stated (the guide shows no key in any example)                                                                                  | **1 (M5)**             |
| [NASA Image and Video Library](https://images.nasa.gov/docs/images.nasa.gov_api_docs.pdf)                     | /search, /asset/{nasa_id}, /metadata/{nasa_id}, /captions/{nasa_id}, /album/{album_name}; search is paged with page and page_size (default 100). Item fields shown: nasa_id, title, description, center, keywords, date_created, media_type                                                                                                                                   | REST over HTTPS at images-api.nasa.gov; JSON (Collection+JSON), errors too. Docs v1.22.0, 6 Jan 2023                             | Not stated in the official PDF. To test: third-party clients call it without a key                                                  | **1 (M5)**             |
| [NASA DONKI](https://ccmc.gsfc.nasa.gov/tools/DONKI)                                                          | Space-weather event catalogue. Since 30 Sep 2026 the app and API live on ccmc.gsfc.nasa.gov; paths after /DONKI/ are unchanged                                                                                                                                                                                                                                                | REST; JSON (text or JSON stated for one catalogue). Also offered through the api.nasa.gov gateway                                | A key on the api.nasa.gov gateway ([key rules](https://api.nasa.gov/assets/html/authentication.html)); not stated for the CCMC host | Not planned            |
| [NASA GIBS](https://www.earthdata.nasa.gov/gibs)                                                              | Over 1,000 Earth imagery products as map tiles                                                                                                                                                                                                                                                                                                                                | WMTS (key-value and REST-style tile URLs), WMS, TWMS, GDAL. Returns **image tiles, not JSON**                                    | Not stated                                                                                                                          | Not planned            |
| [JPL Horizons API](https://ssd-api.jpl.nasa.gov/doc/horizons.html)                                            | Ephemerides and object data for Solar System bodies and spacecraft; a separate file API accepts a batch input file by POST                                                                                                                                                                                                                                                    | HTTP GET; format=json (default) or text. The JSON carries signature and one result field holding **plain text**. v1.3, June 2025 | Not stated                                                                                                                          | 2 (M10a)               |
| [JPL SBDB API](https://ssd-api.jpl.nasa.gov/doc/sbdb.html)                                                    | Orbit and physical data for one small body per request                                                                                                                                                                                                                                                                                                                        | HTTP GET only; JSON with a signature version. v1.3, Sept 2021                                                                    | Not stated                                                                                                                          | 2, optional            |
| [JPL close-approach (CAD) API](https://ssd-api.jpl.nasa.gov/doc/cad.html)                                     | Close approaches of asteroids and comets, filterable by date, distance and body                                                                                                                                                                                                                                                                                               | HTTP GET only; JSON with fields, data, count. v1.5, Mar 2023                                                                     | Not stated                                                                                                                          | 2, optional            |
| [Gaia Archive TAP+](https://www.cosmos.esa.int/web/gaia-users/archive/programmatic-access)                    | ADQL queries on the Gaia catalogues; sync by GET, async jobs by POST; job results fetched later                                                                                                                                                                                                                                                                               | TAP+ at gea.esac.esa.int/tap-server/tap. Formats: VOTable (default), plain VOTable, CSV, JSON, FITS                              | Anonymous works; login adds private space and persistent jobs                                                                       | 2 (M10c)               |
| [ESO Science Archive](https://archive.eso.org/cms/eso-data/programmatic-access.html)                          | tap_obs (raw and reduced observations), tap_cat (catalogues, cone searches only), SSAP spectra, DataLink, cutouts                                                                                                                                                                                                                                                             | TAP with ADQL, sync and async. VOTable by default; FITS, JSON and TXT available                                                  | Anonymous for public data; OAuth2 token (valid 8 hours) for proprietary data                                                        | Future, only if needed |
| [MAST](https://outerspace.stsci.edu/display/MASTDOCS/Using+MAST+APIs)                                         | Web services at mast.stsci.edu/api/v0, the astroquery.mast Python client and download scripts for Hubble, JWST, TESS and other missions                                                                                                                                                                                                                                       | HTTP web services. Request and response format are **not stated** on the overview page; to confirm in the service docs           | Most data anonymous; a MAST API token for protected data (expires after 10 idle days or 60 days)                                    | 2 (M10b)               |
| [arXiv API](https://info.arxiv.org/help/api/user-manual.html)                                                 | Search and fetch preprint metadata; start and max_results paging                                                                                                                                                                                                                                                                                                              | HTTP GET or POST at export.arxiv.org/api/query. **Atom 1.0 XML only**, including errors                                          | None mentioned                                                                                                                      | 2 (M10d)               |
| [Crossref REST API](https://crossref.org/documentation/retrieve-metadata/rest-api/access-and-authentication/) | Bibliographic metadata by DOI or by query: works, journals, funders and more                                                                                                                                                                                                                                                                                                  | REST at api.crossref.org; JSON                                                                                                   | None for the public pool; mailto selects the polite pool; a key only for the paid Plus pool                                         | 2 (M10d)               |
| Other ESA archives                                                                                            | Not evaluated in v0.3                                                                                                                                                                                                                                                                                                                                                         | Not evaluated                                                                                                                    | Not evaluated                                                                                                                       | Future, only if needed |

**Table B: rate limits, licensing, update frequency and limitations**

| Provider                     | Rate limits                                                                                                                                                                                                                                                                                                               | Licensing and attribution                                                                                                                                                                                                                                                                                                              | Update frequency                                                                                             | Known limitations and what is still to test                                                                                                                                                                                                                                            |
|------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| NASA Exoplanet Archive TAP   | Not stated. The guide only advises a TAP client for large downloads                                                                                                                                                                                                                                                       | Data may be used with acknowledgement; cite the table's DOI with the access date ([PS table DOI](https://ipac.caltech.edu/doi/10.26133/NEA12))                                                                                                                                                                                         | Generally weekly, sometimes skipping a week ([FAQ](https://exoplanetarchive.ipac.caltech.edu/docs/faq.html)) | The default parameter set comes from a single reference and is not always the most precise. pscomppars is "not necessarily self-consistent". Queries must be single-line ADQL. **To test:** POST support, row and time limits, the values used in lim columns, behaviour of async jobs |
| NASA Image and Video Library | Not stated                                                                                                                                                                                                                                                                                                                | [NASA media guidelines](https://www.nasa.gov/multimedia/guidelines/index.html): content is generally not copyrighted in the US and NASA should be credited; the insignia and logotype are protected; identifiable people need permission for commercial use; third-party copyrighted items are marked and need the holder's permission | Not stated                                                                                                   | The API documents no licence field and no image-type field, so a reviewer must record credit, licence and image kind for every asset. **To test:** keyless access, maximum page_size, contents of metadata.json                                                                        |
| NASA DONKI                   | Through api.nasa.gov: 1,000 requests per hour per key by default; DEMO_KEY is 30 per hour and 50 per day per IP                                                                                                                                                                                                           | Provided "as is"; described as experimental research information, with NOAA SWPC named as the official forecast source                                                                                                                                                                                                                 | Not stated                                                                                                   | Outside Exoverse's subject. Old kauai.ccmc.gsfc.nasa.gov links need the new host                                                                                                                                                                                                       |
| NASA GIBS                    | Not stated                                                                                                                                                                                                                                                                                                                | An acknowledgement statement is requested                                                                                                                                                                                                                                                                                              | Not stated on the pages I read                                                                               | Earth imagery only; needs a map client rather than our ingestion model                                                                                                                                                                                                                 |
| JPL Horizons                 | Not stated                                                                                                                                                                                                                                                                                                                | Not stated                                                                                                                                                                                                                                                                                                                             | Not stated                                                                                                   | Output is text inside JSON, so parsing is brittle. Errors can arrive with HTTP 200, so the payload must be checked. Clients must compare the signature version with the documented one. **To test:** fair-use limits                                                                   |
| JPL SBDB and CAD             | Not stated; both document HTTP 503 for temporary overload                                                                                                                                                                                                                                                                 | Not stated                                                                                                                                                                                                                                                                                                                             | CAD says "current" data; no frequency given                                                                  | One object per SBDB request; bulk lists need the separate SBDB Query API. Solar System scope only                                                                                                                                                                                      |
| Gaia Archive TAP+            | **Official pages disagree**: an archived FAQ lists anonymous sync timeout 30 s and 3,000,000 rows; the current "extract data" help says sync queries time out after 60 s (anonymous) or 90 s (registered) and return at most 2,000 sources. To test before M10c                                                           | The DR2 credit page says the data are "open and free to use, provided credit is given to 'ESA/Gaia/DPAC'"; confirm the wording for the release we use                                                                                                                                                                                  | Numbered data releases, not continuous updates                                                               | Very large tables: targeted queries by identifier or position only. Anonymous job results are temporary                                                                                                                                                                                |
| ESO Science Archive          | No row or time limit stated; the data policy asks for at most five concurrent downloads                                                                                                                                                                                                                                   | [CC BY 4.0](https://archive.eso.org/cms/eso-data-access-policy.html) with ESO retaining copyright; fixed acknowledgement wording; file headers must be preserved                                                                                                                                                                       | Not stated                                                                                                   | Proprietary period is typically one year. TAP upload is not implemented. tap_cat supports cone searches only                                                                                                                                                                           |
| MAST                         | Not stated                                                                                                                                                                                                                                                                                                                | Data-use and citation guidance is linked from the overview page; not read yet                                                                                                                                                                                                                                                          | Not stated                                                                                                   | Returns observation metadata and files, not curated science values. Large JWST queries may time out. **To test:** request format, paging, limits                                                                                                                                       |
| arXiv API                    | At most one request every three seconds, on a single connection, across all machines we control ([terms](https://info.arxiv.org/help/api/tou.html))                                                                                                                                                                       | Metadata is CC0 1.0. E-prints stay under copyright: link to the abstract page and never store or serve PDFs. Do not imply arXiv endorses the project                                                                                                                                                                                   | Daily; one call per day per query is enough                                                                  | At most 2,000 results per call and 30,000 per query. Default ordering is relevance. Bulk harvesting belongs on OAI-PMH, which we do not plan to use                                                                                                                                    |
| Crossref REST API            | Public pool: 5 requests/s for single records, 1/s for list queries, 1 concurrent. Polite pool: 10/s, 3/s, 3 concurrent. List limits date from [21 July 2026](https://community.crossref.org/t/refining-rest-api-limits-for-improved-stability-and-reliability/16137). Exceeding them returns 429; blocked clients get 403 | Bibliographic metadata is treated as facts with no reuse restriction; abstracts may be copyrighted ([licence page](https://crossref.org/documentation/retrieve-metadata/rest-api/rest-api-metadata-license-information))                                                                                                               | Not stated                                                                                                   | Metadata quality depends on what publishers deposit. Send mailto and a descriptive User-Agent, cache responses, back off when responses slow                                                                                                                                           |

**What the matrix means for planning**

- **Release 1 (M5):** NASA Exoplanet Archive and NASA Images only.

- **We import ps, not pscomppars.** ps keeps each reference's own self-consistent values, which is exactly what the measurement model in section 23 needs; default_flag gives the reviewer a starting choice for the value shown first.

- **Aliases cannot come from TAP.** v0.2 assumed an alias table; the archive's alias lookup is a separate service. Release 1 aliases are entered by hand, and the lookup service is evaluated in M5 as an optional extra.

- **Release 2 (M10), each only when a concrete feature needs it:** JPL Horizons for orbit visualizations, MAST for observation links, Gaia for host-star context, arXiv and Crossref for reference metadata.

- **Not planned:** DONKI and GIBS, because they do not serve worlds beyond our own.

- **Future, only if needed:** ESO and other ESA archives.

- **Corrections to v0.2 claims:** the DONKI move is dated 30 Sep 2026 on the official page (v0.2 quoted a third-party date); an ESO script deprecation and an arXiv acknowledgement text that v0.2 mentioned do not appear on the official pages I read, so both are removed; arXiv metadata being CC0 is now confirmed from arXiv's own terms.

- Every adapter card still starts with a terms-and-limits task that settles its "to test" items against a live call and records the result in external_provider.

## 17. Provider-adapter design and backend modules

Two modules split the work cleanly: integration knows how to talk to providers and knows nothing about Exoverse topics; ingestion knows the Exoverse workflow (staging, review, publishing) and makes no HTTP calls. Only integration may import an HTTP client.

| Module              | Responsibility                                                                         | Owns tables                                                                         | Depends on                          |
|---------------------|----------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------|-------------------------------------|
| integration (new)   | Provider adapters, shared resilient HTTP, TAP helper, parsers, normalizer              | external_provider, external_dataset (seeded metadata: URLs, protocol, license note) | common only                         |
| ingestion (revised) | Run orchestration, staging, validation, duplicate detection, review states, publishing | ingestion_run, staged_record, staged_measurement                                    | integration, topics, sources, media |
| topics (extended)   | Also owns the link between a topic and its external identifiers                        | adds topic_external_ref                                                             | sources, media                      |
| sources (extended)  | Scientific references with type, DOI and arXiv id                                      | source (new columns)                                                                | none                                |
| media (extended)    | Asset provenance: provider, external id, source URL, retrieval date                    | media_asset (new columns)                                                           | none                                |

The rule from section 5 still holds: ingestion publishes by calling the public services of topics, sources and media, never their repositories.

**Components inside integration**

| Component                                                                                         | What it does                                                                                                                                                                                         |
|---------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| ExternalDataProvider (interface)                                                                  | One per provider: its code, the datasets it offers, fetch(request) returning a raw response, parse(raw) returning provider records                                                                   |
| NasaExoplanetArchiveClient, NasaImagesClient                                                      | Release 1 adapters                                                                                                                                                                                   |
| JplHorizonsClient, JplSmallBodyClient, MastClient, GaiaArchiveClient, ArxivClient, CrossrefClient | Later adapters (M10), same interface; ESO and others only if added                                                                                                                                   |
| ProviderHttpExecutor                                                                              | The only code that sends requests: timeouts, retry with exponential backoff and jitter, per-provider rate limiter, per-provider circuit breaker, response-size cap, User-Agent with contact, logging |
| TapClient                                                                                         | Shared helper for TAP/ADQL: builds sync requests, runs and polls async jobs; reused by the NASA Exoplanet Archive and later Gaia and ESO adapters                                                    |
| Parsers                                                                                           | JSON (Jackson), Atom XML for arXiv, VOTable for Gaia; chosen per adapter, each tested on saved files                                                                                                 |
| Normalizer                                                                                        | Converts a provider record to the normalized shape using a per-dataset mapping, including unit conversion, while keeping the original value and unit                                                 |
| ProviderRegistry                                                                                  | Finds adapters by code and applies the enabled flag from configuration                                                                                                                               |

**Normalized internal representation** (two stages so each is testable on its own):

| Stage                                | Contains                                                                                                                                                                                                                |
|--------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| ProviderRecord (after parsing)       | Provider, dataset and version, external record id, original source URL, retrieval timestamp, raw-response reference, record type, the provider's own fields as received                                                 |
| NormalizedRecord (after normalizing) | Same identity, plus the Exoverse target (for example planet name to match a topic) and a list of NormalizedMeasurement, or a media item, or a reference                                                                 |
| NormalizedMeasurement                | Property key, original value and unit, normalized value and unit, uncertainty plus and minus, limit flag, value kind (measured, derived, estimated), reference label, DOI and publication date, the provider's row date |

**Failure categories** the executor reports, so the pipeline reacts correctly:

| Category         | Typical cause                                             | Reaction                                                                                         |
|------------------|-----------------------------------------------------------|--------------------------------------------------------------------------------------------------|
| Unavailable      | Timeout, connection error, HTTP 5xx                       | Retry with backoff, then fail the run; circuit opens after repeated failures                     |
| Rate limited     | HTTP 429                                                  | Wait and retry, honoring Retry-After when sent; lower the request rate                           |
| Contract changed | Parse failure, missing columns, API version field changed | Fail the run immediately, no retry, raise an alert; the saved raw response is kept for diagnosis |
| Bad request      | HTTP 4xx caused by our query                              | Fail the run; fix the query                                                                      |

**Packages and test fixtures**

backend/src/main/java/com/exoverse/  
integration/  
api/ ExternalDataProvider, FetchRequest, RawResponse, ProviderRecord, ProviderException types  
http/ ProviderHttpExecutor, rate-limit and resilience settings  
tap/ TapClient, AdqlQueryBuilder, async job polling  
nasa/ NasaExoplanetArchiveClient, NasaImagesClient, dataset mappings  
normalize/ Normalizer, UnitConverter, NormalizedRecord, NormalizedMeasurement  
jpl/ mast/ gaia/ arxiv/ crossref/ (added in M10)  
ingestion/  
api/ service/ domain/ repository/ validation/ job/  
backend/src/test/resources/fixtures/providers/  
nasa-exoplanet-archive/ps/ trappist-1e.json, empty.json, malformed.json  
nasa-images/search/ trappist-1.json, no-results.json

**How this keeps the vertical slice independent of live APIs.** Parsers and the normalizer are tested against the committed fixtures, the HTTP layer is tested against a local mock server (timeouts, 429, 500, bad JSON), and the TRAPPIST-1e slice in M3 is seeded from one saved Exoplanet Archive response. A separate non-blocking scheduled workflow may call the live APIs weekly to detect contract changes; it never gates a merge.

**Optional guardrail:** an architecture test (for example with ArchUnit) can enforce that only integration imports HTTP clients and that no module reads another module's repositories. I would introduce it when we first teach modular boundaries in M5.

## 18. Database changes for multi-source data

Six new tables and a few new columns are enough. The full ER diagram in section 6 is updated to match; this section explains the additions. Everything stays in third normal form: staged_record.payload is a JSON snapshot for the reviewer to read, while every value we query or publish lives in relational columns.

**v0.3 change.** topic_property is replaced by property_definition and topic_measurement (section 23), and the published row now carries its own provenance instead of pointing at a staging row. Staging tables are a workbench that exists where imports run; published tables are complete on their own, which is what lets production receive reviewed data as a migration (decision D11).

**New tables**

| Table              | Purpose                                                                                 | Key columns                                                                                                                                                                                                                                                                                             | Keys and indexes                                                                                                               |
|--------------------|-----------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------|
| external_provider  | One row per provider: facts about the service, not about science                        | code, name, base_url, protocol, auth_type, terms_url, attribution_text, license_note                                                                                                                                                                                                                    | PK id; UNIQUE code                                                                                                             |
| external_dataset   | A table, collection or API endpoint at a provider, with its version                     | provider_id, code (e.g. ps), name, version_label, docs_url, update_cadence                                                                                                                                                                                                                              | FK to provider; UNIQUE (provider_id, code)                                                                                     |
| ingestion_run      | One execution of one import: what was asked, what came back, how it ended               | provider_id, dataset_id, trigger_type, status, request_url, request_params (JSON), retrieved_at, raw_response_key, raw_response_sha256, counts (fetched, staged, duplicate, rejected), error_category, error_message, started_at, finished_at                                                           | FKs; INDEX (provider_id, started_at DESC)                                                                                      |
| staged_record      | One candidate record awaiting review                                                    | run_id, dataset_id, record_type, external_record_id, target_topic_id (nullable until matched), content_hash, payload (JSON), validation_status, validation_messages (JSON), review_status, reviewed_by, reviewed_at, review_note, published_at                                                          | FKs; **UNIQUE** (dataset_id, external_record_id, content_hash) makes re-imports idempotent; INDEX (review_status, record_type) |
| staged_measurement | One measured value inside a staged record, with original and normalized forms           | staged_record_id, property_key, original_value, original_unit, normalized_value, normalized_unit, uncertainty_plus, uncertainty_minus, limit_flag, value_kind, reference_label, reference_pub_date, reference_doi, review_decision (add as alternate, add as primary, supersedes an existing row, skip) | FK to staged record; INDEX (staged_record_id)                                                                                  |
| topic_external_ref | Maps a topic to identifiers used by providers, so matching and duplicate detection work | topic_id, provider_id, id_type (e.g. PL_NAME, GAIA_SOURCE_ID), external_id                                                                                                                                                                                                                              | UNIQUE (provider_id, id_type, external_id)                                                                                     |

**Changes to existing tables**

| Table          | Change                                                                                                                                                                                                             | Why                                                                                                                        |
|----------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------|
| source         | source_type (journal article, preprint, dataset, archive record, image credit, agency page), doi (nullable, unique), arxiv_id (nullable, unique); verification_status values become UNVERIFIED, VERIFIED, DISPUTED | Distinguish a paper from a dataset, give Crossref and arXiv something to match, and separate verification from publication |
| media_asset    | provider_id (nullable), external_id (e.g. NASA id), source_url, retrieved_at; UNIQUE (provider_id, external_id)                                                                                                    | Provenance of every imported image, and no duplicate imports                                                               |
| topic_property | Removed in v0.3; replaced by property_definition and topic_measurement                                                                                                                                             | Several references can report the same property, and nothing is overwritten                                                |

**Source versus provider.** A **provider** is a service we call: the NASA Exoplanet Archive, MAST, Crossref. Its facts are operational (URL, protocol, terms, attribution, rate limits). A **source** is a scientific reference that supports a claim: a journal paper, a preprint, a dataset publication, an image credit. Its facts are scholarly (title, publisher, DOI, date). They differ because delivery and authority are different things. The NASA Exoplanet Archive collects parameters as published in the refereed literature, so the archive is the provider while the paper behind a radius value is the source; Crossref is a provider that returns metadata about that paper. When a number has no paper, the dataset itself can be a source of type dataset. The page shows the source; the provenance detail shows "retrieved via provider X on date Y".

**Release 1 detail to note:** reviewed_by is a plain text reviewer name in Release 1 because app_user does not exist until M9. A migration in M9 converts it to a foreign key.

**Deliberately not added**

- A raw-response table. Raw payloads are files (local in development, a private S3 prefix in production) referenced by key and checksum, so large responses stay out of MySQL.

- A units table. Unit conversion is code with tests; the original and normalized units are stored as text on each measurement.

- A separate publication or author table. Papers are source rows; author lists are not modeled until a feature needs them.

- One table per provider. Provider differences end at the adapter; the database sees one normalized shape.

**Indexing and migrations.** Index only what the queries in section 19 use (the table above lists them) and verify with EXPLAIN. All additions are Flyway migrations: new tables first, then additive columns, so a rollback of the application never needs a schema rollback.

## 19. Ingestion and verification workflow

The pipeline turns a provider response into a published record in ten steps, and a human decision sits between staging and publication. Every step writes to a table, so a failed or interrupted run can be understood and safely repeated.

flowchart TD  
T\[Trigger: schedule or manual\] --\> R\[Create ingestion_run\]  
R --\> F\[Fetch via provider adapter\]  
F --\> RAW\[(Save raw response + checksum)\]  
RAW --\> P\[Parse into ProviderRecords\]  
P --\>\|contract changed\| X\[Run FAILED, alert, keep raw file\]  
P --\> V\[Validate fields, ranges, units, license\]  
V --\>\|invalid\| REJ\[Staged as REJECTED with reasons\]  
V --\> N\[Normalize units, keep originals\]  
N --\> D\[Duplicate detection\]  
D --\>\|same hash\| SKIP\[Skip, count as duplicate\]  
D --\> S\[(staged_record + staged_measurement: PENDING)\]  
S --\> RV\[Scientific review\]  
RV --\>\|reject\| REJ2\[REJECTED + note\]  
RV --\>\|approve\| AP\[APPROVED\]  
AP --\> PUB\[Publish in one transaction\]  
PUB --\> DB\[(Published MySQL tables)\]  
DB --\> FE\[API and React frontend\]

| Step                | What happens                                                                                                                                                                                                                                                                                                | If it fails                                                      | Stored in                                                                |
|---------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------|--------------------------------------------------------------------------|
| 1 Trigger           | A cron job or a manual request starts a run                                                                                                                                                                                                                                                                 | Duplicate trigger is harmless (steps 6 and 7 are idempotent)     | ingestion_run (RUNNING)                                                  |
| 2 Fetch             | The adapter calls the provider through the shared executor with timeouts, retry, rate limit and circuit breaker                                                                                                                                                                                             | Unavailable or rate limited: retry with backoff, then run FAILED | raw file + raw_response_sha256, URL, parameters, retrieved_at on the run |
| 3 Parse             | JSON, XML or VOTable becomes provider records; expected columns and API version are checked                                                                                                                                                                                                                 | Contract changed: fail at once, no retry, keep the raw file      | run error_category                                                       |
| 4 Validate          | Required fields present; numeric ranges plausible (for example radius above zero, eccentricity between 0 and 1); a unit whenever there is a value; an identifier, a reference and, for images, a license                                                                                                    | Record staged as REJECTED with messages; warnings stay attached  | staged_record.validation\_\*                                             |
| 5 Normalize         | Values converted to canonical units per property; the original value and unit are always kept; an unknown unit is a rejection, never a guess                                                                                                                                                                | Rejection with reason                                            | staged_measurement                                                       |
| 6 Detect duplicates | Same content hash: skip. Same external record with changed content: the new staged record supersedes the older pending one. A measurement whose hash is already published: marked as already present. Match to a topic through topic_external_ref; unmatched means the reviewer links it or creates a topic | Never creates a second copy                                      | staged_record.content_hash, UNIQUE key                                   |
| 7 Stage             | Candidate rows written as PENDING, one transaction per record, so one bad record does not lose the run                                                                                                                                                                                                      | Run ends PARTIAL with counts                                     | staged_record                                                            |
| 8 Review            | A person compares each staged measurement with what is already published and records a decision per measurement: add as alternate, add as primary (with a note), supersedes an existing row, or skip. Then approves or rejects the record                                                                   | Stays PENDING; nothing is published                              | review_status, reviewed_by, review_note                                  |
| 9 Publish           | In one transaction: find or create the source; insert topic_measurement rows (never update value columns) with original and normalized values, dataset, retrieval time and checksum; apply primary and superseded changes; insert media records and copy image files to the media store                     | Transaction rolls back; record stays APPROVED                    | published tables, published_at                                           |
| 10 Serve            | The normal API reads published tables only; staging data is never exposed                                                                                                                                                                                                                                   | n/a                                                              | n/a                                                                      |

**Preserved for every value** (your list, mapped to where it lives):

| You asked to preserve          | While staged                                         | Once published                                                                    |
|--------------------------------|------------------------------------------------------|-----------------------------------------------------------------------------------|
| Provider                       | ingestion_run.provider_id                            | Through topic_measurement.dataset_id; media_asset.provider_id                     |
| External record ID             | staged_record.external_record_id                     | topic_measurement.external_record_id, media_asset.external_id, topic_external_ref |
| Dataset, table, version        | staged_record.dataset_id                             | topic_measurement.dataset_id, dataset_version, provider_row_date                  |
| Original source URL            | ingestion_run.request_url                            | source.url, media_asset.source_url                                                |
| Retrieval timestamp            | ingestion_run.retrieved_at                           | topic_measurement.retrieved_at, media_asset.retrieved_at                          |
| Publication or reference date  | staged_measurement.reference_pub_date                | source.published_on                                                               |
| Original value and unit        | staged_measurement.original_value, original_unit     | topic_measurement.original_value, original_unit                                   |
| Normalized value and unit      | staged_measurement.normalized_value, normalized_unit | topic_measurement.value_number, unit                                              |
| Measurement uncertainty        | uncertainty_plus, uncertainty_minus, limit_flag      | The same three columns on topic_measurement                                       |
| Measured, derived or estimated | value_kind                                           | topic_measurement.value_kind                                                      |
| Verification status            | staged_record.review_status                          | topic_measurement.verification_status, source.verification_status                 |
| Attribution and licensing      | external_provider.attribution_text, license_note     | The same, plus source.license_note, media_asset.license                           |
| Raw response                   | File plus ingestion_run.raw_response_sha256          | topic_measurement.raw_sha256                                                      |

**Review states.** A staged record goes PENDING → APPROVED → PUBLISHED, or PENDING → REJECTED; a pending record becomes SUPERSEDED if a newer version of the same external record arrives before review. These states describe the staging workbench only. What happens to a value after publication (alternate, primary, superseded, retired) is the measurement lifecycle in section 23.

**Reviewer checklist (Release 1)**

- The value, unit and uncertainty match the cited reference, and the reference is the one shown, not just the archive.

- Measured, derived and estimated values are classified correctly, and the topic and property evidence labels are set by the reviewer, never inferred by code.

- No habitability or life claim is implied. The importer does not compute habitability; a provider's habitable-zone flag, if imported, is stored as a plain property with its reference.

- Images: license and credit present, image kind (observation, scientific visualization, artist impression, hypothetical simulation) chosen by the reviewer, alt text written, and no identifiable person without clearance.

- AI-generated content is never imported or auto-published. If AI-drafted text is introduced later (M11), it enters as a staged draft that needs the same approval.

**How review works in Release 1 (decision D11).** There are no user accounts until M9, so the review tools are deliberately simple: a generated review report (staged value, current published value, reference, flags) and admin endpoints that exist only in local and staging profiles. Production receives approved data as a versioned Flyway data migration generated from approved records and reviewed in a pull request, so production exposes no admin surface until Spring Security arrives in M9.

**What the data migration contains.** Only published tables: source, property_definition, topic_measurement, media_asset, their join rows and topic_external_ref, written as idempotent inserts keyed on natural keys (measurement_hash, DOI, provider plus external id) rather than on auto-increment ids. Staging rows and raw files stay where the import ran. Because a published measurement carries its own dataset, retrieval time and checksum, nothing in production points at a row that is not there.

| Method | Path (non-production profiles)                        | Purpose                                                            |
|--------|-------------------------------------------------------|--------------------------------------------------------------------|
| POST   | /api/v1/admin/ingestion/runs                          | Start a run for a provider and dataset; returns 202 and the run id |
| GET    | /api/v1/admin/ingestion/runs/{id}                     | Run status and counts                                              |
| GET    | /api/v1/admin/staged-records?status=&type=&page=      | Records awaiting review                                            |
| POST   | /api/v1/admin/staged-records/{id}/approve and /reject | Reviewer decision with a note                                      |
| POST   | /api/v1/admin/staged-records/publish                  | Publish all approved records                                       |

## 20. Integration roadmap and revised milestone dependencies

Providers are added in the order a feature needs them, not in the order they are interesting. The TRAPPIST-1e slice (M3) uses only a saved response; the first live integration is M5.

| Milestone | Provider work                                                                                                                                                                                                                     | Why now                                                                                                           | Gate before moving on                                         |
|-----------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------|
| M3        | **API lab (F3.0):** call the Exoplanet Archive TAP once from a test or command-line tool with the JDK HTTP client, inspect the JSON for TRAPPIST-1e's ps rows, save the response as a committed fixture; seed TRAPPIST-1e from it | Teaches HTTP GET, query strings, JSON parsing and error handling early, and gives the slice a deterministic input | Slice runs with the network off                               |
| M5        | **NASA Exoplanet Archive** adapter and controlled import of ps (every reference row for the selected planets); **NASA Images** adapter for discovering and curating visuals; staging, review, publish, measurements panel         | Your Release 1 priorities; exoplanet values and images are the core content                                       | See M5 gate below                                             |
| M10a      | JPL Horizons (and optionally SBDB or close-approach data)                                                                                                                                                                         | Only when a feature needs orbits, for example a trajectory or orbit visualization                                 | Orbit viz shipped with parsing tests on saved Horizons output |
| M10b      | MAST (JWST, Hubble, TESS)                                                                                                                                                                                                         | Links and previews for observations of a topic                                                                    | One topic shows a verified observation link                   |
| M10c      | Gaia Archive TAP                                                                                                                                                                                                                  | Host-star context (distance, brightness)                                                                          | Targeted queries only; reuses TapClient                       |
| M10d      | arXiv and Crossref                                                                                                                                                                                                                | Research metadata to verify and enrich source records                                                             | Rate limits respected; DOI-matched sources marked verified    |

Each M10 item starts with the terms-and-limits check from section 16 and is skipped if no feature needs it. ESO and other ESA archives are not scheduled.

**M5 in detail** (branch names follow your convention; about 4 to 5 weeks in total, a rough guess for a solo developer)

| Card | Branch                               | Objective                                                                                                            | Acceptance (summary)                                                                                                                                                          |
|------|--------------------------------------|----------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| F5.0 | chore/provider-terms-check           | Settle every "to test" item for the two NASA providers with real calls; record limits, attribution and licence notes | A short ADR per provider; external_provider seed rows filled; no adapter code yet                                                                                             |
| F5.1 | feature/integration-foundation       | ProviderHttpExecutor, failure categories, fixtures folder, mock-server tests                                         | Timeout, 429 with Retry-After, 500 and malformed body each produce the documented category; retries use backoff; no real network in tests                                     |
| F5.2 | feature/nasa-exoplanet-adapter       | TapClient and NasaExoplanetArchiveClient for ps                                                                      | Parses the saved fixture into one record per planet and reference; a changed or missing column fails with "contract changed"                                                  |
| F5.3 | feature/ingestion-normalize-validate | Normalizer, unit conversion, limit flags, validation rules                                                           | Original and normalized values both kept; unknown unit rejected; table-driven tests                                                                                           |
| F5.4 | feature/ingestion-staging            | Run, staged record and staged measurement tables; duplicate detection                                                | Re-running the same import creates zero new staged rows; changed content supersedes the pending record                                                                        |
| F5.5 | feature/ingestion-review-publish     | Per-measurement review decisions, review report, publish transaction, data-migration export                          | Only approved records publish; published rows are inserted, never updated; exactly one primary per property; a corrected value supersedes its predecessor; failure rolls back |
| F5.6 | feature/nasa-images-adapter          | NASA Images search and asset adapter; image staging with license, credit, image kind and alt text                    | At least 10 curated images published with provenance; an image without credit and licence cannot be approved                                                                  |
| F5.7 | feature/ingestion-scheduling         | @Scheduled job and @Async trigger with run status                                                                    | Admin trigger returns 202 immediately; a crashed run can be repeated safely; schedule is off by default                                                                       |
| F5.8 | feature/measurements-panel           | GET /topics/{slug}/measurements and the MeasurementsPanel UI                                                         | Count link, "Studies differ" and "Updated" states match section 23; panel is keyboard and screen-reader usable; component tests cover each state                              |

**M5 gate (must be complete before M7):** the six Release 1 exoplanets published from reviewed ps imports, with every reference row kept and exactly one primary per property; at least 10 curated NASA images published; idempotent re-run proven by a test; failure-path tests pass; fixtures committed; admin endpoints verified absent under the production profile; the data-migration export reproduces the published rows in an empty database; terms-and-limits ADRs written for both NASA providers.

**Dependencies.** The milestone dependency diagram and table now live in one place, section 11, so this section and that one cannot drift apart again.

## 21. Integration learning plan

Each concept is taught just before the card that needs it, using the seven-step pattern you asked for: what it is, the problem it solves, how it works inside, where it fits in Exoverse, a worked example, you implementing it, and common mistakes with interview angles. The exercises below are the "you implement it" step, in Java and Spring Boot.

| \#  | Concept                                | Problem it solves in Exoverse                                                                                   | Taught in                                                                 | Your exercise                                                                                                      |
|-----|----------------------------------------|-----------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------|
| 1   | Public APIs                            | Getting authoritative data without scraping web pages                                                           | M3 API lab                                                                | Call the Exoplanet Archive from a test with the JDK HTTP client; print status, headers and body size               |
| 2   | REST versus TAP/ADQL                   | REST asks for resources by URL; TAP sends a SQL-like query to a table service, so we choose columns and filters | M3, M5                                                                    | Express the same "find TRAPPIST-1e" lookup as an ADQL query and as a NASA Images search; compare the two responses |
| 3   | HTTP GET and POST                      | Reads versus requests with a body; long queries and batch requests                                              | M5 F5.2                                                                   | Send one ADQL query by GET and by POST; explain when POST is needed                                                |
| 4   | JSON, XML and VOTable                  | Providers return different formats; the domain must not care                                                    | M3 (JSON), M5 lab (XML on a saved arXiv Atom file), M10c (VOTable)        | Parse three saved fixtures into one ProviderRecord type                                                            |
| 5   | API authentication and keys            | Some services need keys or tokens; keys must never reach the browser or the logs                                | M5 F5.1                                                                   | Add optional key support from configuration and a test proving the key is redacted in logs                         |
| 6   | Rate limits                            | Being blocked or banned; arXiv asks for 1 request per 3 seconds, Crossref publishes per-second limits           | M5 F5.1                                                                   | Build a per-provider limiter and test it with a fake clock                                                         |
| 7   | Pagination                             | Results arrive in pages or are capped; arXiv and the NASA image search are paged                                | M5 F5.6                                                                   | Fetch every page from a mock server and stop correctly on the last one                                             |
| 8   | API timeouts                           | A hung request must not hang a job                                                                              | M5 F5.1                                                                   | Mock a slow server and assert the call fails within its budget                                                     |
| 9   | Retries and exponential backoff        | Transient failures are common; hammering makes them worse                                                       | M5 F5.1                                                                   | Test the backoff schedule with jitter using an injected clock, without sleeping                                    |
| 10  | Caching                                | Avoid repeating identical calls and repeated parsing                                                            | M5 (skip unchanged raw checksum), M10d (in-process cache for DOI lookups) | Skip a run when the response checksum is unchanged; add a TTL cache for lookups                                    |
| 11  | Circuit breakers                       | Stop calling a provider that is failing, then probe for recovery                                                | M5 F5.1                                                                   | Force repeated failures, assert the breaker opens, then half-opens and closes                                      |
| 12  | Scheduled jobs                         | Regular imports without a person starting them                                                                  | M5 F5.7                                                                   | Schedule a dry-run job, switchable by configuration, off by default                                                |
| 13  | Idempotent ingestion                   | Running twice, or after a crash, must not create duplicates                                                     | M5 F5.4                                                                   | Import the same fixture twice and assert zero new staged rows                                                      |
| 14  | Data normalization                     | One canonical unit per property while preserving the original                                                   | M5 F5.3                                                                   | Table-driven unit converter tests, including an unknown-unit rejection                                             |
| 15  | Provenance and scientific verification | Any published number can be traced and justified                                                                | M5 F5.5                                                                   | Write one SQL query from a published value back to the raw file checksum, reference and reviewer                   |

**Related concepts taught along the way:** @Async and thread pools (F5.7), transactions per record versus per run (F5.4, F5.5), and testing against fixtures and mock servers (all of M5).

**Libraries are proposals, decided by short ADRs at M5, so each new tool earns its place:** Spring's HTTP client (RestClient) or the JDK client, Resilience4j for retry, circuit breaker and rate limiting, Jackson for JSON, StAX or a feed library for Atom, WireMock or a mock web server for HTTP tests, Caffeine for in-process caching. Redis is not needed for caching at this scale.

**Kafka.** Event-driven concepts (topics, partitions, offsets, consumer groups) are still taught as a concept lesson with an optional small lab; section 15 explains why multi-provider ingestion alone does not justify it.

## 22. Risks, limitations and cost

The biggest data risks are scientific (mixing up measured and derived values, or implying certainty) and legal (image rights and attribution), not technical. The technical risks are well covered by fixtures, retries and the review gate.

| \#  | Risk                                                            | Evidence or example                                                                                                                                                               | Mitigation                                                                                                                                               |
|-----|-----------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------|
| R1  | A provider changes its format                                   | The Exoplanet Archive retired its older tables in April 2021; JPL APIs carry a version that clients are told to check; DONKI moved to a new host on 30 Sep 2026                   | Contract check on every parse, committed fixtures, raw responses kept, a weekly non-blocking live smoke test                                             |
| R2  | Rate limiting or blocking                                       | arXiv allows one request every three seconds on one connection; Crossref added list-query limits on 21 July 2026; api.nasa.gov blocks a key for an hour when it exceeds its limit | Per-provider limiter, backoff honoring Retry-After, mailto for Crossref, small batches, sequential fetching                                              |
| R3  | A provider is down                                              | Any archive can be unavailable                                                                                                                                                    | Users only read published data, so the site is unaffected; the run fails cleanly and can be repeated                                                     |
| R4  | Licensing and attribution errors                                | NASA insignia is not public domain; identifiable people in images need care; Gaia and arXiv request acknowledgement                                                               | Per-asset license and credit are required to approve an image; attribution page and footer built from external_provider.attribution_text                 |
| R5  | Scientific misrepresentation                                    | A composite table mixes values from different references; derived values can look measured; a habitable-zone flag can be read as habitability                                     | value_kind, per-value reference, reviewer checklist, no computed habitability, evidence labels set by a person                                           |
| R6  | Image misclassified (artist impression shown as an observation) | The official image API documentation describes no image-type or licence field                                                                                                     | Reviewer chooses image_kind; the UI shows the label on every image                                                                                       |
| R7  | Review becomes a bottleneck for one developer                   | 12 providers is a lot of curation                                                                                                                                                 | Only 2 providers in Release 1; six planets and about 10 images to review; a review report instead of an admin UI; M10 items only if a feature needs them |
| R8  | Admin surface exposed in production                             | Review endpoints change published data                                                                                                                                            | Non-production profiles only until M9 (decision D11); a test asserts they are absent in production                                                       |
| R9  | Facts in section 16 marked "not verified" turn out to matter    | Several rate limits, update frequencies and licenses were not found on official pages                                                                                             | Card F5.0 for the two NASA providers, and the same first task in every M10 adapter; results recorded in an ADR and in external_provider                  |
| R10 | Scope creep                                                     | The provider list invites adding more                                                                                                                                             | Gate in section 20: a provider needs a feature, an adapter, fixtures and a license row before it ingests                                                 |
| R11 | Raw files accumulate                                            | Every run stores a response                                                                                                                                                       | Keep raw files for published records; set a retention period for rejected runs at M8                                                                     |

**Added in v0.3**

| \#  | Risk                                       | Evidence or example                                                                                                                 | Mitigation                                                                                                                                                          |
|-----|--------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| R12 | The primary value is a judgement call      | The archive says its default set is not always the most precise; primaries drawn from different papers can be mutually inconsistent | Start from the archive's default set, keep a planet's primaries from one reference where possible, record every override in selection_note, keep alternates visible |
| R13 | Readers misread several values as an error | Non-specialists expect one number                                                                                                   | One value on the card, plain wording ("Studies differ", "Earlier values"), a one-sentence explanation in the panel, usability check on the M0 wireframes            |
| R14 | No stable row identifier in ps             | I did not find a documented row id; a row is identified by planet and reference                                                     | Build external_record_id from planet name plus reference, confirm in F5.0, and rely on measurement_hash for idempotency                                             |
| R15 | AWS problems surface late                  | Deployment is the last MVP milestone                                                                                                | CI builds the images from M2 and the slice runs from a clean Compose in M3; optional early staging deploy (decision D15)                                            |

**Limitations of this design**

- No live provider data for visitors: everything shown was imported and reviewed earlier, so it can lag the archives.

- Data from the archives that is proprietary or under an exclusive-access period is out of scope; we use public data only.

- Horizons output is plain text inside JSON, so its parser is the most fragile of the planned adapters.

- ADQL services limit rows and query time, so we run targeted queries, never bulk downloads.

- English-only content, as in the SRS.

**Cost considerations** (prices and quotas not verified; confirm before relying on them)

| Item                   | Effect                                                                                                                                                                                                                         |
|------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Provider API fees      | I saw no fees on the pages I read for the providers in section 16; Crossref's paid tier (Metadata Plus) exists but is not needed                                                                                               |
| AWS                    | No new services. Raw files and copied images add a small amount of S3 storage. In Release 1 imports run locally or on staging, so production carries no import load; from M9 an import is a short job on the existing instance |
| GitHub Actions         | The optional weekly smoke test uses a few minutes a month; check your plan's included minutes                                                                                                                                  |
| Developer time         | The real cost: M5 is roughly 4 to 5 weeks, and each M10 item roughly 1 to 2 weeks (rough guesses)                                                                                                                              |
| Infrastructure avoided | No Kafka, no Redis, no search cluster, no separate worker service                                                                                                                                                              |

## 23. Scientific data versioning and provenance

A published value is never overwritten. Each property of a topic can hold many measurements, one per reference; exactly one is marked primary and shown first, and corrected or older values stay as history. Two tables replace v0.2's topic_property, and no other table is added.

**Why v0.2 was not enough.** topic_property held one row per property and publishing was an upsert, so a newer paper replaced the older value and the earlier measurement was lost. It also pointed at a staging row for its provenance, and staging rows do not exist in production (decision D11), so the link would have been empty exactly where it matters.

**The model**

| Table               | One row is                                                           | Columns                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
|---------------------|----------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| property_definition | One kind of fact, such as planet radius                              | property_key (unique), label, canonical_unit, value_type (number or text), display_order, description                                                                                                                                                                                                                                                                                                                                                                                                      |
| topic_measurement   | One value of one property of one topic, as reported by one reference | Identity: topic_id, property_id. Value: value_number, value_text, unit, uncertainty_plus, uncertainty_minus, limit_flag (none, upper, lower). As reported: original_value, original_unit. Classification: value_kind, evidence_status. Reference: source_id. Delivery: dataset_id, dataset_version, external_record_id, provider_row_date, retrieved_at, raw_sha256. State: verification_status, publication_status, is_primary, superseded_by_id, selection_note, measurement_hash (unique), published_at |

**How each requirement is met**

| You asked for                               | How                                                                                                                                                                                                                                                                                    |
|---------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Multiple measurements for the same property | Many topic_measurement rows per topic and property                                                                                                                                                                                                                                     |
| Different research references               | Each row has its own source_id; the source row carries title, DOI, arXiv id and type                                                                                                                                                                                                   |
| Dataset and publication versions            | Publication: the source's DOI and published_on; an erratum is its own source. Dataset: dataset_id plus dataset_version (for example a Gaia release name) and provider_row_date (the archive's own row date, rowupdate in the Exoplanet Archive). Our copy: retrieved_at and raw_sha256 |
| Original and normalized values              | original_value and original_unit exactly as received; value_number and unit in the canonical unit from property_definition                                                                                                                                                             |
| Measurement uncertainty                     | uncertainty_plus, uncertainty_minus, and limit_flag for upper or lower limits                                                                                                                                                                                                          |
| Units                                       | Canonical unit per property, original unit per row; an unknown unit is rejected, never guessed                                                                                                                                                                                         |
| Retrieval timestamps                        | retrieved_at on every imported row; empty for hand-entered values, which rely on the source's retrieved_on                                                                                                                                                                             |
| Publication dates                           | source.published_on                                                                                                                                                                                                                                                                    |
| Source attribution                          | source (the paper) and, through dataset_id, the provider's attribution text                                                                                                                                                                                                            |
| Verification and publication status         | verification_status and publication_status on each row (definitions below)                                                                                                                                                                                                             |

**Rules that keep it simple**

1.  **Append only.** A published row's value columns never change. A correction is a new row.

2.  **One primary.** Among the published, non-superseded rows of a topic and property, exactly one has is_primary set. The service enforces it in one transaction; a unique index on a generated column can back it up in MySQL, which we will teach in M3.

3.  **A new reference is an alternate.** A measurement from a different paper is added beside the existing ones. It becomes primary only when a reviewer decides so and writes why in selection_note.

4.  **A corrected value supersedes.** When the same reference changes (an erratum, or the archive updates its row), the new row is inserted and the old row's superseded_by_id points to it. Superseded rows are history.

5.  **A withdrawn value is retired, not deleted.** publication_status becomes RETIRED with a note, for example after a retraction.

6.  **Imports are idempotent.** measurement_hash covers topic, property, reference, original value, unit and uncertainties, so publishing the same record twice changes nothing.

**Choosing the primary value.** The reviewer chooses; code never does. For exoplanets the starting suggestion is the archive's default parameter set (default_flag = 1 in ps), because the archive draws each default set from a single reference to keep it internally consistent. We follow the same idea: a planet's primary values come from one reference where possible, and any override is recorded. The archive itself warns that a default value is not always the most precise one, which is one more reason to keep the alternates visible.

**Two status fields, used the same way everywhere.** v0.1 mixed verification and publication in one list (gap G2). From v0.3 they are separate: verification_status sits on source and topic_measurement; publication_status sits on topic, experience and topic_measurement. A media asset has neither: it is reviewed in staging and is visible once linked to a published topic.

| Field               | Values                         | Meaning                                                                                         |
|---------------------|--------------------------------|-------------------------------------------------------------------------------------------------|
| verification_status | UNVERIFIED, VERIFIED, DISPUTED | Has a person checked this against its reference? DISPUTED marks a value the literature contests |
| publication_status  | DRAFT, PUBLISHED, RETIRED      | Is it visible on the site? Only VERIFIED rows may be PUBLISHED                                  |

stateDiagram-v2  
\[\*\] --\> Staged: imported or hand-entered  
Staged --\> Alternate: reviewer approves  
Staged --\> Rejected: reviewer rejects  
Alternate --\> Primary: reviewer selects, with note  
Primary --\> Alternate: another value selected  
Alternate --\> Superseded: same reference corrected  
Primary --\> Superseded: same reference corrected  
Alternate --\> Retired: withdrawn or retracted  
Primary --\> Retired: withdrawn or retracted

Staged and Rejected live in the staging tables (section 19). Alternate, Primary, Superseded and Retired are topic_measurement rows.

**How the page shows it without confusing anyone.** The topic page stays calm: one value per fact, with its uncertainty, unit, kind and short reference. Everything else is one click away and written in plain words.

| Situation                                             | Key facts card shows                                                           | Detail panel shows                                                                                    |
|-------------------------------------------------------|--------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|
| One measurement                                       | Value, uncertainty, unit, kind (measured, derived, estimated), short reference | The same row, plus "as reported" value and unit, and "retrieved via" provider and date                |
| Several measurements whose uncertainty ranges overlap | The primary value and a quiet text link "3 measurements"                       | All current rows, newest publication first; the primary row labelled "Shown on page"                  |
| Several measurements whose ranges do not overlap      | The primary value, the link, and the words "Studies differ"                    | The same table, with one sentence: different data and methods can give different results              |
| The primary value changed recently                    | The new value and "Updated" with month and year, for 90 days                   | The earlier value under "Earlier values", marked superseded or no longer shown first, with the reason |
| Upper or lower limit                                  | The value with "less than" or "more than" in words                             | The same, with the limit explained                                                                    |
| No value                                              | "Not measured"                                                                 | Nothing to open                                                                                       |
| Disputed or retired                                   | Disputed: the value with the word "Disputed". Retired: not shown               | Retired rows appear only under "Earlier values" with the note                                         |

Display rules:

- Never average measurements, never merge them into a range, and never present a range as if it were one result.

- "Studies differ" is a display hint from a fixed rule (do the stated uncertainty ranges overlap?), not a scientific verdict. If uncertainties are missing the page says nothing rather than guessing.

- Text carries every signal; colour and icons only support it. The panel is a real table, readable by keyboard and screen reader.

- The words "conflict", "wrong" and "outdated" are not used for science values. We say "differ", "earlier" and "updated".

- The 3D experiences read the primary value only, and their caption names its reference.

**API shape.** In GET /topics/{slug}, each key property carries the primary measurement plus measurementCount and agreement (SINGLE, CONSISTENT, DIFFERS, NOT_COMPARABLE). The full list loads on demand from GET /topics/{slug}/measurements?property={key}, which returns current rows and, under history, superseded and retired ones (section 7).

**When it is built.** Both tables are in the first schema migration (M3), with one hand-checked measurement per property for TRAPPIST-1e, so the slice already uses the final model. Multi-reference import from ps, the reviewer's primary choice and the detail panel arrive in M5.

**Deliberately not built:** a generic audit-log or history table, database triggers, bitemporal validity ranges, a separate table for dataset releases, weighted means or any computed "best" value, and versioned topic text. Each can be added later without changing these two tables.

## 24. Consistency review of the whole blueprint

I re-read every section against the others and found 18 inconsistencies; all 18 are fixed in this version. The largest was that v0.2 changed the milestone numbers in some sections and not in others, which produced the M5 versus M9 conflict you noticed.

**Area by area**

| Area                | Checked against                      | Result                                                                                                                                                      |
|---------------------|--------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------|
| System architecture | Modules, deployment, D11             | Fixed: the diagram implied production calls providers; it now shows the import workbench and the reviewed-data path                                         |
| Spring Boot modules | Table ownership, call rules          | Fixed: topics owns the measurement tables; every table has one owning module; ingestion publishes only through public services                              |
| Provider adapters   | Provider matrix                      | Fixed: the Exoplanet Archive adapter targets ps; the alias source is removed; TapClient stays shared with later TAP providers                               |
| MySQL schema        | API, ingestion, production data path | Fixed: measurement model, status fields, staging link removed, table counts corrected                                                                       |
| REST API            | Schema, frontend, security           | Fixed: measurements and providers endpoints added, admin endpoints listed with their profile rule, health path corrected, each endpoint tied to a milestone |
| Ingestion workflow  | Schema                               | Fixed: publishing inserts rows and never updates values; review decision per measurement; migration contents defined                                        |
| Frontend            | API, design plan                     | Fixed: MeasurementsPanel and its states are in the component list, the API and the M0 wireframe scope                                                       |
| GitHub repository   | CI, milestones                       | Fixed: provider-smoke.yml in the tree; GitHub milestones are M0 to M11                                                                                      |
| Docker              | Environments                         | Fixed: where raw responses and media live in each environment is now stated                                                                                 |
| GitHub Actions      | Milestones                           | Fixed: the workflow-per-milestone list; the M3 gate no longer says CI comes later                                                                           |
| AWS deployment      | Data path, cost                      | Fixed: production receives a migration and a media sync; cost notes match                                                                                   |
| Security            | All sections                         | Consistent; summarised below                                                                                                                                |
| Testing             | All sections                         | Consistent: unit, integration (Testcontainers), component (MSW), one e2e journey, fixtures and a mock server for providers, no live provider call in CI     |
| Monitoring          | Ingestion, AWS                       | Fixed: pipeline monitoring added to section 10                                                                                                              |

**The 18 issues**

| \#  | What was inconsistent                                                                                                               | Fix                                                           | Section    |
|-----|-------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------|------------|
| 1   | Sections 11 to 14 still used v0.1 milestone numbers (ingestion as M9, AWS as M7) while sections 3, 5 and 15 to 22 used v0.2 numbers | One roadmap, M0 to M11                                        | 11–14      |
| 2   | v0.2's change table announced decisions D10 to D14 and a consistency review that were never written                                 | Both written now                                              | 14, 24     |
| 3   | "MVP" meant both releases in section 3 and Release 1 elsewhere                                                                      | MVP is Release 1, M0 to M8                                    | 3, 11      |
| 4   | The M5 gate asked for 10 exoplanets; the content plan has 6                                                                         | Gate is the six planned planets                               | 20         |
| 5   | Published values pointed at staging rows that do not exist in production                                                            | Published rows carry their own provenance                     | 6, 18, 23  |
| 6   | Publishing overwrote the previous value                                                                                             | Append-only measurements                                      | 19, 23     |
| 7   | One status list mixed verification and publication                                                                                  | Two fields with fixed values                                  | 2, 6, 23   |
| 8   | Aliases were assumed to come from a TAP alias table                                                                                 | Hand-entered; the lookup service is a separate, optional item | 2, 16      |
| 9   | The adapter and fixtures targeted the composite table, which cannot supply per-reference values                                     | ps everywhere                                                 | 16, 17, 20 |
| 10  | Health endpoint was /health in section 7 and /actuator/health in section 10                                                         | /actuator/health, outside /api/v1                             | 7          |
| 11  | The M3 exit gate said CI arrives later, but M2 precedes M3                                                                          | Reworded                                                      | 11         |
| 12  | M5 was said to depend on M4, and M1 on M0, without a task that requires it                                                          | Dependencies traced from tasks                                | 11         |
| 13  | The dependency diagram existed in two sections                                                                                      | One copy, in section 11                                       | 11, 20     |
| 14  | Migration file names differed between sections 5 and 11                                                                             | Aligned                                                       | 5          |
| 15  | The system diagram showed the production API calling providers, against D11                                                         | Redrawn                                                       | 4          |
| 16  | Four provider claims rested on third-party pages                                                                                    | Replaced with official wording or removed                     | 16, 22     |
| 17  | M5 was sized at 3 to 4 weeks after cards were added                                                                                 | 4 to 5 weeks                                                  | 11, 20, 22 |
| 18  | Section 14 said no external facts had been verified, after section 16 had verified some                                             | Rewritten as a verified and not-verified list                 | 14         |

**Security, in one place**

| Layer            | Control                                                                                                             | From   |
|------------------|---------------------------------------------------------------------------------------------------------------------|--------|
| Browser          | No secrets, no provider calls; from M9, tokens only in HttpOnly cookies                                             | M3, M9 |
| Public API       | Read-only GET endpoints; input validation; one error format with no internal detail; CORS locked to the web origin  | M3     |
| Admin and review | Absent under the production profile, proven by a test; ADMIN role required from M9                                  | M5, M9 |
| Provider calls   | Server-side only; keys from environment or Parameter Store and redacted in logs; timeouts and a response-size cap   | M5     |
| Content          | Nothing published without human review; an image needs credit and licence to be approved                            | M5     |
| Accounts         | BCrypt or Argon2, short-lived JWT with refresh rotation, rate limits on /auth/\* and /ai/\*, negative tests         | M9     |
| Infrastructure   | GitHub OIDC role instead of access keys; ports 80 and 443 only; no public SSH; database reachable only from the app | M8     |
| Repository       | Branch protection, required CI, secret scanning, Dependabot, .env never committed                                   | M1, M2 |

**Nothing was removed.** Items that moved: the 30-topic target (from the M4 gate to the content track), the dependency table (from section 20 to 11), my questions to you (into the Q table in section 14), and the v0.2 change log (to the end of the document). topic_property is replaced, not dropped: every column it had exists in topic_measurement or property_definition.

**Still open after this review**

- Every "not stated" and "to test" item in section 16, settled by card F5.0 and by the first task of each later adapter.

- AWS prices in section 10 are still from memory.

- Decisions D1 to D16 and questions Q1 to Q6 in section 14.

- The SRS and Visual Guide files are unchanged. The SRS needs these amendments once you confirm: the name Exoverse; a reviewed NASA import inside Release 1; measurements instead of single-valued topic properties; the two status fields; slugs in URLs (D6); image_kind on media; the alias table.

## Earlier change log: v0.1 to v0.2

Kept as written in v0.2, for the record. Two of its rows described work that v0.2 did not finish (decisions D10 to D14, and the consistency review); both are complete in v0.3. Its milestone mapping is still correct, and its mention of topic_property is superseded by section 23.

Exoverse is now a multi-source scientific knowledge platform. The browser still talks only to our Spring Boot API; provider data enters MySQL through a reviewed pipeline, never live. Kafka, Redis, OpenSearch and Kubernetes remain out.

| Area         | Change                                                                                                                                                                    | Where          |
|--------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------|
| Providers    | 12 candidate services evaluated against official docs; 2 proposed for Release 1 (NASA Exoplanet Archive TAP, NASA Image and Video Library), the rest later or not planned | 16             |
| Architecture | New integration module (provider adapters) beside ingestion (pipeline); one resilient HTTP layer                                                                          | 4, 5, 15, 17   |
| Database     | 6 new tables, plus new columns on source, media_asset, topic_property; source vs provider explained                                                                       | 6, 18          |
| Workflow     | Fetch, parse, validate, normalize, deduplicate, stage, review, publish                                                                                                    | 19             |
| Roadmap      | New milestone M5 (data integration); later milestones renumbered                                                                                                          | 11, 12, 13, 20 |
| Decisions    | D10–D14 added                                                                                                                                                             | 14             |
| Review       | Consistency check of the whole document, including a v0.1 error found and fixed                                                                                           | 23             |

**Milestone renumbering** (you asked that ingestion not move silently, so this is the full reconciliation):

| v0.1 milestone                                | v0.2 milestone                                                                                                                         | Release |
|-----------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------|---------|
| M0–M3                                         | M0–M3, unchanged                                                                                                                       | 1       |
| M4 Explore, search, graph, 30 topics          | M4 Explore, search, graph on a small seed (about 10 topics); content batches move to a content track that must reach 30 topics by M7   | 1       |
| none                                          | **M5 Scientific data integration**: provider framework, NASA Exoplanet Archive import, NASA Images curation, staged review and publish | 1       |
| M5 3D experiences                             | M6                                                                                                                                     | 1       |
| M6 Polish, accessibility, performance         | M7                                                                                                                                     | 1       |
| M7 AWS staging and production (public launch) | M8                                                                                                                                     | 1       |
| M8 Accounts                                   | M9                                                                                                                                     | 2       |
| M9 Ingestion, then AI                         | Split: M10 extended providers (JPL, MAST, Gaia, arXiv, Crossref), M11 grounded AI guide                                                | 2       |

**Change to your documents:** the SRS v1.0 roadmap puts data ingestion after accounts (its step 6). Following your v0.2 brief, a controlled NASA import now ships in Release 1. SRS FR-12 is unchanged; the SRS file itself has not been edited and should be amended once you confirm decision D10.
