# Exoverse

Cinematic space-exploration platform ("Worlds beyond our own"). Solo portfolio and learning project.

## Stack (do not change without asking)
- Backend: Java 21, Spring Boot modular monolith (the primary product backend), Maven (use the `mvnw` wrapper), Spring Data JPA, MySQL, Flyway.
- Frontend: React, TypeScript, Vite, Tailwind CSS, React Router. Three.js (React Three Fiber) and GSAP only when a milestone needs them.
- Infrastructure: Docker Compose locally, GitHub Actions for CI, AWS later (M8).
- Python for offline ML (in the separate `exoverse-ml` repository) and, from M13, the internal AI service. Offline ML work starts alongside the Java learning track. Never put ML notebooks, datasets or model files in this repo.
- Kafka, Redis, OpenSearch and Kubernetes are not currently planned. Introduce any of them only if a real requirement justifies it. No microservices.

## Source of truth
The authoritative documents are in `docs/` as Markdown files. Use these exact filenames:
- `docs/Exoverse — Software Requirements Specification.md` (SRS v2.0, the requirements)
- `docs/Exoverse — Technical Blueprint.md` (Technical Blueprint v0.4, the architecture and the milestone plan in section 7)
- `docs/Exoverse — Technical Blueprint v0.3.md` (Technical Blueprint v0.3, the base blueprint that v0.4 extends)
- `docs/Exoverse — Homepage Visual Breakdown.md` (Homepage Visual Breakdown v0.2)
- `docs/Exoverse — Visual Requirements & Design Guide.md` (Visual Requirements & Design Guide v2.0)
- `docs/Exoverse — Scope Alignment ML, AI Assistant and Roadmap.md` (Scope Alignment v0.1, working draft — not an approved strategy)
- `docs/EXOVERSE_PERFORMANCE_AND_SCALABILITY.md` (Performance and Scalability Architecture — engineering guidance for current and future milestones; distinguishes current baseline from target M8+ infrastructure and proposed targets)
- `docs/Exoverse — Visual and Interaction Specification.md` (Visual and Interaction Specification v0.3, the central reference for M6 and M7 visual and interaction work: portal and observatory, motion, sound, classification and media model; its owner review is pending). Items it marks [Proposed], [Provisional] or [Open] are not approved. It does not override the SRS or the Technical Blueprints: they govern scope and architecture. If it conflicts with them, STOP and ask me.
- Blueprint v0.4 is delta-style, and both versions are in `docs/`. Read them together: v0.3 is the base, v0.4 supersedes or amends only the sections it marks as changed, and sections v0.4 marks "Unchanged" follow v0.3. v0.4 does not pull Release 2 (M9 to M18) work into earlier milestones. If the two conflict or a detail is missing from both, STOP and ask me. Do not invent missing requirements or architecture.
- If code and docs disagree, stop and tell me. Do not invent scope.
- ML scope is exactly three Labs (Exoplanet Finder, Mars Rover Terrain Segmentation, Spacecraft Anomaly Detection) plus the AI Astronomy Research Assistant. Nothing else.
- Flyway is for schema migrations only. ML prediction batches use a dedicated reviewed importer (M12).

## Repository layout
`frontend/`, `backend/`, `infrastructure/`, `docs/`, `.github/workflows/`.

## Working rules
- Plan first: outline the files, approach and tests, then WAIT for my approval before writing or changing any code.
- Work on one milestone at a time, as numbered in Blueprint section 7. Release 1 is M0 to M8.
- If you find a conflict with the docs, existing code, technical debt, or a better approach, stop and raise it before continuing.
- Teach as you go: explain each new technology briefly when it is introduced. This is a learning project.
- No overengineering. Build the smallest thing that meets the milestone's exit check.
- Include tests with the code. Use JUnit 5 and Mockito for the backend.
- Commit in small steps with clear messages. Never commit secrets, `.env` files, or large data or model files.

## Performance and scalability
- Consult `docs/EXOVERSE_PERFORMANCE_AND_SCALABILITY.md` when implementing:
  - Backend APIs
  - Database queries
  - Frontend components
  - Search and pagination
  - Image and media delivery
  - 3D rendering
  - Caching
  - AWS infrastructure
  - Monitoring and load testing
- Follow its milestone alignment (M3 schema/API efficiency, M4 search/pagination/relationships, M5 ingestion, M6 3D optimization, M7 frontend performance/accessibility, M8 AWS/CDN/media/monitoring/load testing). Do not pull future-milestone infrastructure (such as Redis, S3, CloudFront, load balancing, or distributed caching) into earlier milestones without measured justification.

## Code Quality and Performance Standards
- Remove genuinely unused and duplicate code, but only after checking references, including framework conventions, dependency injection, reflection and runtime registration.
- Avoid unnecessary functions, function calls, database queries and API requests. Fetch only what is currently needed and reuse results when safe.
- Avoid redundant React renders, effects, state updates and calculations.
- Prefer simple, readable, maintainable implementations. Reuse existing utilities; avoid unnecessary dependencies, layers and abstractions.
- Never weaken validation, security, scientific provenance or error handling for performance.
- Run the relevant tests and builds after code changes, and inspect the diff for accidental behaviour changes.
- Optimize based on evidence (measurement), not assumptions. Use caching or memoization only when justified and with correct invalidation.
- Do not perform unrelated cleanup during documentation-only tasks.

## Scientific honesty (a product rule, not just a feature)
- Keep these separate everywhere: the evidence label (Observed, Established, Theoretical, Hypothesis, Speculative), the research status ("Under investigation"), the visual class, which describes a picture (observed, scientific visualization, illustrative visualization, artist's impression; "Hypothetical" is a qualifier, not a class), and the value kind (measured, derived, estimated, theoretical, model-predicted). The V1 schema still stores the three-value `image_class`; the four classes and the `visual_class` column arrive with the reviewed M6 migration.
- Classifications come from the backend. The frontend never decides or infers them.
  - **Temporary exception (VIS-C13, approved 28 December 2026):** until the M6 migration supplies `scene_class` and `scene_caption`, the visual class of the Planet Viewer, of the astronaut and of the homepage's opening drawing is written in the frontend. It covers nothing else: every other classification still comes from the backend. Backend-owned classification remains the long-term direction, and M6 removes this exception.
- Every published number needs a source, a unit and a stored uncertainty where one exists.
- AI-generated or model-predicted content is always marked and never trusted automatically.
