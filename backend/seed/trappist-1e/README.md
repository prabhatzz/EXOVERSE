# TRAPPIST-1e seed bundle

This folder is where the **reviewed, version-controlled seed bundle** for TRAPPIST-1e will live. It is data for the first scientific slice (topics, sources, property definitions and measurements). It is **not** a Flyway migration: Flyway stays for schema changes only, and this bundle is never applied automatically.

## Status: intentionally empty

`bundle.json` and `measurements.json` are **absent on purpose**. No record may enter the bundle until it has passed the gates in `docs/TRAPPIST-1e_V2_SEED_READINESS.md` section 5.1 (scientific checks, owner-approved selection, approved topic metadata, owner-decided statuses). A record that fails a gate is left out. It is **not** inserted as a draft. Nothing in this folder is approved data.

The loader and its tests exist and are exercised only with a clearly synthetic bundle (`SeedTestBundles` in the test sources).

## What the loader guarantees

- **Dry run by default.** Without `--apply` it validates the bundle and compares it with the database on a read-only connection. It writes nothing.
- **One transaction.** `--apply` inserts everything in one transaction under a named lock (`exoverse_seed`), runs the source-verification rules (`SeedInvariantRules`) and the primary-selection check on the uncommitted state, and commits only if all hold. Any error rolls everything back.
- **Idempotent and append-only.** Rows are found by natural key (slug, property key, DOI or arXiv id, `measurement_hash`). A missing row is inserted, an identical row is skipped, and a row that exists with **different** content aborts the run. The loader never updates or deletes a row.
- **Nothing implicit.** No default is applied to any reviewer-set field, nothing becomes VERIFIED because of a DOI or a fixture entry, and the loader never promotes a status. Draft and retired records are rejected.
- **Never at startup.** The loader is plain classes with its own `main`. The application does not reference it, and Spring does not scan it.

## Files

| File | Content |
| --- | --- |
| `bundle.json` | `bundleVersion`, `categories`, `properties`, `sources`, `topics` (with `aliases`, `sourceIdentities`, `events`) |
| `measurements.json` | the same `bundleVersion`, and `measurements` |

Rules for the format (the reader rejects anything else):

- An **unknown field is an error**. There is no field for an external record id, a dataset id, media or relationships.
- Every topic, source and measurement has an `approval` (`reference` to the selection document, `date`).
- **Decimals are JSON strings** (exact digits). A blank string is an error, and `null` means absent.
- Sources are referred to by identity (`doi:10.…`, `arxiv:…` or `url:…`), topics by slug, properties by key. No database id appears.
- Each property declares `valueZeroPolicy` and `uncertaintyZeroPolicy` (`INVALID` or `ALLOWED`), an optional `min`/`max` range, and `noPrimary`. These are owner-approved validity rules; zero is never rejected as a blanket rule.
- Each measurement carries `expectedHash` (checked against the recomputed `MeasurementHash`), an `origin` (`fixture` with the field, or `paper` with the location and the reason it differs from the archive), and, for a fixture row only, `rawSha256` and `retrievedAt`.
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

A database host other than localhost needs `--allow-remote` in the arguments. Exit codes: 0 success, 1 the bundle was rejected or the run failed (nothing committed), 2 usage or configuration error.

## Corrections

Once a record is published, corrections are **forward-only**: a corrected value is a new row that supersedes the old one, and a withdrawn value is retired. A published value is never edited in place or deleted. The loader does not implement corrections; if one is needed before the M5 publishing service exists, it needs its own owner-approved correction bundle.
