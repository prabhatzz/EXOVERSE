# M4 Content Batch 1: Research Dossiers (index)

**Status:** research and editorial proposals for owner review. Documentation only. No seed JSON, migration, code, API or published content was created, and nothing was committed or pushed.

**Prepared:** 2026-12-15, on branch `feature/m4-content-research-batch-1`, after the M4 Content Curation Checklist (`docs/M4_CONTENT_CURATION_CHECKLIST.md`).

**Updated (same day):**
- Part A visitor text rewritten for zero-knowledge visitors.
- The findings of `REVIEW-trappist-1-and-1e.md` addressed.
- A future exploration vision added (proposals only).
- The audit is in [VISITOR-EXPERIENCE-CONTENT-AUDIT.md](VISITOR-EXPERIENCE-CONTENT-AUDIT.md).

**Method (approach A, approved by the owner):** sources were verified **at abstract level**. Each was checked through at least one of these:
- the arXiv API, for the abstract and the journal reference arXiv lists;
- Crossref `/works`, for the DOI, title, authors, journal and issued date;
- the official NASA or ESA page, fetched directly.

No full paper text was read. The TRAPPIST-1e and TRAPPIST-1 dossiers reuse the existing verification documents for all measurements. Three candidate JWST sources found during the TRAPPIST review (C1 to C3) are listed there, **unapproved**.

## Visitor content approach (owner direction, 2026-12-15)

**Goal:** make Exoverse feel like an exciting journey through the universe, not a science textbook. The visitor text is written for people with **no science background**; it should be intelligent, cinematic and accessible, never childish or inaccurate.

This follows the pending UI/UX principle "Simple by default. Scientific depth on demand." (`docs/UI_UX_REFERENCE.md`, "Visitor-First Topic Pages").

**How each dossier is organised**

| Part | Audience | Contents |
| --- | --- | --- |
| **Part A: Visitor content** | Visitors | Hook, then: What is it? · Why is it fascinating? · How does it work? · What do we know? · What don't we know? · Explore further |
| **Part B: Curator notes** | Owner and reviewers only | Topic metadata; a **claim check** for every visitor sentence; writing notes, **visual storytelling proposals** and **future exploration paths**; evidence label; research status; facts with uncertainties; sources and what each supports; uncertainties; relationships; owner decisions. All earlier research is kept |

**Writing rules used in Part A**

- Everyday English, short paragraphs, questions and analogies. Sections are only as long as they need to be.
- **Every unfamiliar term is explained where it first appears.** Examples: exoplanet, light-year, red dwarf, atmosphere, transit, habitable zone, galaxy cluster, black hole, event horizon, spacetime, quantum entanglement, absolute zero.
- No equations, symbols or paper titles, and at most one line of history.
- Rounded numbers only, and **each number appears once** (in "What do we know?"). Exact values with uncertainties stay in Part B, which on the site corresponds to the collapsed "Explore the Science" section.
- "Imagine…" passages are always framed as imagination. Fiction gets its own "In fiction vs. in science" box.
- Theories, hypotheses and speculation are named as such in the sentence itself ("a hypothetical tunnel", "a popular idea", "speculation"). The evidence label alone is not relied on.
- "Explore further" links **only to topics in this batch**. The SRS shows only destinations that exist. Future paths are recorded in Part B §4.

**Claim-check types**

| Type | Meaning |
| --- | --- |
| **S** sourced | Stated in a listed source |
| **C** candidate-only | Rests only on a CANDIDATE source found in review (C1 to C3), which is **not approved**. The dossier says what to remove if it is rejected |
| **D** derived | Calculated from a sourced value (for example "about five times", or a light-year conversion). Needs a reviewed rule or constant |
| **A** analogy | Explains something; makes no factual claim |
| **T** term definition | A standard definition (light-year, exoplanet…). **One approved glossary source** would cover them all |
| **G** general background | Believed correct, but no source was read. **Must be sourced or cut before publishing** |
| **E** editorial framing | Wording required by Exoverse's honesty rules, or clearly labelled imagination |
| **F** fiction | A statement about how fiction portrays something |

## Labels used in every dossier

| Label | Meaning here |
| --- | --- |
| **CANDIDATE** (source) | The identifier (DOI, arXiv ID or URL) resolves to the work named, and the claim recorded under "supports" appears in its abstract or on the page. **It is not reviewed or approved.** It is not the database status `VERIFIED`. Every source in this batch is CANDIDATE. |
| **PROPOSED** (text and labels) | A draft for the owner: the Part A visitor text, the evidence label, research status and relationships. None of it is approved. |
| **Abstract** | What a source "supports" comes from its abstract only. The full text may qualify it. |
| **Metadata only** | Only Crossref metadata was checked; what it supports is limited to its title. |
| **Official page** | Read directly from the NASA or ESA page on 2026-12-15 (or earlier in this session). Pages change, so record the retrieval date when it is approved. |
| **NOT VERIFIED** | The identifier could not be confirmed. Do not use it until it is checked. |

**Numbers.** A number appears only when a source states it, or when it is derived from one (marked D). Uncertainties are kept in Part B. No number here is approved as a measurement, and none may be seeded without the checks in `docs/M4_CONTENT_CURATION_CHECKLIST.md`.

## Topics

| # | Topic | Proposed slug | Approved collection | Proposed evidence label | Proposed research status | File |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | TRAPPIST-1e | `trappist-1e` | `exoplanets-life` | Observed | **Under investigation** (needs C2 and C3 approved; otherwise `NONE`) | [trappist-1e.md](trappist-1e.md) |
| 2 | TRAPPIST-1 (host star) | `trappist-1` | `stars-galaxies` | Observed | `NONE` | [trappist-1.md](trappist-1.md) |
| 3 | Proxima Centauri b | `proxima-centauri-b` | `exoplanets-life` | Observed | `NONE` | [proxima-centauri-b.md](proxima-centauri-b.md) |
| 4 | K2-18 b | `k2-18-b` | `exoplanets-life` | Observed (planet); biosignature claim is disputed | Under investigation (S16, S17) | [k2-18-b.md](k2-18-b.md) |
| 5 | Dark matter | `dark-matter` | `cosmic-mysteries` | Owner decision (recommended: Established, with "nature unknown" in the text) | Under investigation (S8, S6) | [dark-matter.md](dark-matter.md) |
| 6 | Fermi paradox | `fermi-paradox` | `cosmic-mysteries` | Owner decision (the scale fits poorly) | `NONE` | [fermi-paradox.md](fermi-paradox.md) |
| 7 | M87* | `m87-black-hole` | `black-holes` | Observed | `NONE` | [m87-black-hole.md](m87-black-hole.md) |
| 8 | Wormholes | `wormholes` | `multiverse-theory` | **Theoretical** (required) | `NONE` | [wormholes.md](wormholes.md) |
| 9 | Big Bang and the origins of the universe | `big-bang` | `universe-origins` | Established (inflation is a hypothesis in the text) | Under investigation (S10, S8) | [big-bang.md](big-bang.md) |

- Slugs are proposals, following `^[a-z0-9-]{1,120}$`.
- Collections are the seven owner-approved names and slugs, used as they are; there is no category seed data.
- **Not every collection has a topic in this batch.** `future-spacecraft` has none, after Dragonfly was removed at the owner's request.
- Evidence label and research status are separate fields (SRS FR-04, FR-32).

## Future exploration vision (PROPOSALS: nothing here is a topic, an experience or a roadmap change)

The owner wants Exoverse to let visitors explore five dimensions side by side, kept scientifically distinguishable:
1. the universe we have observed;
2. the mysteries still being investigated;
3. theoretical possibilities from physics;
4. futuristic technologies for extraordinary journeys;
5. hypothetical realities that remain unproven.

The nine batch topics cover 1 to 3. Themes 3 to 5 need their own topics and experiences. **None below has been researched or sourced. Each needs owner approval, then its own dossier, before any text is written.**

### What form each idea should take

Not every concept becomes a topic. Existing constraints apply:
- an experience links to topics through `experience_topic`;
- each topic may have **at most one published experience**;
- the only approved `experienceType` is **`PLANET_VIEWER`**, and a new type needs owner approval together with an approved experience;
- the owner's 2026-12-12 decisions make the "Journey" layer a long-term ambition that needs a Blueprint amendment;
- no orbital positions may be invented; authoritative sources are needed first.

| Idea | Best form | Collection | Likely label (after sourcing) | Roadmap |
| --- | --- | --- | --- | --- |
| Interstellar travel and the distances between stars | Concept topic, plus a later journey experience | Future Spacecraft & Space Travel | Established (distances); Speculative (crewed travel) | Topic: a future batch. Experience: later |
| Near-light-speed travel | Concept topic | Future Spacecraft & Space Travel | Established physics; Speculative craft | Future batch |
| Time dilation | Scientific concept topic, plus a later "approach light speed" experience | Multiverse & Theoretical Physics | Established | Future batch; experience later |
| Antimatter propulsion | Speculative technology topic | Future Spacecraft & Space Travel | Theoretical or Speculative | Future batch |
| Generation ships | Speculative technology topic; later the **Asterion** experience (fictional, speculative, as already in the SRS) | Future Spacecraft & Space Travel | Speculative | Topic: future batch. Asterion: "later" (SRS §11) |
| Warp drives | Theoretical concept topic | Future Spacecraft & Space Travel (or Multiverse & Theoretical Physics) | Theoretical (a mathematical concept), **never operational** (SRS §2) | Future batch |
| Faster-than-light travel | Concept topic | Multiverse & Theoretical Physics | Speculative; say plainly that it is not possible as far as current physics knows | Future batch |
| Intergalactic travel | Concept topic | Future Spacecraft & Space Travel | Speculative | Future batch |
| Long-duration spaceflight | Concept topic | Future Spacecraft & Space Travel | Established (what is known); Speculative (generations-long) | Future batch |
| Wormhole-based travel | Part of the existing **Wormholes** topic; later a theoretical visualisation | Multiverse & Theoretical Physics | Theoretical | Experience release unresolved (SRS R1 "may" against Blueprint v0.3 R2 "should") |
| Time travel | Theoretical concept topic | Multiverse & Theoretical Physics | Theoretical or Speculative | Future batch |
| Higher dimensions | Theoretical concept topic | Multiverse & Theoretical Physics | Theoretical or Hypothesis | Future batch |
| Parallel universes and the multiverse | Theoretical topic | Multiverse & Theoretical Physics | Hypothesis or Speculative; **never established** | Future batch |
| The Many-Worlds interpretation | Theoretical topic | Multiverse & Theoretical Physics | Owner decision: it is an *interpretation* of quantum mechanics, which the label scale doesn't fit well | Future batch |
| Branching timelines and alternate realities | **Flagship theoretical-exploration topic**, plus a later What If experience | Multiverse & Theoretical Physics | Speculative for alternate realities; fiction marked separately *(superseded 19 December 2026: the owner clarified that it is a theoretical concept, labelled THEORETICAL, with Many-Worlds and the Cosmological Multiverse as separate topics; see [future-exploration H3](../future-exploration/CONSOLIDATED-OWNER-REVIEW.md#locked-record--no-response-fields))* | Future batch; experience later |
| Falling into a black hole | Experience, building on the M6 stylised black-hole visualisation | Black Holes & Extreme Objects | Established physics; the scene is a visualisation | M6 visualisation as planned; journey later |
| Habitable zone | Concept topic | Exoplanets & Search for Life | Established | Future batch |
| Search for alien life and technosignatures | Topic | Exoplanets & Search for Life | Mixed (searches Observed; results none) | Future batch |
| Dark energy | Topic | Cosmic Mysteries or Universe & Origins | Owner decision | Future batch |
| Neutron stars and other extreme objects | Topics | Black Holes & Extreme Objects | Observed | Future batch |

### Branching timelines and alternate realities (owner's major interest)

Proposed place: **Multiverse & Theoretical Physics**, as a flagship theoretical-exploration topic (later with a What If experience).

The topic must keep **four different ideas apart**, because they are often confused:

| Idea | What it is | How Exoverse would present it |
| --- | --- | --- |
| 1. **Fictional branching timelines** | Storytelling. In Marvel's *Loki* series, for example, a timeline splits when events change, and an organisation polices the branches | Only inside an "In fiction" box, as a way into the idea. Nothing in it (its organisation, its rules for branching, other versions of a person) is presented as science. *(The owner allowed* Loki *as a fictional reference, 2026-12-15.)* |
| 2. **The Many-Worlds interpretation** | One interpretation of quantum mechanics. It is a way of reading the maths, not a separate observed phenomenon | Explained as one interpretation among several, with no evidence that distinguishes it observationally (to be sourced) |
| 3. **Cosmological multiverse hypotheses** | Ideas from cosmology (for example, some versions of inflation) in which our universe could be one of many | Labelled Hypothesis or Speculative; no direct evidence (to be sourced) |
| 4. **Speculative alternate realities** | Open "what if" ideas, such as travelling between realities or meeting another version of yourself | Labelled Speculative; framed as questions, never as possibilities science supports |

Visitor questions the topic could answer, each needing sources:
- What if a single event created multiple timelines?
- What does Many-Worlds actually say?
- Is there any evidence for parallel universes?
- Could two timelines interact?
- How does time travel relate to branching timelines?

### Futuristic spacecraft and extraordinary travel (owner's major interest)

Proposed place: **Future Spacecraft & Space Travel**, as a group of concept topics rather than a catalogue of existing missions:
- near-light-speed craft;
- interstellar and intergalactic travel;
- antimatter propulsion;
- generation ships;
- warp drives;
- long-duration flight.

Each topic should separate four layers explicitly: what is possible today, what established physics allows, what is theoretical, and what remains science fiction.

Visitor questions they could answer:
- What happens close to the speed of light?
- How would time pass for astronauts?
- Could humans reach another star?
- What would a generation ship look like?
- Could antimatter power a spacecraft?
- Could a warp drive reach other galaxies?

### Experience concepts (later; not commitments)

| Concept | Purpose | Visual class (on this branch: SRS FR-08 image class) | Constraint |
| --- | --- | --- | --- |
| Journey to the stars (Sun → Proxima → TRAPPIST-1) | Feel interstellar distance | Scientific visualisation (real positions and distances only) | New type; VERIFIED distances; uses one slot each on `trappist-1` and `proxima-centauri-b` |
| Approach the speed of light | Show time dilation and how a fast traveller would see the sky | Scientific visualisation of established physics | Needs a time-dilation topic and sources |
| Explore a hypothetical wormhole | Theoretical picture of a spacetime shortcut | Scientific visualisation of a mathematical model, with a "Hypothetical" caption | Release disputed (see decision 9) |
| Branching-timeline explorer | See how a "what if" splits | Illustration with "Hypothetical" and "Fiction" captions | Needs the branching-timelines topic |
| Hypothetical parallel universe | Imagine "another version" of a universe | Artist's impression, "Hypothetical" | Needs the multiverse topic |
| Black-hole environment | What gravity does to light | Planned M6 stylised visualisation; its class is undecided until its basis is documented | M6 as planned |
| Generation ship | Life across generations | Artist's impression (Asterion: fictional, speculative) | SRS: later |

**Visual honesty:**
- Every visual must say what it is: an actual observation, a scientific illustration or visualisation, a mathematical visualisation, a hypothetical scenario, an artist's impression or a fictional depiction.
- On this branch the SRS lists three image classes (observation, scientific visualisation, artist's impression). The four-class model with a "Hypothetical" qualifier is recorded in the pending Visual and Interaction Specification, which is not on this branch.
- **Fiction has no class in either model** (decision 6).

## Decisions for the owner (across topics)

1. **Candidate sources C1 to C3** (TRAPPIST-1e and TRAPPIST-1): approve or reject them. Much of the new TRAPPIST text depends on them; each dossier says what to remove if they are rejected.
2. **TRAPPIST-1e research status:** Under investigation (on C2 and C3), or `NONE`.
3. **Derived visitor values and rounding:** "about 1,800 times", "one-eighth", "9%", "about 70%", "two-thirds", "about five times" (dark matter), "4.2 light-years". Plus the held-back TRAPPIST-1e line "its star would look about four times wider" (≈4.08 ± 0.06).
4. **Evidence labels for topics that are not claims:** the Fermi paradox (a question) and dark matter (existence and nature have different support). No label is forced; each dossier gives options.
5. **Relationship vocabulary and labels** (proposals; see the table below).
6. **How fiction is marked:** the "In fiction vs. in science" box, separate from evidence labels and visual classes.
7. **One glossary source** to cover every term definition (T), and one sourcing pass for general-background sentences (G).
8. **Where the six visitor sections are stored.** The `topic` table has only `short_description` and `long_description`. FR-03 also asks for "what is known" and "what remains unknown", with no fields for them; this is Blueprint Q17's open question. Options:
   - (a) the hook in `short_description`, and the six sections as structured text in `long_description`;
   - (b) a schema change, with its own approval and milestone.

   Nothing was changed.
9. **The wormhole experience's release:** SRS FR-07 (R1, "may") conflicts with Blueprint v0.3 (Release 2, "should").
10. **The future exploration vision:** which concept topics come first, and in which batch. Branching timelines and the spacecraft concept topics are the owner's stated priorities.
11. **Experience strategy:** TRAPPIST-1e keeps its single slot for the M6 planet viewer; one combined "Journey to the stars", or separate journeys; any new experience type.
12. **NASA catalogue pages are not measurement sources.** The Proxima b page contradicts itself; the K2-18 b page says "super Earth" where the peer-reviewed sources say sub-Neptune.

**Resolved since the first draft:**
- Dragonfly and Titan removed (owner).
- Naming Marvel's *Loki* is allowed **as a fictional reference** for branching timelines (owner, 2026-12-15).

## Findings that block or limit use

| Item | Topic | Status |
| --- | --- | --- |
| Hart 1975 (QJRAS 16, 128), often cited for the Fermi paradox | Fermi paradox | **NOT VERIFIED.** The ADS record could not be reached. Excluded. |
| arXiv:2312.01183, returned by a search as an M87* result | M87* | **Wrong identifier** (a surgical robotics dataset). Dropped. |
| K2-18 b dimethyl sulfide (DMS) | K2-18 b | **Disputed.** Never present it as detected or as evidence of life. |
| 2022 "wormhole on a quantum processor" | Wormholes | A quantum simulation, not a physical wormhole; disputed. |
| NASA percentages for dark matter and dark energy | Dark matter | Rounded, without uncertainties. Cite Planck 2018 for numbers. |
| M87* mass | M87* | Stellar- and gas-dynamical estimates differ by about a factor of two. |
| TRAPPIST-1 distance | TRAPPIST-1 | CANDIDATE only; withheld from Part A until VERIFIED. |
| Multiverse line (Big Bang) | Big Bang | **Removed from Part A:** no multiverse source has been read. |

## Proposed relationships (all placeholders)

Each edge needs an approved type (with `code`, `label` and an explicit `inverseLabel`), an explanation, an explicit `displayPriority` and a VERIFIED source. Both topics must be PUBLISHED. An edge is **stored once**: a reciprocal edge with the same type is rejected. The graph API returns the stored direction with the type code.

| Stored edge (from → to) | Type (placeholder) | Proposed `label` / `inverseLabel` | Basis (CANDIDATE source) | Strength |
| --- | --- | --- | --- | --- |
| `trappist-1e` → `trappist-1` | `ORBITS` (Blueprint example) | "Orbits" / "Host star of" | Gillon 2017 / Agol 2021 | Direct |
| `proxima-centauri-b` → `trappist-1e` | `SIMILAR_TO` | "Similar to" / "Similar to" (symmetric, stated twice) | Each one's discovery paper | Comparison |
| `k2-18-b` → `proxima-centauri-b` | `SIMILAR_TO` | as above | Their discovery papers | Weak; owner call |
| `k2-18-b` → `fermi-paradox` | `RELEVANT_TO` | "Relevant to" / "Relevant to" | Madhusudhan 2023 and the 2025 rebuttals | Thematic; must not imply life was found |
| `dark-matter` → `big-bang` | `CONSTRAINED_BY` | "Measured through" / "Helps measure" | Planck 2018 VI | Direct |
| `m87-black-hole` → `wormholes` | `RELEVANT_TO` | as above | Maldacena & Susskind 2013 | Theoretical link only; M87* is not a wormhole |

**Corrected in this pass:** both `SIMILAR_TO` edges had been listed as outgoing from two dossiers each. Every dossier now marks the non-stored side as "inverse view only".

## What was not done

- No seed JSON, migration, backend, frontend or API change. No new dependency.
- No experience or experience type created.
- Nothing published, committed or pushed.
- No source read in full text; no measurement or candidate source approved.
- No new topic added; Dragonfly and Titan not reintroduced.
- The two Git stashes were not touched.
