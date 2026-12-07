# Relationship seed bundle

This folder is where the **reviewed, version-controlled relationship bundle** will live: the relationship types (vocabulary) and the edges between topics that `GET /api/v1/topics/{slug}/related` serves. It is **not** a Flyway migration, and it is separate from the TRAPPIST-1e bundle in `../trappist-1e/`.

## Status: intentionally empty

`relationships.json` is **absent on purpose**. Nothing may enter it until the relationship vocabulary, each edge's explanation and each edge's source have been reviewed and approved by the owner, and both topics of every edge are PUBLISHED. No record here is approved data. The loader and its tests run only against clearly synthetic bundles in the test sources.

Until real data is loaded the endpoint answers `200` with `{"items": []}`.

## Format (`relationships.json`)

The reader is as strict as the main bundle's: an unknown field, a duplicate JSON key, a blank string or a missing required field is an error, and nothing is defaulted.

| Level | Fields (all required) |
| --- | --- |
| Bundle | `bundleVersion`, `approval` (`reference`, `date`): one editorial approval for the whole set. It is validated, not stored |
| `relationshipTypes[]` | `code` (uppercase snake case, at most 40 characters), `label`, `inverseLabel` |
| `relationships[]` | `sourceTopic` (slug), `targetTopic` (slug), `type` (a type code), `explanation`, `displayPriority` (an explicit integer), `sourceIdentity` (`doi:...`, `arxiv:...` or `url:...`, in canonical form) |

Rules:

- `inverseLabel` is always explicit. A type that reads the same in both directions states the same text twice; a missing value never means "symmetric".
- A relationship is stored once. A reciprocal edge with the **same** type (A to B and B to A) is rejected; different types between the same two topics are allowed.
- Both topics must exist and be PUBLISHED, and the source must exist and be VERIFIED. These are checked against the database before anything is written (a dry run checks them too).
- A source identified by URL is found by its canonical URL, so the stored `source.url` must already be in that form.
- `displayPriority`: lower number first.

## Running it

Run from `backend/`, with the same environment variables as the main loader (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, no defaults). Load the topics and sources first.

```powershell
./mvnw -q spring-boot:run "-Dspring-boot.run.main-class=com.exoverse.seed.SeedMain" "-Dspring-boot.run.arguments=--relationships seed/relationships"
./mvnw -q spring-boot:run "-Dspring-boot.run.main-class=com.exoverse.seed.SeedMain" "-Dspring-boot.run.arguments=--relationships seed/relationships --apply"
```

Without `--apply` it is a read-only dry run. A non-local host needs `--allow-remote`. `--bundle` and `--relationships` cannot be combined, and `--fixtures` applies only to `--bundle`.

## Guarantees

Same as the main loader: validation before any write, a per-database named lock, one transaction, append-only and idempotent (an identical row is skipped, a row that exists with different content aborts the run, nothing is updated or deleted). After the inserts, rules over the whole relationship tables must hold or the run rolls back: every relationship between published topics has a VERIFIED source and an explanation, no relationship is stored in both directions with the same type, and every type in use has a label and an inverse label.

The dry run checks bundle validity, database references, and whether rows would be new or unchanged, but it does not run the whole-table relationship invariant checks. Those checks run during apply against the post-insert state. As a result, a successful dry run does not guarantee that apply will succeed: unrelated invalid relationship rows already in the database can cause apply to roll back without committing anything.
