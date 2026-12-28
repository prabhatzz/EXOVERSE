# Exoverse Performance and Scalability Architecture

**Status:** Engineering guidance for current and future milestones  
**Applies to:** React frontend, Spring Boot public backend, MySQL data layer, scientific media, 3D experiences, and future ingestion / ML capabilities  
**Architecture baseline:** Modular monolith; Java 21 / Spring Boot; MySQL 8.4; Flyway; React frontend; Docker-based local development  
**Production milestone:** M8 AWS launch  

---

## 1. Purpose

Exoverse is expected to grow in topic count, scientific measurements, references, imagery, 3D assets, interactive experiences, and concurrent visitors. Performance must therefore be designed into each milestone rather than added after the site becomes slow.

This document sets the performance principles and target deployment direction for future Exoverse work. It distinguishes:

- **Current architecture:** components already selected or implemented.
- **Target architecture:** recommended production direction for M8 and later.
- **Proposed targets:** measurable goals that must be validated with representative load and device tests. They are not claims about current capacity.

The initial concurrency requirement is to serve at least **20 concurrent active users smoothly**. The project should also test at 50 users and stress-test at 100 users. Actual capacity depends on workload, hosting size, query shape, media sizes, network conditions, and client devices; it must be measured rather than assumed.

## 2. Architecture principles

1. **Keep the public backend a modular monolith.** Spring Boot is the single public backend and owns public API contracts, domain rules, and database access. Organize code into modules with clear boundaries. Do not introduce microservices solely in anticipation of traffic.
2. **Keep the backend stateless.** Public API requests should not depend on process-local user sessions or mutable in-memory state. This allows multiple backend instances to serve requests behind a load balancer when measurements justify scaling out.
3. **Separate content data from large media.** MySQL stores topic metadata, measurements, references, relationships, and media metadata. Large image, video, and 3D binaries belong in object storage, not database rows or API response bodies.
4. **Deliver media through a CDN.** Use a CDN in front of object storage for production media and versioned frontend assets. The CDN should serve cacheable assets close to visitors and reduce origin requests.
5. **Load only what the user needs.** Topic pages return bounded, relevant data. Search and collection endpoints paginate. Large datasets, media, and 3D models load on demand.
6. **Optimize measured bottlenecks.** Add indexes, caches, replicas, or more application instances only in response to query plans, metrics, and load tests. Avoid speculative infrastructure.
7. **Keep ingestion off the interactive read path.** External data retrieval, validation, and publication are asynchronous/reviewed workflows in the future ingestion milestone. A public topic request must not synchronously call NASA or another scientific provider.
8. **Preserve scientific integrity while optimizing.** Caches and projections must never mix draft, retired, superseded, unverified, or otherwise unpublished information into public responses.

## 3. Current and target system shape

### 3.1 Current baseline

The selected application architecture is:

```text
React browser application
          |
          | HTTPS / JSON API
          v
Spring Boot public backend (Java 21, modular monolith)
          |
          | Spring Data / JPA / JDBC
          v
MySQL 8.4
          ^
          |
       Flyway migrations
```

Docker Compose provides the local development environment. The M3 backend is being built as a single Spring Boot application. The current topic API and V1 schema are foundations, not proof of production load capacity.

### 3.2 Recommended M8 production direction

```text
                         Visitors
                            |
                    DNS / HTTPS entry
                            |
                  CDN (static + media)
                     /            \
        React application        Object storage
        versioned assets         images / video / 3D
                     \
                      \
                 API load balancer
                         |
             +-----------+-----------+
             |                       |
       Spring Boot instance A  Spring Boot instance B
             |                       |
             +-----------+-----------+
                         |
                Managed MySQL service
                 (for example RDS)
```

This is a target direction, not a claim that the load balancer, multiple backend instances, CDN, object storage, or managed database are already deployed. Exact AWS services, sizes, network topology, and availability configuration must be finalized in the M8 deployment design and validated against cost and operational needs.

Python remains a specialized future ML/AI layer. It does not replace Spring Boot as the single public backend.

## 4. Frontend delivery and rendering

### 4.1 Initial page load

- Render the page shell, topic identity, and essential scientific facts before initializing expensive visual experiences.
- Split JavaScript by route and feature. Do not put the 3D viewer, charting libraries, or ML visualization code in the initial bundle unless the page immediately needs them.
- Lazy-load below-the-fold images and non-critical components.
- Reserve image and media dimensions to prevent layout shifts.
- Use responsive image variants (for example AVIF/WebP where supported, with suitable fallbacks) and serve dimensions appropriate to the rendered slot.
- Avoid rendering large result sets in the DOM. Paginate, virtualize long lists, and use bounded collections.
- Keep animation interruptible, avoid unnecessary continuous rendering, and respect reduced-motion preferences.

### 4.2 3D experiences

- Load the viewer code only on routes or sections that need it.
- Show a lightweight poster/preview and meaningful loading state before fetching a model.
- Fetch models, textures and other scene assets only after the visitor explicitly enters the experience. Approaching the viewport never triggers an asset download, and 3D assets are never downloaded as a side effect of opening a normal topic page. *(Amended 14 December 2026, decision VIS-C2. This replaces "when the viewer is opened or approaches the viewport".)*
- Use compressed, appropriately sized assets and level-of-detail variants where justified by measured device performance.
- Avoid blocking the main thread with expensive parsing or computation. Use workers for suitable CPU-heavy tasks when supported by the library and browser APIs.
- Pause or reduce rendering when the viewer is off-screen or the tab is hidden. Respect device capability and provide a static/2D fallback.
- Establish a supported device/browser test matrix in the 3D milestone. Do not promise a universal frame rate before testing representative low-, mid-, and high-tier devices.

**Additions, 12 December 2026 (`Exoverse — Visual and Interaction Specification.md`, section 12):**
- **Loading on Enter:** with the portal model, 3D code and assets load when the visitor enters the observatory. Prefetching the viewer *code* (never models, textures, audio, a canvas or a WebGL context) as the portal approaches the viewport is allowed only where measurement shows a clear benefit, and never under Save-Data.
- **Rendering on demand:** when nothing changes, render no frames, rather than running a continuous loop while idle.
- **Before entry:** no WebGL context, no 3D assets, no audio files and no audio context. Audio loads only after explicit consent (M7).
- **Loading progress:** reported from real bytes received against a build-time asset list, never from an invented percentage.
- **WebGPU:** never assume it. WebGL2 with a static fallback is the baseline.
- **Provisional measurements, on real devices and GPUs:** initial page weight, bytes before observatory entry, first-scene download size, scene loading time, frame time, idle frames, memory after repeated entry and exit, mobile behaviour and context-loss recovery. Headless or software-rendered measurements are not benchmarks.

**Additions, 14 December 2026 (`Exoverse — Visual and Interaction Specification.md`, section 2.4):**
- **No 3D asset before Enter (VIS-C2):** no model, texture or other large scene asset is loaded before the visitor explicitly enters the experience. Only the viewer code may be prefetched, as described above. Lazy loading and honest byte-based progress are unchanged.
- **Input listeners (VIS-C1):** the only document-level input listener is Escape, while the observatory is open. Page-visibility events are lifecycle events, not input listeners. They pause rendering and stop or suspend sound when the page becomes hidden, and resuming follows the approved audio and visibility rules.

**Additions, 14 December 2026, second update (`Exoverse — Visual and Interaction Specification.md`, section 2.5):**
- **Companion assets (VIS-C5):** outside the observatory the astronaut companion is pre-rendered images, served responsively like other images (AVIF with a WebP fallback, several widths) and lazy-loaded below the fold. Inside the observatory any companion asset (image, skeletal or 3D) loads only after Enter, is counted in honest progress, and stays within the scene's quality tiers. No companion asset is in Git. A continuously animated 3D companion is not required, and none runs outside the observatory.
- **Spatial transitions (VIS-C6):** transitions beyond the homepage move at most two layers (VIS-D12), preferably by animating only transform and opacity *(proposed technique, to be confirmed by measurement)*. They run no canvas and load no 3D asset outside the observatory, stop under reduced motion and Pause motion, and add no dependency. Budgets stay provisional until measured.

### 4.3 Frontend performance budgets

Use the Core Web Vitals as the user-experience baseline, measured at the 75th percentile and segmented by mobile and desktop:

| Metric | Proposed good target | Meaning |
|---|---:|---|
| Largest Contentful Paint (LCP) | <= 2.5 seconds | Main content appears quickly |
| Interaction to Next Paint (INP) | <= 200 milliseconds | Interactions respond promptly |
| Cumulative Layout Shift (CLS) | <= 0.1 | Content remains visually stable |

These targets apply to representative page loads and should be evaluated with field data when available. A separately loaded interactive 3D experience also needs its own device-specific performance tests.

*(Added 28 December 2026, owner decision VIS-C19.)* Limits for what the frontend ships, as uncompressed file sizes in the production build (1 KB = 1,000 bytes): 400 KB for all images together, 450 KB for the main script and 1,000 KB for the 3D scene.

## 5. API and backend performance

- Keep responses purpose-built and bounded. Do not serialize JPA entities or return unbounded related records.
- Paginate search, topic collections, timelines, and any endpoint that can grow with the dataset. Enforce maximum page sizes.
- Return only fields needed by the current experience. Add dedicated projections/DTOs for heavier list or summary views rather than returning full detail payloads everywhere.
- Avoid N+1 database access. Use explicit fetch plans/projections and test query counts for important read paths.
- Set request, database, and outbound-provider timeouts. Future provider integrations must not hold public page requests open while waiting on a third party.
- Retry only operations that are safe to retry, with bounded attempts and backoff. Public GET requests are generally suitable; writes and ingestion operations require idempotency rules.
- Bound application thread pools and database connection pools. Pool sizing must account for the database's total connection budget and the number of backend instances; do not give every instance an unbounded or oversized pool.
- Keep public read operations stateless. Do not rely on sticky sessions for horizontal scaling.
- Apply rate limiting and abuse protection at the edge/API boundary when traffic patterns and product requirements justify it.

## 6. MySQL data access

- Use indexes that match real filters, joins, sort orders, and pagination patterns. Do not add an index to every column: indexes consume storage and add write cost.
- Inspect important queries with `EXPLAIN` and, where safe and representative, `EXPLAIN ANALYZE` against realistic data volumes.
- Keep queries selective and avoid fetching large text or metadata columns when a list view does not need them.
- Use stable ordering for paginated results. For deep pagination on large collections, evaluate keyset pagination rather than large offsets.
- Test with realistic row counts and distributions. A query that is fast against a four-topic seed database may become slow at production scale.
- Keep Flyway as the schema migration authority. Do not edit applied migrations; add forward migrations and verify them against a production-like dataset before release.
- Preserve `ddl-auto: validate`; schema changes remain explicit and reviewable through Flyway.
- Monitor query latency, slow queries, lock waits, buffer/cache behavior, connection count, CPU, memory, and storage I/O before choosing database scaling changes.

## 7. Media storage and CDN

- Store large binaries in object storage (recommended AWS direction: S3) and serve them through a CDN (recommended AWS direction: CloudFront) in production.
- Store media metadata and stable storage keys/URLs in MySQL; do not store large binary files in topic JSON responses.
- Use immutable/versioned asset URLs for content that changes infrequently. This enables long-lived cache headers without serving stale replacements.
- Define different cache policies for immutable assets, mutable metadata, and API responses. Never apply a long public cache lifetime to draft or personalized content.
- Keep storage origins private where the chosen cloud architecture supports it; grant the CDN only the access it needs.
- Generate thumbnail, preview, and responsive image variants during the media pipeline rather than resizing large originals on every visitor request.
- Track asset size and media type. Establish maximum upload sizes and validation rules before enabling content uploads.

## 8. Caching strategy

Caching is introduced incrementally and must have explicit invalidation rules.

| Layer | Initial responsibility | Guidance |
|---|---|---|
| Browser cache | Versioned frontend assets and suitable public media | Use content-hashed/versioned asset names and correct cache headers |
| CDN cache | Frontend assets, images, video, 3D models, and carefully selected public responses | Prefer high cache-hit ratios for immutable assets; define API cache keys and invalidation deliberately |
| Backend in-process cache | Frequently requested, public, relatively stable topic data | A bounded cache such as Caffeine may be appropriate for a single instance; configure TTL, maximum size, and eviction |
| Shared cache | Cross-instance cache coherence when multiple backend instances need it | Introduce Redis only when metrics show a need for shared caching or shared ephemeral state |

Rules:

- Cache only data that is safe to share among the same audience. Do not put personalized/account data in a public cache.
- Cache keys must include the relevant resource identity and representation/version. Include locale or query dimensions if they change the response.
- Published-content changes must invalidate or version affected entries. Avoid indefinite caches for mutable topic data.
- Do not cache DRAFT or RETIRED topic responses as public content.
- Define cache behavior for errors and missing topics; do not accidentally cache transient server failures.
- Record cache hit/miss/eviction metrics. A cache is not considered successful merely because it exists; it should reduce origin load or latency without serving stale or incorrect scientific content.

Do not add Redis or a distributed cache during early milestones without measured justification.

## 9. Ingestion and specialized computation

- External providers, NASA retrieval, validation, deduplication, and publication belong to the planned integration/ingestion milestones, not the public topic read path.
- Ingestion should run as background or scheduled work with bounded concurrency, retry policy, idempotency, auditability, and explicit review/publication gates.
- A provider outage must not prevent visitors from reading already published data.
- Large imports must be chunked/batched and must not monopolize the database connection pool used by public reads.
- Future Python ML/AI workloads should be isolated from the synchronous Spring Boot request path. Expensive training, inference batches, and model processing should run asynchronously or behind separately sized compute resources where appropriate.
- Public APIs should expose stored, reviewed results rather than triggering expensive model jobs during page rendering.

## 10. Observability and operations

Measure before scaling. At minimum, monitor:

**Backend:** request count, request rate, p50/p95/p99 latency, error rate, active requests, JVM heap, garbage collection, CPU, thread pools, and application instance health.

**Database:** active/idle connections, pool wait time, query latency, slow queries, locks, CPU, memory, and storage I/O.

**Cache/CDN:** hit ratio, miss ratio, origin requests, bytes transferred, eviction rate, and stale-content incidents.

**Frontend:** Core Web Vitals (LCP, INP, CLS), JavaScript errors, route load time, asset size, and 3D viewer load/interaction metrics.

Use Spring Boot Actuator and Micrometer as the application instrumentation foundation. Protect operational endpoints; expose only the required health and metrics surfaces to authorized monitoring systems. Do not expose environment details, credentials, or sensitive diagnostics publicly.

Every performance investigation should correlate a slow user experience with request traces/logs, backend timings, database timings, and asset/CDN behavior.

## 11. Load testing and acceptance

A concurrency number alone is not a complete load profile. Define realistic journeys and measure throughput, latency, and errors together.

### Proposed test stages

| Stage | Concurrent active users | Purpose |
|---|---:|---|
| Baseline | 1–5 | Establish per-endpoint and page baselines |
| Initial acceptance | 20 | Validate the initial concurrency requirement |
| Growth test | 50 | Check headroom and identify saturation |
| Stress test | 100 | Discover limits and failure behavior; not necessarily an SLO |
| Soak test | 20–50 over an extended period | Detect leaks, pool exhaustion, cache growth, and slow degradation |

### Representative workload

Include a realistic mix of:

- Opening published topic pages.
- Searching and paging through results.
- Loading topic relationships and discovery timelines.
- Loading thumbnails and full-size media.
- Opening a 3D experience and fetching its model assets.
- Repeated visits to popular topics (warm-cache scenario).
- First visits to less common topics (cold-cache scenario).

Run tests against production-like infrastructure and realistic data volumes. Include mobile network/device scenarios for frontend testing.

### Acceptance reporting

For each test, report:

- Concurrent users and request rate (requests per second).
- p50, p95, and p99 API latency by endpoint.
- Error and timeout rates.
- Database CPU, query latency, and connection pool behavior.
- Backend CPU, memory, GC, and thread utilization.
- CDN/cache hit ratio and origin traffic.
- Frontend Core Web Vitals and 3D experience behavior on the test device matrix.

The initial 20-user requirement is accepted only after a representative test shows stable responses, no sustained resource saturation, and error/latency results within agreed release thresholds. Set exact API latency and error-rate SLOs after the first production-like baseline; do not claim capacity based only on a successful unit/integration test run.

## 12. Milestone application

| Milestone | Performance and scalability responsibilities |
|---|---|
| M3 | Efficient read API, bounded DTOs, indexed lookup paths, no N+1 queries, migration and repository tests |
| M4 | Search indexes, pagination, relationship query plans, and realistic dataset tests |
| M5 | Staged/asynchronous ingestion, provider timeouts, bounded batches, idempotency, and protection of public read capacity |
| M6 | Lazy-loaded 3D viewer, optimized/compressed assets, preview/fallback states, device testing; portal loading on Enter, rendering on demand, honest byte-based progress, the measurements in section 4.2 |
| M7 | Frontend bundle and rendering optimization, accessibility, responsive media, Core Web Vitals measurement; two-layer homepage parallax; audio loaded only after consent |
| M8 | Production CDN/object storage, load-balanced deployment as justified, monitoring, backups, operational alerts, and 20/50/100-user load tests |
| Later | Shared caching, read scaling, database replicas, or service extraction only when observability demonstrates a need |

## 13. Technology choices: what is and is not decided

### Already selected in the project architecture

- React frontend.
- Java 21 and Spring Boot as the single public backend.
- Modular monolith organization.
- MySQL 8.4 as the relational database.
- Flyway for schema migrations.
- Docker Compose for local development.
- Python as a future specialized ML/AI layer, not the public backend.

### Recommended direction; implementation/configuration remains future work

- Object storage for large media (S3 is the natural AWS option for the planned M8 deployment).
- CDN for frontend assets and media (CloudFront is the natural AWS option).
- A load balancer and multiple stateless Spring Boot instances when load tests justify them.
- Managed MySQL hosting for production (for example Amazon RDS), with sizing and availability options decided in M8.
- Caffeine for bounded single-instance caching if measurements justify it; Redis only when a shared cache is needed.
- A repeatable load-testing tool and environment selected before M8 performance acceptance.

No new infrastructure or dependency should be introduced solely because it appears in this guidance. Each addition must have a milestone, owner, operational plan, cost estimate, and measurable reason.

## 14. Definition of done for performance-sensitive features

A feature that can materially affect page speed, API latency, database load, or media delivery is not complete until:

1. Its data retrieval is bounded and its pagination/maximum size is defined where needed.
2. Database queries have suitable tests and no avoidable N+1 behavior.
3. Large assets are lazy-loaded and are not embedded in JSON responses.
4. Loading, error, empty, and fallback states are implemented.
5. Cacheability and invalidation behavior are documented if caching is used.
6. Metrics or a reproducible measurement exist for its important performance path.
7. It preserves publication, evidence, verification, and provenance rules.
8. It has been checked on representative viewport/device conditions where rendering is involved.

---

## References

- Google web.dev, Core Web Vitals and good thresholds: https://web.dev/articles/vitals
- Google web.dev, methodology for Core Web Vitals thresholds: https://web.dev/articles/defining-core-web-vitals-thresholds
- MDN, lazy loading: https://developer.mozilla.org/en-US/docs/Web/Performance/Guides/Lazy_loading
- AWS, CloudFront caching and origin load reduction: https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/ConfiguringCaching.html
- Spring Boot, caching providers and configuration: https://docs.spring.io/spring-boot/reference/io/caching.html
- Spring Boot, Actuator and Micrometer metrics: https://docs.spring.io/spring-boot/reference/actuator/metrics.html
- MySQL 8.4, indexes and index trade-offs: https://dev.mysql.com/doc/refman/8.4/en/optimization-indexes.html
- MySQL 8.4, EXPLAIN and query-plan analysis: https://dev.mysql.com/doc/refman/8.4/en/explain.html
