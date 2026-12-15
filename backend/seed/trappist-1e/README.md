# TRAPPIST-1e seed bundle

This folder is where the **reviewed, version-controlled seed bundle** for TRAPPIST-1e will live. It is data for the first scientific slice (topics, sources, property definitions and measurements). It is **not** a Flyway migration: Flyway stays for schema changes only, and this bundle is never applied automatically.

## Status: intentionally empty

`bundle.json` and `measurements.json` are **absent on purpose**. No record may enter the bundle until it has passed the gates in `docs/TRAPPIST-1e_V2_SEED_READINESS.md` section 5.1 (scientific checks, owner-approved selection, approved topic metadata, owner-decided statuses). A record that fails a gate is left out. It is **not** inserted as a draft. Nothing in this folder is approved data.

The loader and its tests exist and are exercised only with a clearly synthetic bundle (`SeedTestBundles` in the test sources).

Before a topic enters any bundle, it passes the M4 content curation checklist (`docs/M4_CONTENT_CURATION_CHECKLIST.md`), which separates what this tooling enforces from what the owner reviews.

## What the loader guarantees

- **Dry run by default.** Without `--apply` it validates the bundle and compares it with the database on a read-only connection. It writes nothing.
- **One transaction.** `--apply` inserts everything in one transaction under a named lock, runs the source-verification rules (`SeedInvariantRules`) and the primary-selection check on the uncommitted state, and commits only if all hold. Any error rolls everything back.
- **A lock per database.** MySQL named locks are server-wide, so the lock name carries the target database's identity (`exoverse_seed:<readable part>:<hash>`, always within MySQL's 64-character limit). Two runs against the same database cannot overlap; runs against different databases on one server do not block each other.
- **Checked before the database is touched.** The bundle is validated (including column lengths, decimal precision and case or accent collisions that MySQL's collation treats as duplicates), and every `fixture`-origin row is checked against the committed fixture itself. A failure in either rejects the run with no database access at all.
- **Idempotent and append-only.** Rows are found by natural key (slug, property key, DOI or arXiv id, `measurement_hash`). A missing row is inserted, an identical row is skipped, and a row that exists with **different** content aborts the run. The loader never updates or deletes a row.
- **Nothing implicit.** No default is applied to any reviewer-set field, nothing becomes VERIFIED because of a DOI or a fixture entry, and the loader never promotes a status. Draft and retired records are rejected.
- **Never at startup.** The loader is plain classes with its own `main`. The application does not reference it, and Spring does not scan it.

## Files

| File | Content |
| --- | --- |
| `bundle.json` | `bundleVersion`, `categories`, `properties`, `sources`, `topics` (with `aliases`, `sourceIdentities`, `events`) |
| `measurements.json` | the same `bundleVersion`, and `measurements` |

Rules for the format (the reader rejects anything else):

- An **unknown field is an error**, and so is a **duplicate JSON key** (Jackson would otherwise keep the last one silently). There is no field for an external record id, a dataset id, media or relationships.
- `displayOrder` (categories and properties) and, for properties, `minInclusive`, `maxInclusive` and `noPrimary` **must be written explicitly**; nothing defaults.
- Every topic, source and measurement has an `approval` (`reference` to the selection document, `date`).
- Every topic lists at least one source in `sourceIdentities`, and each listed source is `VERIFIED`; an empty list is an error.
- **Decimals are JSON strings** (exact digits). A blank string is an error, and `null` means absent.
- Sources are referred to by identity (`doi:10.…`, `arxiv:…` or `url:…`), topics by slug, properties by key. No database id appears.
- Each property declares `valueZeroPolicy` and `uncertaintyZeroPolicy` (`INVALID` or `ALLOWED`), an optional `min`/`max` range, and `noPrimary`. These are owner-approved validity rules; zero is never rejected as a blanket rule.
- Each measurement carries `expectedHash` (checked against the recomputed `MeasurementHash`) and an `origin`:
  - `fixture`: `fixtureFile` (a plain `.json` name in the fixture directory), `record` (the reference's `refstr` token in the record's `pl_refname`) and `field` (the archive column). The loader checks, against the committed fixture, its SHA-256 (against its metadata file and the row's `rawSha256`), the retrieval time, that exactly one record carries that reference, and that the row's value, uncertainties (the archive's lower error is negative; the bundle stores its magnitude) and limit flag (`<field>lim`: 1 upper, -1 lower, 0 none) match. The fixture has no unit column, so units and which paper a reference stands for remain reviewed statements.
  - `paper`: the `location` in the paper and the `reason` it differs from the archive. It names no fixture.
- A measurement in a unit other than the property's canonical unit needs an approved `conversion` and must keep `originalValue` and `originalUnit`.

## Running it

Run from the `backend/` directory. The connection comes from environment variables, with **no defaults**, so a run can never target a database nobody named. The password is never printed.

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/exoverse"
$env:DB_USERNAME = "<user>"
$env:DB_PASSWORD = "<password>"
```

1. Dry run (writes nothing):

```powershell
./mvnw -q spring-boot:run "-Dspring-boot.run.main-class=com.exoverse.seed.SeedMain" "-Dspring-boot.run.arguments=--bundle seed/trappist-1e"
```

2. Apply, only after the dry-run report is reviewed:

```powershell
./mvnw -q spring-boot:run "-Dspring-boot.run.main-class=com.exoverse.seed.SeedMain" "-Dspring-boot.run.arguments=--bundle seed/trappist-1e --apply"
```

A database host other than localhost needs `--allow-remote` in the arguments. `--fixtures <directory>` names the committed archive fixtures (default `src/test/resources/fixtures/nasa`, relative to `backend/`); it matters only when the bundle has fixture-origin rows. Exit codes: 0 success, 1 the bundle was rejected or the run failed (nothing committed), 2 usage or configuration error.

## Known limitations and recommended future changes

Reviewed after PR #23. Each item says whether it warrants a change; none is a defect in what the bundle may contain today.

| Item | Recommendation | Change warranted? |
| --- | --- | --- |
| Dry run sets the connection read-only (`setReadOnly(true)`), but no test tries a write through it | The dry run never writes by construction, so this is defence in depth. Add a small test that an insert on a read-only connection is refused, and until then do not describe the server enforcement as proven | Yes, test only, low priority |
| Loader tests do not exercise text-valued measurements, sources identified by arXiv id or URL, topics with no aliases or events, or record MySQL's auto-increment behaviour after a rollback | Add these tests before the first real bundle that uses such a row. Consumed auto-increment values after a rollback are expected, not a defect | Yes, before the first bundle that needs them |
| `SeedMain` catches only bundle and SQL errors, so an unexpected runtime exception prints a stack trace instead of `SEED REJECTED`. `--allow-remote` is host-name-based, so an SSH tunnel to a remote database looks local | Catch any runtime exception in `main`, print `SEED FAILED (nothing was committed)` and exit 1. Keep the tunnel caveat documented: the flag guards against accidents, not against a deliberately tunnelled target | Yes, small |
| Test fragility and cost: one test reads `src/main/java/...` by a relative path; `SeededTopicApiTest` seeds in a static initializer; the seed tests add roughly 90 seconds because each creates a fresh migrated database (the fixture tests also assume they run from `backend/`) | Replace the source-reading test with a classpath check (the component-scan test already covers the risk), wrap the static seeding to give a clearer failure, and share one database across read-only tests if CI time becomes a concern | Optional, revisit if CI time matters |
| "No eccentricity measurement" is enforced only through a property's `noPrimary` flag plus review of the bundle | `noPrimary` stops a published primary but still allows non-primary rows. When the real bundle is written, add a property flag such as `noMeasurements` (validated before any write) for eccentricity, and a test on the real bundle that no eccentricity row exists | Yes, with the real bundle |

## Corrections

Once a record is published, corrections are **forward-only**: a corrected value is a new row that supersedes the old one, and a withdrawn value is retired. A published value is never edited in place or deleted. The loader does not implement corrections; if one is needed before the M5 publishing service exists, it needs its own owner-approved correction bundle.
