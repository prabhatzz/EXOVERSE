# TRAPPIST-1e: Final Verification Checklist and Seed Plan

**Status:** checklist and revised plan for owner approval. Documentation only. No Java, API, DTO, schema or Flyway change; no seed inserted; no measurement or source verification status changed; nothing committed or pushed.

**Revision (2026-12-01):** the earlier version proposed a `V2__seed_trappist_1e.sql` Flyway data migration and the insertion of draft rows. Both are withdrawn. Scientific content now follows CLAUDE.md (Flyway is for schema migrations): a separate, version-controlled, explicitly executed, idempotent seed bundle, never run at startup, loading only approved, publishable records (section 6). The file name keeps "V2" for continuity only; **no V2 migration exists or is proposed**.

**Inputs read:** `docs/TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md`, `docs/TRAPPIST-1e_VISITOR_EXPERIENCE_PLAN.md`, the committed NASA fixture and metadata (SHA-256 `b717c411…06ec5`, retrieved 2026-11-27T09:38:01Z), `V1__core_schema.sql`, the existing tests and `MeasurementHash` and `SeedInvariants`.

**Labels:** VERIFIED, CANDIDATE and UNRESOLVED mean what they mean in the verification document. "Owner PDF" marks a check only you can do (paywalled or blocked publisher pages). "Claude can check" marks a check I can attempt through the fetch tool, with its limits. Page numbers are **not recorded** anywhere in my reading (I read HTML renderings), so locations are given as table, section or footnote.

## 0. Constraint that shapes the seed: published rows must be VERIFIED

`V1` enforces `ck_tm_published_verified`: a `PUBLISHED` measurement must have `verification_status = 'VERIFIED'`, and a primary must be `PUBLISHED` (`ck_tm_primary_published`). So **no primary can exist until its row is marked VERIFIED**, and that is the owner's act after the checks below. Consequently:

- **Seed only after the relevant checks and metadata are approved** (section 5.1). Approved rows are inserted with the owner's explicit verification and publication statuses.
- **No draft rows are inserted to populate the database.** A row that is not yet approved is absent from the seed, not present as a draft.
- Nothing becomes VERIFIED because it is in the fixture or has a DOI.

This task changes no verification status.

---

## 1. Publisher-paper verification checklist

### 1.1 Priority checks

| # | Check | What to look at | Pass criterion | Who |
| --- | --- | --- | --- | --- |
| **P1** | **Ducrot 2020: definition of the orbital period** | A&A 640, A112: Table 4 row for planet e and its caption/footnotes; Section 2.2.3 ("All light curves") and Section 2.4 for how the period is obtained | The period is stated or clearly implied to be the mean transit period from the global fit (not an osculating or model-epoch value). Record the wording | **Owner PDF** (A&A page blocked, HTTP 403) |
| **P2** | **Ducrot 2020: insolation unit** | Table 4 row labelled "Irradiation S_p" | Unit is Earth insolation (S⊕). If it truly says S⊙ the value 0.645 cannot be in solar units, and the archive's S⊕ reading needs a note | **Owner PDF** |
| **P3** | **Agol 2021: density inconsistency** | Table 6 density rows for planet e: 4.885 (−0.182/+0.168) g cm⁻³ and 0.889 (−0.033/+0.030) ρ⊕; the text value of Earth's mean density (5.514 g cm⁻³ in the arXiv text) | Decide whether both are printed in the published PDF as in arXiv, and which one is correct (4.885 ÷ 5.514 = 0.886, not 0.889). Record the unit you will store | Claude can check the open-access IOP HTML first, then **Owner PDF** to confirm |
| **P4** | **Agol 2021: equilibrium-temperature assumptions** | Search the full text, Table 6 and the Figure 12 caption/text for an equilibrium temperature or its formula (albedo, heat redistribution) | Either no Teq is reported for planet e (then Ducrot's remains the only primary basis and Agol needs no Teq row), or the paper states its assumptions, which are then recorded | Claude can check the open-access IOP HTML; **Owner PDF** if unclear |
| **P5** | **The nine selected values** | Section 1.2 | Each value, unit and uncertainty matches the publisher PDF | **Owner PDF** for Ducrot (A&A); Claude can re-check Agol (IOP, open access) |
| **P6** | Agol arXiv text versus published text | The arXiv HTML header dates differ from the published article, so Tables 5 to 7 in the published version must be compared with what I read | Same numbers, or differences recorded | Claude can check (IOP); **Owner PDF** to confirm |
| **P7** | Alternates retained in section 3 | Gillon (Nature) Table 1; Grimm (A&A) Tables 2 and 3; Ducrot Table 4 | Values match what I read in the author manuscript (Gillon, PMC5330437) and arXiv v1 (Grimm, Ducrot) | **Owner PDF** (Nature login wall; A&A 403) |

### 1.2 The nine selected candidates

All are **approved candidate selections** (owner's provisional approval), not final. Value kinds and evidence labels remain the reviewer's decision (proposals are in verification document section 4). "Fixture" is the NASA `ps` row for the same paper.

| # | Property | Selected candidate and source | Where | Value, unit, uncertainty to check | Fixture reports | Remains unverified |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Radius | Agol et al. 2021 (DOI 10.3847/PSJ/abd022) | Table 6, planet e | 0.920 (−0.012/+0.013) R⊕ (also 5.868 (−0.075/+0.082)×10⁸ cm) | 0.92000000 +0.013/−0.012 | Published-version table (P5, P6) |
| 2 | Mass | Agol 2021 | Table 6 | 0.692 ± 0.022 M⊕ (4.132 ± 0.130×10²⁷ g) | 0.692 ± 0.022 | Same |
| 3 | Orbital period | **Ducrot et al. 2020** (DOI 10.1051/0004-6361/201937392) | Table 4 | 6.09956479 ± 0.00000178 d | 6.09956479 ± 0.00000178 (Ducrot row, `default_flag` 0) | **P1**: what the period is; published Table 4 |
| 4 | Semi-major axis | Agol 2021 | Table 6 | **0.02925 ± 0.00025 au** (printed 2.925 ± 0.025 ×10⁻² au; 4.376 ± 0.037×10¹¹ cm) | 0.02925 **± 0.00250** (archive error: ten times too large) | Published Table 6 uncertainty; the archive discrepancy cause |
| 5 | Eccentricity | **None** (owner decision) | n/a | n/a | Gillon 0.085 (limit flag 1), Grimm 0.00510 ± 0.00058, Agol empty | Nothing to verify for a primary |
| 6 | Inclination | Agol 2021 | Table 5 | 89.793 ± 0.048° | 89.793 ± 0.048 | Published Table 5 (P6) |
| 7 | Equilibrium temperature | **Ducrot 2020** | Table 4, footnote b | 249.7 ± 2.4 K; formula Teq = [(1−A)·Sp/(4σ)]^¼ with null Bond albedo (A = 0) | 249.7 ± 2.4 (no Agol value in the archive) | **P2** (the Sp unit feeding the formula), Ducrot footnote in the published version, **P4** |
| 8 | Density | Agol 2021 | Table 6 | **4.885 (−0.182/+0.168) g cm⁻³** as printed (and 0.889 (−0.033/+0.030) ρ⊕) | **4.901605** (+0.165408/−0.181949): archive's conversion, not the printed value | **P3**: the inconsistency and which unit to store |
| 9 | Insolation | Agol 2021 | Table 6 | 0.646 ± 0.025 S⊕ | 0.646 ± 0.025 | Agol's defining formula (not read); published Table 6 |

Notes:

- Rows 4 and 8 deviate from the fixture on purpose (paper value, not archive value). Those two rows cannot carry the archive's `raw_sha256` / `retrieved_at` (section 6.6, rule R10).
- The mass uncertainty in Agol's Table 6 (±0.022) includes the stellar-mass uncertainty, unlike the mass ratio μ in Table 2 (0.6932 ± 0.0128).
- Agol's semi-major axis and the radius, mass, density and insolation come from one analysis with M★ = 0.0898 ± 0.0023 M☉.

---

## 2. Gaia distance: remaining checks

Distance stays a **CANDIDATE**: **40.66 ± 0.04 light-years** (12.4669 ± 0.0111 pc, statistical only) from Gaia DR3 source 2635476908753563008, parallax 80.21231612635748 ± 0.07160574 mas, simple inversion, no zero-point correction, read from two mirrors. It is not VERIFIED and no final value is approved. "About 40 light-years" is the only wording to use.

| # | Remaining check | What is needed | Who |
| --- | --- | --- | --- |
| G1 | ESA archive source record | Read source 2635476908753563008 directly in the ESA Gaia archive (ADQL on `gaiadr3.gaia_source`, or the archive's source page). Compare parallax, error, `astrometric_params_solved`, `nu_eff_used_in_astrometry`, `ruwe`, `astrometric_excess_noise` with the mirror values | Owner in a browser, or Claude through Claude in Chrome |
| G2 | EDR3 zero-point treatment | Decide and document. Options: (a) apply no correction and state why (the star's ν_eff = 1.142 µm⁻¹ is outside the recipe's validated range of about 1.24 to 1.72); (b) compute the published recipe anyway and report it as outside its range; (c) use only a bound. Illustration only: the global −17 µas would change the distance by about −0.02% | **Scientific decision** (owner) |
| G3 | Bailer-Jones distance comparison | Retrieve the EDR3 geometric distance for the same source (catalogue `I/352`, DOI 10.3847/1538-3881/abd806; VizieR returned 404 and the Gaia archive was unreachable earlier). Compare with 12.4669 pc, or document why inversion is used (parallax S/N about 1,120) | Claude can retry; otherwise owner |
| G4 | Astrometric solution type | Confirm from the Gaia documentation or the EDR3 astrometric-solution paper (Lindegren et al. 2021) what `astrometric_params_solved` = 31 means. Currently from an automated summary only. Confirm pseudocolour is blank by design | Claude can check, or owner |
| G5 | Citation details | Confirm journal reference and DOI for: Gaia EDR3 summary (arXiv prints an erratum entry and a DOI ending in "e"), the EDR3 astrometric solution and the EDR3 parallax-bias papers (DOIs only from arXiv listings), the DR3 summary (A&A 674, A1, DOI 10.1051/0004-6361/202243940, confirmed through Crossref), Bailer-Jones (confirmed through Crossref). Cite the astrometry to the EDR3 papers, since DR3 reuses EDR3 | Claude can check through Crossref |
| G6 | Parsec to light-year constant | Approve the constant and cite it (reviewed reference constant U5). A conversion factor of about 3.261563777 ly/pc was used. It rests on defined units (the astronomical unit, the parsec, and the light-year as light travel in a Julian year). I have **not** retrieved the IAU resolutions or any definition this session, so the constant is unsourced here | Owner decision, Claude can retrieve the sources |
| G7 | Where the distance lives | A distance belongs to the star (`TRAPPIST-1`), not to planet e. The API returns only a topic's own measurements, so an "about 40 light-years" card on the TRAPPIST-1e page needs the Q17 fact-basis link to a measurement on the star topic, or a duplicated row. Choose one | **Scientific/design decision** |
| G8 | Final value and wording | Owner approval | Owner |

---

## 3. Alternate measurements: recommendation

**Principles.** Retain scientifically valid, independently sourced alternates **where they are compatible with the same property definition**. Preserve each row's original units, uncertainties, reference and **measurement meaning** (in `original_value`, `original_unit` and `selection_note`). Never average, overwrite or silently select; never treat differently defined quantities as directly comparable. A `PUBLISHED` row must be `VERIFIED` first, so every row below waits for section 1. In M3 the API shows only the primary and a `measurementCount`, so alternates show up as the count until M5. A later M5 import must treat an identical `measurement_hash` as a duplicate (`uk_tm_hash`).

"Independent" is a matter of degree: all five papers draw on overlapping photometry. Where one value depends on another paper's input, the row is retained with a `selection_note` saying so.

| Property | Row | Recommendation | Meaning to preserve / condition |
| --- | --- | --- | --- |
| Radius | Gillon 0.918 ± 0.039 | **Retain** | Global Spitzer fit, circular orbits |
| Radius | Grimm 0.910 (−0.027/+0.026) | **Retain, with note** | Uses the stellar radius of Delrez et al. 2018 (Table 2 caption), so it depends on another paper's input |
| Radius | Ducrot 0.944 ± 0.025 (3.6 µm) and 0.945 ± 0.026 (4.5 µm) | **Retain as two rows, with note** (owner confirms) | Band-specific radii from the same fit, no adopted single value, absent from the archive. The band goes in `selection_note`. Distinct values, so no hash clash |
| Mass | Gillon 0.62 ± 0.58 | **Retain** | TTV mass, very imprecise |
| Mass | Grimm 0.772 (−0.075/+0.079) | **Retain** | TTV mass; consistent with Agol (1.0 σ) |
| Orbital period | Gillon 6.099615 ± 0.000011 d | **Retain** | Mean-period fit, same meaning as Ducrot; 4.5 σ apart, so "Studies differ" is the honest outcome |
| Orbital period | Hirano 6.09705 (−0.00093/+0.00096) d | **Retain, with note** | Constant period fitted to a short LCOGT and K2 baseline with circular orbits; low precision. Valid and compatible; no reason to hide it |
| Orbital period | **Agol 6.101013 d** | **Do not store under `orbital_period`** | An **osculating** Jacobi period at an epoch (its Table 2 caption): a different quantity. Record it in the selection documentation. Storing it under a separate property is an owner decision (adding a property is data, not a schema change) |
| Semi-major axis | Gillon 0.02817 (−0.00087/+0.00083) au | **Retain, with note** | Derived with M★ = 0.0802 M☉ rather than 0.0898 |
| Semi-major axis | Ducrot 0.02924 (−0.00023/+0.00025) au | **Retain** | Same stellar-mass basis as Agol |
| Semi-major axis | Grimm 0.02928285 ± 0.00000034 au | **Retain, with note** | Uncertainty is statistical only (fixed M★ = 0.09 M☉); must not be read as the real uncertainty |
| Eccentricity | all | **No database rows.** See below | Documentation only |
| Inclination | Gillon 89.86 (−0.12/+0.10)° | **Retain** | Consistent with Agol |
| Inclination | Ducrot 89.663 ± 0.092° | **Retain** | Consistent with Agol (1.25 σ) |
| Equilibrium temperature | Gillon 251.3 ± 4.9 K | **Retain** | Same definition as Ducrot: null Bond albedo (A = 0) |
| Density | Grimm 1.024 (−0.070/+0.076) ρ⊕ and Gillon 0.80 ± 0.76 ρ⊕ | **Retain once the unit decision is made** | The papers print Earth-density units. The schema keeps the paper's form in `original_value`/`original_unit` and a normalised value in `value_number`/`unit`. That needs an approved Earth mean density and its source (Agol's text gives 5.514 g cm⁻³; the archive's numbers imply the same factor). Without that approval these two rows stay out. Grimm's row matters, because it differs from Agol |
| Insolation | Gillon 0.662 ± 0.051 S⊕ | **Retain** | Consistent with Agol |
| Insolation | Ducrot 0.645 ± 0.025 | **Retain once P2 passes** | The printed unit label is S⊙ |

**Rows stored if everything is approved:** 8 primaries plus up to 18 alternates (radius 4, mass 2, period 2, semi-major axis 3, inclination 2, equilibrium temperature 1, density 2, insolation 2), subject to the conditions above. It is a proposal, not a decision.

### Eccentricity: candidate findings, documentation only

No primary is established, no row is stored, and no single eccentricity is published or compared. The selection document records these as **separate findings of different kinds**:

| Finding | Source | What it is |
| --- | --- | --- |
| e < 0.085 | Gillon et al. 2017, Table 1 | A 2 σ **upper limit** from transit-timing variations (the archive stores 0.085 with its limit flag set) |
| e = 0.00510 ± 0.00058 | Grimm et al. 2018, Table 3 | A **fitted** result from an N-body TTV fit under stated assumptions (coplanar orbits, inclination fixed at π/2, M★ fixed at 0.09 M☉, no priors, e < 0.2). The paper's text is inconsistent on the bound for all planets (below 0.025 in one place, below 0.015 in a figure caption) |
| e cos ω = 0.00433 ± 0.00149, e sin ω = −0.00461 ± 0.00087 | Agol et al. 2021, Table 2 | **Eccentricity-vector components**, not a single value (a magnitude of about 0.0063 is my arithmetic, not a published number) |

Detailed display is reconsidered when the appropriate measurement interface exists (the M5 measurements panel and the "Explore the Science" section), not before.

---

## 4. Topic metadata and citations needed before seeding

Nothing below may be invented. **Only approved, publishable records enter the seed. Draft records are not inserted to populate the database.** A topic whose metadata or citations are incomplete is simply absent from the bundle until they are approved.

### 4.1 Common to every topic

| Field | Needed | Note |
| --- | --- | --- |
| `slug`, `name` | Owner approval. v0.3 uses `trappist-1e` and the name "TRAPPIST-1e" | Slug must match `^[a-z0-9-]{1,120}$` |
| `category_id` | A `category` row. SRS section 4 (information architecture) lists the collections "Exoplanets & Search for Life" and "Stars & Galaxies"; names and slugs need owner approval | The taxonomy is not fully fixed (SRS Q10) |
| `short_description` (the API's `hook`), `long_description` (`overview`) | **Owner-approved text**, written from verified facts only. Not drafted here | |
| `evidence_label` | **Explicit and reviewer-set.** No value is proposed here | The schema rejects an omitted or NULL value |
| `research_status` and note | `NONE` unless a **source** states the topic is under active study; never inferred | A note needs a status other than `NONE` |
| `publication_status` | `PUBLISHED` for every seeded topic (a record is not seeded as `DRAFT` merely to fill the database) | A published topic needs every listed source VERIFIED (`SeedInvariants`) |
| `topic_alias` rows | Owner-approved list. The archive's own name "TRAPPIST-1 e" is verified from the fixture (`pl_name`); other spellings are hand-entered (v0.3 G6) | F3.2 acceptance expects "trappist", "TRAPPIST-1 e" and "trappist-1e" to match |
| `topic_source` rows | Only papers actually cited, each with a VERIFIED source record | |
| `discovery_event` rows | Year (and date only if the source gives one), type, description, source | |

### 4.2 TRAPPIST-1e

- **Sources:** Gillon 2017, Agol 2021, Ducrot 2020, Grimm 2018 and Hirano 2020 (all five contribute rows in section 3). Each needs title, DOI, arXiv id, `source_type`, publisher and **`published_on` at its true precision**, taken from the Crossref issued date (an earlier decision). A conflict is already visible: the archive lists Agol as 2021-02, while the IOP page reads "published 2021 January 22". Claude can retrieve the Crossref dates.
- **Discovery event:** the fixture gives `disc_year` 2017 and facility "Multiple Observatories". The wording, and any detail about the number of planets, come from Gillon 2017's abstract and text ("at least seven planets"; planets b, c, e, f and g Earth-sized, in the text read), after the owner checks the published paper.
- **Measurements:** sections 1.2 and 3.
- **Not seeded:** media (no image is approved), relationships (F3.3), experiences (F3.6).

### 4.3 TRAPPIST-1 (host star)

- **What exists:** the fixture's stellar columns for planet e's rows (for example R★ 0.1192 R☉ and M★ 0.0898 M☉ in the Agol row), and Agol Table 7 (R★ = 0.1192 ± 0.0013 R☉, M★ = 0.0898 ± 0.0023 M☉ attributed there to Mann et al., Teff = 2566 ± 26 K, luminosity 0.000553 ± 0.000019 L☉ attributed to Ducrot et al.). **Mann et al. was not read**, so the original reference for the stellar mass is not established.
- **Needed before the star topic enters a bundle:** category, approved descriptions, an evidence label, an approved decision on whether it carries measurements, and its own source citations.
- **Distance** is a star measurement (G7) and waits on the Gaia checks in section 2.
- **Not established:** a discovery event for the star (no source read in this project).

### 4.4 TRAPPIST-1d and TRAPPIST-1f (M3 scope: "two more planets")

- v0.3 F3.1 names "two more planets" without saying which; `d` and `f` come from an earlier owner decision, not from a repository document.
- **Not retrieved:** no NASA row, paper value or discovery year for either planet has been read in this project, so nothing about them can be stated. The earlier draft OBSERVED labels are **not approved**; supporting citations must be established first.
- **Needed per planet:** NASA rows or papers for discovery year and facility, a verified source, approved descriptions, and an explicit evidence label.
- **Consequence:** they are not seeded until they are approved for publication. F3.3 (related topics) cannot show them before then, because no unpublished topic may be reachable. Their measurements are out of scope for the first bundle.

---

## 5. Readiness conditions

### 5.1 Gates (all must hold before a record is seeded)

| Gate | Condition |
| --- | --- |
| **A. Scientific checks** | The checks in section 1 that apply to a row have been done, and the owner has recorded the result |
| **B. Selection approved** | The owner has approved the row (primary, retained alternate, or exclusion) in the selection document |
| **C. Topic metadata approved** | Section 4.1 is complete for the topic: text, evidence label, category, aliases, sources, events |
| **D. Statuses decided by the owner** | Each source and measurement carries an explicit, owner-approved `verification_status`, and a publication status that satisfies `SeedInvariants`. **Nothing is VERIFIED because it appears in the fixture or has a DOI** |
| **E. Row-level inclusion** | A row that fails any gate is **absent from the bundle**. It is not inserted as a draft. The first bundle may therefore be partial (for example without distance, or without density) |

### 5.2 Status of the current items

| Status | Items |
| --- | --- |
| **Complete** | V1 schema and tests (merged). NASA fixture and metadata (hash re-checked). Seed validation helpers already in the repository: `SeedInvariants`, `MeasurementHash` (v1 with golden vectors), `SourceIdentity`. A first text-level reading pass of all nine properties. The owner's provisional approval of the primary candidates and of no eccentricity primary. Identification of each paper (title, DOI, arXiv id) |
| **Awaiting owner verification** | P1 to P7 (publisher PDFs; Ducrot, Gillon and Grimm are blocked to me), G1, and the owner decisions about which rows are VERIFIED |
| **Awaiting a scientific decision** | Density unit and Earth-density constant; Ducrot radii as two rows; Agol's osculating period (omit or separate property); per-property validity ranges and zero policy (6.6, rule R9); unit vocabulary (the tests use "Earth radii", the archive uses R⊕); `value_kind` and `evidence_label` for each row; zero-point treatment (G2); where the distance lives (G7); parsec and light-year constants (G6); category names; aliases; topic descriptions and evidence labels; `research_status`; TRAPPIST-1d, 1f and star scope and citations; `published_on` for each source (Crossref) |
| **Ready for seed implementation** | The architecture, bundle format, loader behaviour, validation rules, test plan and rollback procedure in section 6, once the owner approves them. **No data row is ready to be seeded**, because no row has passed gates A to D |

---

## 6. Revised seed architecture and implementation plan (NOT executed)

CLAUDE.md requires a plan first and a wait for approval. Nothing here is written. This revision replaces the earlier proposal of a `V2__seed_trappist_1e.sql` Flyway data migration. **No V2 migration exists and none is proposed.**

### 6.1 Flyway schema migrations and the seed bundle are separate

| | Flyway (schema) | Seed bundle (scientific content) |
| --- | --- | --- |
| Purpose | Table and constraint definitions | Reviewed topics, sources, property definitions and measurements |
| Runs | Automatically at startup (`spring.flyway`, `validate-on-migrate`) | **Never** automatically. Only when a person runs it with an explicit flag |
| Content | `V1__core_schema.sql` only | `backend/seed/trappist-1e/` (data files) |
| Idempotent by | Flyway's version table and checksums | Natural keys and `measurement_hash` |
| Assertions | **Unchanged**: applied versions stay `1`, nothing pending. They change only if a genuine schema migration is introduced (for example the future Q17 fact tables, which is a separate approval) | Seed tests below |

### 6.2 What the seed is not

It is **not** the M5 ingestion system. It has no provider adapters, staging tables, review screens, scheduling or generic import framework. It loads one reviewed, version-controlled bundle of data for the first scientific slice and does nothing else.

### 6.3 File and folder proposal

| Path | Purpose |
| --- | --- |
| `backend/seed/trappist-1e/bundle.json` | Data only: categories, property definitions (with unit, valid range and zero policy), sources, topics, aliases, topic sources, events |
| `backend/seed/trappist-1e/measurements.json` | One entry per approved measurement: property key, topic slug, source DOI, value, unit, plus, minus, limit flag, original value and unit, value kind, evidence label, verification and publication status, primary flag, `selection_note`, expected `measurement_hash`, an `origin` block (`fixture` with the field name, or `paper` with the table and the reason it differs), and an `approval` block (selection-document section and date) |
| `backend/seed/trappist-1e/README.md` | How to review, dry-run and apply the bundle (6.4) |
| `docs/seed/trappist-1e-measurement-selection.md` | Human-readable selection record: each row, its publication location, fixture cross-reference, deviations and reasons, check results, owner approvals; the excluded rows; the eccentricity findings (section 3) |
| `backend/src/main/java/com/exoverse/seed/` | A small loader with its own `main`, **plain classes with no Spring annotations** (so Spring never instantiates them), no web layer, no Spring context. Reuses `MeasurementHash` and `SourceIdentity` |
| `backend/src/test/java/com/exoverse/seed/` | Seed tests (6.7) |
| Unchanged | `V1__core_schema.sql`, `backend/pom.xml`, `application*.yml`, workflows, Compose, the NASA fixture, `ExoverseApplication`, the Flyway assertions in `ExoverseApplicationTests` and `MigrationSchemaTest` |

The bundle sits **outside** `src/main/resources`, so it is never on the classpath and cannot be picked up by Flyway or by application startup. Fixture-derived provenance (`raw_sha256`, `retrieved_at`) is written into the bundle and a test compares it with the committed fixture and metadata, so the loader does not read test resources. **Alternatives considered:** a hand-run SQL script (rejected: it cannot compute `measurement_hash`, cannot validate before commit, and gives weaker error handling) and a separate Maven module (more build change than the slice needs).

### 6.4 Seed execution procedure

1. **Review.** The bundle and selection document change only through a pull request. The owner approves each row, topic and status (gates A to E).
2. **Dry run (the default).** Run the loader against the target database with no write flag. It validates the whole bundle and the target database, prints the plan (rows to insert, rows already present and identical, any conflict), and **changes nothing**.
3. **Apply.** Run again with an explicit `--apply` flag. The loader prints the target (host and database name, never a password) and refuses a non-local host unless a second explicit flag is given.
4. **Connection.** It reads the same environment variables as the application (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) and opens one plain JDBC connection. It does not start the application.
5. **Report.** Counts inserted, skipped and rejected; the post-check result; the bundle's version and checksum.
6. **Re-run.** Running it again with `--apply` reports "no changes".

The way to launch it (for example the Spring Boot Maven plugin's `main-class` option, which needs no `pom.xml` change) is to be confirmed during implementation. It is **never** started by `ExoverseApplication`, a runner, a profile or a Flyway callback.

### 6.5 Loader behaviour: one explicit transaction

Design only; each behaviour below is a hypothesis that the tests in 6.7 must **prove**. I am not assuming how MySQL behaves.

1. **Preflight, no database writes.** Parse the bundle; reject unknown fields; check approvals, statuses and per-property rules; recompute every `measurement_hash` with `MeasurementHash` and compare it with the bundle's expected value.
2. **Exclusive run.** Take a named lock (`GET_LOCK`) so two runs cannot overlap; refuse if it is held.
3. **Transaction.** Switch auto-commit off and run **all** inserts on one connection in one transaction. Only DML is used; any DDL would end the transaction implicitly in MySQL, so none appears, and a test asserts it.
4. **Idempotent inserts by natural key.** Parents are found by slug, property key or DOI/arXiv id (no hard-coded ids). A measurement is found by `measurement_hash`. Row absent: insert. Row present and identical: skip. Row present and **different**: **abort the run**. The loader never updates, overwrites or deletes an existing row.
5. **Post-insert validation inside the transaction.** Run the four `SeedInvariants` rules and the bundle assertions (primaries per property, counts) on the uncommitted state.
6. **Commit or roll back.** Commit only if everything holds. Any error, conflict or failed check rolls the whole transaction back. Release the lock in all cases.

### 6.6 Validation rules (revised)

The earlier 16 rules were reviewed. **Removed:** the blanket rule rejecting zero values (replaced by R9), the fixture-hash rule as a loader rule (now a test), and the "full suite is green" item (now the test plan). **Kept and expanded:** hashes, source verification, publication status, primary selection, units and uncertainties, limit flags, foreign keys, duplicate prevention, idempotency and `SeedInvariants`.

| # | Rule |
| --- | --- |
| R1 | The bundle is well formed: unknown fields rejected; every reviewer-set field (`value_kind`, `evidence_label`, `verification_status`, `publication_status`, `limit_flag`, topic `evidence_label`) is present and explicit. No default is applied |
| R2 | Every topic, source and measurement has an `approval` record. Missing approval: refuse |
| R3 | **Status.** A published row is VERIFIED (the schema also enforces it); a source behind a published row, a listed topic source or an event source is VERIFIED. The loader never promotes a status. A row without an explicit status is rejected rather than defaulted, so appearing in the fixture or having a DOI cannot make anything VERIFIED |
| R4 | `SeedInvariants`: all four rules hold after the inserts, inside the transaction, and again on the committed database in a test |
| R5 | **Primary selection.** At most one current published primary per (topic, property) (the schema guard), and exactly the primaries named in the selection document. No eccentricity row exists |
| R6 | **Hash.** `MeasurementHash` recomputed from the row equals the bundle's expected hash and the stored hash; hashes are unique. An identical existing row is skipped; a different row with the same natural key aborts |
| R7 | **Units and uncertainties.** A numeric row has a non-empty unit; uncertainties are non-negative magnitudes (the archive's negative lower errors become their absolute value); the unit equals the property's canonical unit, or the bundle records an approved conversion and keeps `original_value` and `original_unit` |
| R8 | **Limit flags.** `UPPER` or `LOWER` implies both uncertainties are NULL. The archive's limit flag maps to the schema's `limit_flag`. A fixture-derived row that carries a limit flag (Gillon's eccentricity, although it is not seeded) is covered by a mapping test |
| R9 | **Value validity follows the property definition and the source, not a blanket rule.** Each property definition in the bundle declares a valid range and a zero policy, approved by the owner (for example, a zero radius, mass, period, semi-major axis, density, insolation or equilibrium temperature would be a missing-value placeholder for a planet and is invalid; a property for which zero is meaningful allows it). A blank source field must produce NULL, never 0 (tested with the fixture's blank cells). A zero that a source genuinely prints is accepted only where the property definition allows it |
| R10 | **Provenance fields.** `raw_sha256` and `retrieved_at` appear only on rows copied verbatim from the fixture and equal the fixture's SHA-256 and `retrievedAtUtc`; they are NULL on paper-sourced rows. `external_record_id` is NULL. `dataset_id` is NULL (no M5 table) |
| R11 | **Source identity and dates.** `SourceIdentity` accepts the DOI, arXiv id or URL; `published_on` agrees with its precision (the schema checks this too) and with the Crossref date recorded in the selection document |
| R12 | **Foreign keys.** Parents are found by natural key; a missing parent aborts the run; no id is hard-coded |
| R13 | **Duplicate prevention.** Unique slugs, property keys, DOIs, arXiv ids and hashes; a second run creates no row |
| R14 | **Idempotency.** A repeated run reports "no changes", and table counts and row checksums are identical before and after |
| R15 | **Scope.** The bundle contains only categories, property definitions, sources, topics, aliases, topic sources, events and measurements. No media, relationships or experiences, no draft rows, and no eccentricity measurement |
| R16 | **Append-only.** No existing row is updated or deleted by the seed; a conflicting existing row aborts the run |
| R17 | **Origin.** A row marked `fixture` equals the fixture field after sign normalisation; a row marked `paper` carries a non-empty reason and a location in the paper (the semi-major-axis uncertainty and density deviations from the archive are the known cases) |
| R18 | **Flyway untouched.** Applied versions remain `1` with nothing pending, and the `V1` checksum is unchanged |

### 6.7 Test plan

Tests run on a fresh MySQL Testcontainer migrated by Flyway (the same shared container the suite already uses), with the seed loaded by the test. The default application database stays empty, so the existing 249 tests are unaffected.

| # | Test | Proves |
| --- | --- | --- |
| T1 | Dry run against a migrated, empty database | Writes nothing; reports the plan |
| T2 | **First execution** | All approved rows inserted with the bundle's statuses; R3 to R17 hold |
| T3 | **Repeated execution** | Zero inserts; counts and checksums unchanged |
| T4 | **Duplicate handling** | An identical existing row is skipped; the same natural key with different content aborts and leaves the database unchanged |
| T5 | **Failure midway** | A run that fails after several inserts (an invalid row late in the bundle, and a wrapped connection that throws after N statements, passed in by the test) leaves **no** row from that run |
| T6 | **Rollback** | After T5 and after a dropped connection before commit, row counts and per-table checksums equal their state before the run. Consumed auto-increment values are expected, not a failure; the test records what MySQL actually does |
| T7 | **Existing data unchanged** | Pre-existing unrelated rows (and a pre-existing conflicting topic) are byte-for-byte unchanged after both a successful and a failed run |
| T8 | **Lock** | A second concurrent run is refused |
| T9 | **No automatic execution** | After the application context starts, the seed tables are empty and no seed class is a Spring bean |
| T10 | **Flyway unchanged** | Applied versions are `1`, none pending (assertions untouched) |
| T11 | **Statuses** | A row without an explicit status, a published but unverified row, and a source that is not VERIFIED are all rejected; a fixture row is never defaulted to VERIFIED |
| T12 | **Per-property validity** | A zero where the property definition forbids it is rejected; a blank fixture cell becomes NULL; a zero where the definition allows it is accepted |
| T13 | **Limit flags and units** | UPPER with an uncertainty is rejected; negative archive errors are stored as magnitudes; a unit mismatch without an approved conversion is rejected |
| T14 | **Hash and origin** | A wrong expected hash aborts; a `fixture` row that differs from the fixture aborts; the committed fixture's SHA-256 still matches its metadata |
| T15 | **End to end** | After seeding, `GET /api/v1/topics/trappist-1e` returns 200 with the approved key properties (no eccentricity), correct units, uncertainties, kind, label and reference, a correct `measurementCount`, `agreement` null where more than one row exists, and no entity or database id |
| T16 | Full suite | `./mvnw -B clean verify` is green |

### 6.8 Rollback procedure

| Situation | Procedure |
| --- | --- |
| **A run fails or is interrupted** | The transaction rolls back (to be proven by T5 and T6). Nothing to repair. Re-run the dry run to confirm the database is as before |
| **Wrong content found after commit, before anything is published to users** | Treated as published content: do not edit or delete. See the next row |
| **Corrections after publication** | **Forward-only**, using the existing rules: a corrected value is a **new** row that supersedes the old one (`superseded_by_id`), and a withdrawn value is marked `RETIRED`. A published value is never updated in place or deleted. Superseding or retiring a primary also has to clear its primary flag (the schema forbids a primary that is superseded). The rule "a row cannot supersede itself" is for the future publishing service (V1 cannot express it). The loader does **not** implement corrections now. If one is needed before M5's publishing service exists, it is a separate owner-approved correction bundle with only those narrow operations |
| **Local development database** | Recreating the local database (the Compose volume) is possible for a database that was never shared. It deletes local data and requires your confirmation at the time |
| **Shared or production database** | None exists until M8. Before then, backups and a restore test are M8 work. The seed is never applied to a shared database without the dry-run report being reviewed |

### 6.9 Kept separate (each needs its own approval and milestone)

| Not part of this plan | Where it belongs |
| --- | --- |
| Future Q17 curated-fact schema and its content | The Q17 decision. Its tables would be a genuine Flyway schema migration (the first `V2`), with its own assertion update |
| M5 multi-source ingestion, staging, review and publishing service | M5 |
| Media and video schema changes (for example an image class on video) | A separate schema decision |
| Frontend implementation | F3.4, F3.5, M6, M7 |
| Higgsfield assets, Three.js scenes | Their own milestones |

---

## 7. Remaining scientific decisions

| ID | Decision |
| --- | --- |
| S1 | Outcomes of checks P1 to P7 (and which rows pass) |
| S2 | Density: store the printed Agol value, and whether to approve an Earth mean density constant (and its source) so the Earth-density alternates can be stored |
| S3 | Ducrot radii as two band-specific rows |
| S4 | Agol's osculating period: omit, or store under a separately defined property |
| S5 | Per-property valid ranges and zero policy (rule R9), including inclination |
| S6 | `value_kind` and `evidence_label` for every row; unit vocabulary |
| S7 | Gaia distance: zero-point treatment (G2), the final value and wording (G8), where it lives (G7), and the constants (G6). The first bundle may omit distance |
| S8 | Topic metadata and publication for TRAPPIST-1e, the star, 1d and 1f (section 4) |
| S9 | `published_on` for each source (Crossref issued dates) |
| S10 | Which rows are marked VERIFIED, by whom and when |
| S11 | Confirmation of the retained alternates in section 3, including Hirano and the "retain with note" rows |

## 8. Owner action list

| # | Action |
| --- | --- |
| O1 | Inspect the Ducrot 2020 PDF: P1, P2 and the Table 4 values and footnote b |
| O2 | Inspect the Agol 2021 PDF or IOP tables: P3, P4, P5 and P6 |
| O3 | Inspect Gillon 2017 and Grimm 2018 for the alternates you keep (P7) |
| O4 | Approve section 3 (alternates and the eccentricity documentation) |
| O5 | Decide the scientific questions in section 7 |
| O6 | Approve the topic metadata in section 4 |
| O7 | Approve the revised architecture in section 6: a separate, explicitly executed, idempotent seed bundle; no Flyway data migration; Flyway assertions unchanged |
| O8 | Decide when, and by whom, any row is marked VERIFIED |

## 9. Owner decision (recorded 2026-12-01)

The owner **approved the revised architecture and plan in section 6**: a separate, version-controlled, explicitly executed, idempotent seed bundle; no Flyway data migration; Flyway schema-version assertions unchanged; no draft rows; one explicit transaction with the tests in 6.7.

**What this approval does and does not cover.** It approves the *design*. It does **not** approve any data row, status or topic text, and it does not mark anything VERIFIED. No row passes gates A to D (section 5.1) yet, so the real bundle stays empty until the owner completes the checks in section 1, the alternates in section 3, the metadata in section 4 and the decisions S1 to S11 in section 7. Only the loader and its tests, exercised with a clearly synthetic test bundle, could be built before then, and that implementation needs its own go-ahead and branch.

## 10. What was not done

No V2 migration, SQL seed file, Java code, DTO, API or database change. No seed inserted, no DRAFT record created, no measurement or source marked VERIFIED, no status changed. Nothing committed or pushed.
