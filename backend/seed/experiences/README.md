# Experience seed bundle

This folder is where the **reviewed, version-controlled experience bundle** will live: the interactive experiences (for example a planet viewer) and the topics each one belongs to. `GET /api/v1/experiences/{slug}` serves an experience and `GET /api/v1/topics/{slug}` shows the one published experience of a topic. It is **not** a Flyway migration, and it is separate from `../trappist-1e/` and `../relationships/`.

## Status: intentionally empty

`experiences.json` is **absent on purpose**. Nothing may enter it until the owner has approved each experience's title, description, evidence label and topic link. No record here is approved data, and no experience exists for TRAPPIST-1e or any other topic yet. The loader and its tests run only against clearly synthetic bundles in the test sources.

*(Owner decision VIS-C12, 28 December 2026.)* The Planet Viewer now draws an invented surface, which is allowed for the synthetic mockup planet only. Until the owner decides how it shows a real world, **no experience for a real topic may enter a bundle**. The loader does not check this, but the frontend is safe if one does: it draws the invented surface only for the type `SYNTHETIC_PLANET_VIEWER`, which this loader refuses. A `PLANET_VIEWER` topic shows its still collection drawing instead.

Until real data is loaded, a topic answers `"experience": null` and `GET /api/v1/experiences/{slug}` answers `404`.

## Format (`experiences.json`)

The reader is as strict as the other bundles': an unknown field, a duplicate JSON key, a blank string, a missing required field or an invalid value is an error, and nothing is defaulted.

```json
{
  "bundleVersion": 1,
  "approval": { "reference": "...", "date": "YYYY-MM-DD" },
  "experiences": [
    {
      "slug": "...",
      "title": "...",
      "experienceType": "PLANET_VIEWER",
      "evidenceLabel": "THEORETICAL",
      "description": "...",
      "topics": ["topic-slug"]
    }
  ]
}
```

| Field | Rule |
| --- | --- |
| `bundleVersion` | integer, must be `1` |
| `approval` | `reference` and `date`: one editorial approval for the whole set. It is validated, not stored |
| `slug` | `^[a-z0-9-]{1,120}$`, unique in the bundle |
| `title` | at most 255 characters |
| `experienceType` | from the approved vocabulary: `PLANET_VIEWER` only. Add a type only together with an approved experience that uses it |
| `evidenceLabel` | `OBSERVED`, `ESTABLISHED`, `THEORETICAL`, `HYPOTHESIS` or `SPECULATIVE`. Never defaulted |
| `description` | required, at most 65535 bytes |
| `topics` | at least one topic slug, no duplicates |

Every experience in an approved bundle is stored as `PUBLISHED`; the bundle has no status field, so a draft cannot be loaded by accident. `config` is left `NULL`.

## Rules checked before anything is written

- Every linked topic exists and is `PUBLISHED`.
- **No topic may end up linked to more than one `PUBLISHED` experience** (the Topic Detail API has room for one, and answers `500` otherwise). This is checked across the bundle **and** the experiences already in the database. The schema cannot enforce it, so the loader does.
- **The existing database must not already break that rule anywhere**, including topics the bundle never mentions. Such existing violations are reported, never ignored, and must be fixed before any experience bundle loads.
- An experience that already exists (same slug) must match the bundle exactly (title, type, evidence label, description, `PUBLISHED`). A different value aborts the run; nothing is updated, retired experiences are never revived, and nothing is deleted.
- A link that already exists is skipped; a missing link is added. Links already in the database that the bundle does not mention are left alone.

## Running it

Run from `backend/`, with the same environment variables as the other loaders (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, no defaults). Load the topics first.

```powershell
./mvnw -q spring-boot:run "-Dspring-boot.run.main-class=com.exoverse.seed.SeedMain" "-Dspring-boot.run.arguments=--experiences seed/experiences"
./mvnw -q spring-boot:run "-Dspring-boot.run.main-class=com.exoverse.seed.SeedMain" "-Dspring-boot.run.arguments=--experiences seed/experiences --apply"
```

Without `--apply` it is a read-only dry run. A non-local host needs `--allow-remote`. `--bundle`, `--relationships` and `--experiences` cannot be combined, and `--fixtures` applies only to `--bundle`.

## Guarantees

Same as the other loaders: validation before any write, a per-database named lock, one transaction, append-only and idempotent (re-running an applied bundle changes nothing).

The dry run and apply run the same read-only preflight before any write: bundle validity, topic references, the whole-table "one published experience per topic" check on the existing data, the same rule for the bundle combined with that data, and whether rows would be new or unchanged. All problems are reported together. Apply additionally rechecks the whole `experience_topic` table on the uncommitted state after the inserts, as a defensive check, and rolls back if it fails.
