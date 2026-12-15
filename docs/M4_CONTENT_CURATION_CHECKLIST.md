# M4 Content Curation Checklist

**Purpose:** the checks every topic passes before it enters a seed bundle and is published. It is the M4 "content curation checklist" of Technical Blueprint v0.3 section 11, adjusted by the owner's M4 decisions (15 December 2026): media is deferred from M4.

**How to use it:** a record that fails any check stays **out of the bundle**. It is never loaded as a draft to fill the database. Nothing here is a source of scientific facts: every value, sentence and citation comes from a reviewed source.

Each check is marked:

- **Auto:** the seed tooling refuses the bundle when the check fails. **Reader** (`SeedBundleReader`) and **Validator** (`SeedBundleValidator`) run before any database access. **Fixture check** (`FixtureCrossCheck`) compares fixture-origin rows with the committed archive fixture, also before any database access. **Loader** checks the database, in the dry run or inside the apply transaction (`SeedInvariantRules`, the relationship and experience preflight). **Schema** is a CHECK or NOT NULL constraint in `V1`.
- **Review:** a manual scientific or editorial check by the owner. The tooling cannot judge it.

## 1. Topic identity and collection

| Check | Type |
| --- | --- |
| Slug matches `^[a-z0-9-]{1,120}$` and is unique; name is present | Auto (Reader, Validator, Schema) |
| The topic's category is defined in the same bundle | Auto (Validator) |
| The category is one of the seven approved collections below, with its approved name and slug | Review |
| Slug, name and aliases are owner-approved; aliases do not collide by case or accents | Review; collisions Auto (Validator) |

| Collection | Slug |
| --- | --- |
| Exoplanets & Search for Life | `exoplanets-life` |
| Black Holes & Extreme Objects | `black-holes` |
| Stars & Galaxies | `stars-galaxies` |
| Cosmic Mysteries | `cosmic-mysteries` |
| Multiverse & Theoretical Physics | `multiverse-theory` |
| Future Spacecraft & Space Travel | `future-spacecraft` |
| Universe & Origins | `universe-origins` |

The slugs are approved for documentation. The tooling does not restrict category slugs, so this is a review check.

## 2. Evidence label and research status

| Check | Type |
| --- | --- |
| An evidence label is present (Observed, Established, Theoretical, Hypothesis, Speculative); never defaulted | Auto (Reader, Schema) |
| The label is the right one for the topic's claims | Review |
| Research status is present; a status note needs a status other than `NONE` | Auto (Reader, Validator, Schema) |
| `UNDER_INVESTIGATION` is set only when a source says the topic is under active study; never inferred | Review |
| Evidence label, research status, value kind and (later) visual class are kept separate | Review |

## 3. At least one VERIFIED source

| Check | Type |
| --- | --- |
| The topic lists at least one source (`sourceIdentities` is not empty) | Auto (Validator) |
| Every listed source is defined in the bundle and is `VERIFIED` | Auto (Validator, Loader) |
| Each listed source actually supports the topic's published text | Review |

## 4. Source attribution and verification

| Check | Type |
| --- | --- |
| Each source has a well-formed DOI, arXiv id or URL, and no two sources share one | Auto (Validator, Schema) |
| Publication date and its precision agree (YEAR, MONTH, DAY) | Auto (Validator, Schema) |
| Title, reference label, type, publisher, date and licence note are read from the source itself | Review |
| The owner marks a source `VERIFIED` after reading it. A DOI or an archive entry is never enough on its own | Review |

## 5. Hook, overview and description

| Check | Type |
| --- | --- |
| Text fits its column (lengths checked in characters or bytes) | Auto (Validator) |
| Hook (short description) and overview (long description) are owner-approved and written only from verified facts | Review |
| No unsupported claim: hypotheses and model results are worded as such ("may", "models suggest") | Review |

The tooling does not require a hook or an overview, so their presence and wording are review checks.

## 6. Measurements (only where a topic has them)

A topic may be published with no measurements. Exoplanet values normally arrive through the M5 reviewed import.

| Check | Type |
| --- | --- |
| Published measurements are `VERIFIED`, have a publication time, and cite a `VERIFIED` source | Auto (Validator, Loader, Schema) |
| Exactly one kind of value; a number has a unit; a unit other than the canonical one needs an approved conversion and keeps the original value and unit | Auto (Validator, Schema) |
| Uncertainties are non-negative and never invented as zero; a limit carries no uncertainty; the zero and range rules of the property hold | Auto (Validator, Schema) |
| Value kind and evidence label are present | Auto (Reader, Schema) |
| Origin is recorded: a fixture row is checked against the committed fixture; a paper row names its location and why it differs | Auto (Validator, Fixture check) |
| At most one primary per topic and property | Auto (Validator, Schema) |
| Values, uncertainties and units were read in the source; the primary selection is owner-approved | Review |

## 7. Relationships (relationship bundle)

| Check | Type |
| --- | --- |
| Explanation, label and inverse label are present; a missing inverse label never means "symmetric" | Auto (relationship Reader and Validator) |
| Both topics exist and are PUBLISHED; the supporting source exists and is `VERIFIED` | Auto (relationship Loader) |
| No reciprocal edge with the same type | Auto (relationship Validator and Loader) |
| The relationship is real, the explanation is accurate, and the cited source supports it | Review |

## 8. Media: deferred from M4

No media is loaded in M4, and topics are published without media. When media is introduced (from M5), every item will require **alt text** and a **visual classification** (observed, scientific visualization or artist's impression), and these checks will be added to this list. Until then, no bundle may carry media (the reader refuses unknown fields).

## 9. Publishing approval

| Check | Type |
| --- | --- |
| Every topic and source carries an `approval` (reference to the selection document, date); so does every measurement and the relationship bundle | Auto (Reader) |
| Only PUBLISHED topics and measurements are seeded; DRAFT and RETIRED records are refused | Auto (Validator) |
| Every check marked Review above is done and recorded in the referenced approval document | Review |
| The dry run report is reviewed before `--apply` | Review |
| After apply: DRAFT topics are absent from every public endpoint (enforced by the read queries) and the published count is checked against the M4 target of at least 10 | Review |
