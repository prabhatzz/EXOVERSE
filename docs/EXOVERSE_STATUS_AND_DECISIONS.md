# Exoverse — Project Status and Decision Log

**Updated:** 20 December 2026. This version replaces the uncommitted version of 19 December 2026; the 15 December 2026 version is kept unchanged in `stash@{0}`. Section 7 lists what changed. This is the single status page and the one consolidated list of open decisions. It is an index, not a source of truth: decisions stay recorded where they already live (listed below), and this file points to them rather than repeating them. Statuses were checked against the Git history on 20 December 2026.

## 1. Where decisions are recorded

| Kind | Where |
| --- | --- |
| Requirements decisions C1 to C22 | SRS v2.0, section 13. C21 records the visual-classification and companion decisions that are in the tracked documents (O1 to O3, O7, O8, VIS-C5, VIS-C9, Q-H, Q-M); C22 records B-J4 and milestone M18 |
| Architecture decisions D1 to D28 | Blueprint v0.3 (D1 to D16), Blueprint v0.4 section 8.3 (D17 to D28) |
| Visual and interaction decisions VIS-D11 to VIS-D20, K1 to K7, O1 to O9, VIS-C1 to VIS-C11 | Decision log: section 2 of `Exoverse — Visual and Interaction Specification.md` v0.3. **It is not in `docs/`.** It is held in `stash@{0}`, and by the owner's decision of 19 December 2026 it is not restored until its companion amendments (the performance document, the TRAPPIST-1e Visitor Plan and `UI_UX_REFERENCE.md`) are reconciled. Its review status stays pending. The decisions already recorded in tracked documents are listed in SRS C21 and Blueprint v0.4 D27, and defined in Visual Guide sections 1.1, 14.3, 14.5, 14.6 and 16 and Homepage Breakdown sections 3, 6 and 10 |
| Future-exploration owner decisions H1 to H4, H3-S, H3-L, N1a, H5a | `docs/content-research/future-exploration/CONSOLIDATED-OWNER-REVIEW.md` §2 (locked record); N1a and H5a are quoted in `DECISION-REVIEW.md` §2. H3 was amended on 19 December 2026; H1's authoritative wording, H3-S and H3-L were recorded on 20 December 2026. That folder is research, not approved for publication |
| Owner decisions (20 December 2026) | **M18:** a new Release 2 milestone, M18 Wormhole illustrative prototype; Release 2 is now M9 to M18; its exit check is the one written for the prototype on 19 December 2026 (SRS amendment of 20 December 2026, §12, C22; Blueprint v0.4 §7.1, D28, Q18 answered; `CLAUDE.md`). Its experience type is **not approved** (only `PLANET_VIEWER` is approved), and no topic content, evidence label, visual class, schedule or implementation is approved by it.<br>**H1 wording:** the owner's original approval of 16 December 2026, quoted word for word; the existing rules and H2 recorded separately.<br>**H3-S** (scope only): Branching's rescoped THEORETICAL subject (`branching-timelines.md` Part B §1a).<br>**H3-L** (conditional): one short sentence about the Cosmological Multiverse, worded as a hypothesis, may appear on the THEORETICAL Branching page only if P2 is answered HYPOTHESIS; until then, plain text only.<br>**P9, visual classification:** `CLAUDE.md` lists the four visual classes, "Hypothetical" as a qualifier rather than a class, and backend-owned classification. The audio kind is deferred (E2 below).<br>**E1:** the batch-1 README's superseded note on the Branching row is kept, and its link target (CONSOLIDATED) is committed with it.<br>**E2:** the P9 audio deferral covers only adding the audio kind to `CLAUDE.md` (specification restoration step 4). The audio amendments that record VIS-D13, VIS-D15 and O5 are restored in restoration step 1 (section 4) |
| Owner decisions (19 December 2026) | B-J4, option A: the wormhole illustrative prototype is Release 2 (SRS C22, Blueprint v0.4 D28). H3 clarification: "Branching Timelines & Alternate Realities is a theoretical concept, not an ordinary SPECULATIVE topic", with three distinct subjects (Branching, Many-Worlds Interpretation, Cosmological Multiverse), each a separate ordinary topic; INC-MW and INC-CM are answered by it. The specification is not restored until its companion documents are reconciled, and is restored in the approved order (section 3) |
| Earlier owner decisions (15 December 2026) | VIS-C9 (a companion outside the visualization leaves its class unchanged), VIS-C10 (cinematic black-hole direction), VIS-C11 (M4 homepage skeleton, M7 cinematic homepage) |

## 2. Status

| Milestone | Status | Evidence |
| --- | --- | --- |
| M0 to M2 | Done, with one gap | Repository, React app, Spring Boot, Flyway (V1, V2), CI workflows (backend, frontend, branch policy). Gap: Compose runs MySQL only (`infrastructure/docker/docker-compose.yml`; Visitor Plan C2, C4) |
| M3 vertical slice | Cards F3.0 to F3.6 merged (PRs to #36). **Exit gate not yet met** | The Playwright end-to-end tests (`frontend/e2e/`, first added in `d17205a`) pass locally against the real backend and MySQL: 5 passed on 19 and 20 December 2026. Still missing: CI does not run them (`.github/workflows/frontend-ci.yml` has no end-to-end job), and Compose runs MySQL only, so the clean `docker compose up` demo with the network disconnected cannot run (Visitor Plan C2, C4) |
| M4 Explore and graph | **In progress. Exit gate not met** | **Merged into `develop`, 15 December 2026:** the homepage skeleton with a static placeholder hero and the categories API (`d17205a`) and the Explore page with the topic list API (`9ac02d7`), both through PR #37; the bounded graph expansion API (`2279c59`, PR #38); the content curation checklist and source validation (`ec36d43`, PR #39).<br>**Merged into `develop`, 20 December 2026, through PR #41 (merge commit `5277610`):** accurate seed-loader commit outcome and canonical source identifiers (`b1d5c85`); a cap on Vitest workers (`f41e8d5`); expanding a related topic's own connections (`380eba7`); a 400 for a parameter that names nothing (`64fedbf`); the Explore evidence-label filter, with a 400 for an unknown collection (`7575945`). Validation of that commit on 20 December 2026: backend `mvnw clean verify`, 800 tests, 0 failures; Vitest, 155 passed; type check and production build passed; Playwright, 5 passed.<br>**Committed on `feature/m4-content-research-batch-1`, not yet merged:** the M4 batch-1 candidate research dossiers, not approved and not published (`0b872f9`).<br>**Not done:** the first ten published topics. No topic seed bundle is committed (`backend/seed/` holds only READMEs), so the exit gate ("Explore and graph criteria pass; 10 topics published", Blueprint v0.3 section 11) is not met. The graph API (PR #38) is not yet used by the frontend; the related-topic expansion uses `/topics/{slug}/related` |
| M5 to M8 | Not started | No M5 ingestion work in the history |
| Working tree | Uncommitted documentation | The four project documents (amendments of 16, 19 and 20 December 2026), `CLAUDE.md` (P9 visual classification, M9 to M18), the TRAPPIST-1e Visitor Plan (M9 to M18), this file, the batch-1 README (one line) and `docs/content-research/future-exploration/` (untracked research, not approved) |
| Concept canvas | As of 15 December 2026; not re-checked | Artifact "Exoverse concept mockup", corrections C-1 to C-7 applied 15 December 2026 |

## 3. Open decisions (consolidated)

Only items that need an owner decision are listed. Each has a "needed by" point; nothing here blocks work that does not depend on it. Rows marked *(15 December 2026)* have not been re-checked since that version. IDs Q-A to Q-U are defined in section 13 of the unrestored specification.

| ID | Decision needed | Needed by | Proposed resolution (not approved) |
| --- | --- | --- | --- |
| M18 experience type | Which experience type M18 uses. Only `PLANET_VIEWER` is approved (batch-1 README); a new type needs its own owner decision together with an approved experience. The M18 milestone approval (20 December 2026) does not approve one | Before any M18 design or schema work | — |
| Specification restoration | The order is approved (recorded 20 December 2026), as one step at a time, each with owner approval: (1) the remaining four-document `stash@{0}` amendments, including the audio amendments (E2), with the stash's Blueprint Q18 and Q19 renumbered Q19 and Q20 and the premature "Matches" rows of Blueprint §8.6 removed; (2) the companion documents (performance document, Visitor Plan, `UI_UX_REFERENCE.md`); (3) the specification restored with its review status still pending, its section 17 corrected, then listed in `CLAUDE.md`; (4) the audio kind in `CLAUDE.md`. Planned as a separate pull request. **Open:** how to treat passages of the specification that later decisions superseded (Q-N wormhole placement, now B-J4 and M18; "M9 to M17"; the Branching text written before H3) | Step 3 | Keep those passages and add a dated reconciliation note that lists them, rather than rewriting them |
| AD-1 Parallel workstreams | Whether Release 1 work may run as three parallel workstreams, which would amend `CLAUDE.md`'s "one milestone at a time" | Before any parallel work starts | — (unresolved) |
| AD-2 M5 data path | Whether Blueprint v0.3 D11's Flyway data migration for M5 is replaced by reviewed seed-bundle exports | M5 planning | — (unresolved) |
| M3 exit (AD-3) | How the rest of the M3 gate is met, and whether the Compose and end-to-end CI closure moves earlier than planned: the end-to-end tests in CI and the clean Compose demo (backend and frontend services) | Before M3 is declared closed | *(15 December 2026)* Record both with the Compose services (Visitor Plan C2, C4; M8), or add a MySQL service to frontend CI earlier. Unresolved |
| Future-exploration content | P2 (Cosmological Multiverse label), R2.2 (Many-Worlds label), COPY-* (including the Branching redraft for the H3-S scope), IDENT-*, aliases (H11), edges, R10.2, F-01, and every other pending field in CONSOLIDATED; source verification is the owner's and none is done | Before any of that content is seeded | See CONSOLIDATED and DECISION-REVIEW. Nothing there is approved for publication |
| O4 basis | *(15 December 2026)* The black-hole scene's documented basis: each element computed, approximated or stylized, including whether Doppler brightening is shown | Before the M6 black-hole class is assigned | — (scientific content, owner review) |
| Art provenance | *(15 December 2026)* How the astronaut artwork is produced and licensed (commissioned, owner-made, AI-assisted or stock; Blueprint v0.3 D7). AI-assisted art must be marked | Before any companion art is produced (M7) | — |
| Q-U | *(15 December 2026)* Which companion appearances and spatial transitions Release 1 builds | M6 and M7 planning | — |
| HB-Q2 | *(15 December 2026)* Which topics are featured on the homepage | M4 | — |
| Q10 | *(15 December 2026)* Content taxonomy (SRS) | M4 categories | The seven approved collections are the intended M4 categories (owner instruction, 15 December 2026). The endpoint lists whatever categories the seed holds; no approved seed bundle exists yet, so no collection rows exist outside tests |
| CLAUDE.md sources | *(15 December 2026)* Whether to list `UI_UX_REFERENCE.md` and the TRAPPIST-1e Visitor Plan as source documents (the specification names both as base documents) | Any time | — |
| M6 data | *(15 December 2026)* Q-A decorative elements, Q-B Hypothetical storage, Q-F hosting before M8, Q-K poster in bundle v2 | M6 planning | See specification §13 |
| M7 | *(15 December 2026)* Q-C sound scope, Q-J audio metadata, Q-S ⌘K and VIS-C1 scope, Q-L/HB-Q5 featured plates, V3 display type, V5 ember accent, HB-Q3, HB-Q4 | M7 planning | See specification §13, Visual Guide §16, Breakdown open questions |
| Later | *(15 December 2026)* Q-D, Q-E (M12), Q-G (L4), Q-I (M5); SRS Q7 to Q11; Blueprint v0.4 Q12 to Q17 (Q18 answered 20 December 2026); Visual Guide VG-Q4 to VG-Q7 | Their milestones | See the owning documents |

## 4. Known documentation gaps

- **Audio (E2, 20 December 2026).** The audio amendments that record the owner decisions VIS-D13, VIS-D15 and O5 of 12 December 2026 (SRS FR-08 audio and FR-33; Visual Guide §14.8 and its sound rules; the related rows in the SRS, Blueprint v0.4, Homepage Breakdown and performance document) are still only in `stash@{0}`. They are restored in specification restoration step 1. Until then, the tracked documents state no audio requirements.
- **Audio kind, temporary mismatch.** From restoration step 1 until step 4, the SRS and Visual Guide will name the audio kind (recording, sonification, composed) as a separate classification while `CLAUDE.md`'s scientific-honesty list does not. This is known and deliberate (E2); it ends when step 4 adds the audio kind to `CLAUDE.md`.
- **Specification references.** SRS C21 and the Visual Guide's amendments of 16 and 19 December 2026 refer to the specification as not yet committed. That stays true until restoration step 3, which updates them.

## 5. Fixes outside the planned scope

- **Search suggestion click (F3.4), fixed 15 December 2026.** In a real browser, clicking a suggestion did nothing: pressing the mouse blurred the input, which hid the list before the click landed. Keyboard selection was unaffected, and jsdom did not reproduce it. The new end-to-end test found it. Fix: the list keeps focus in the input on mouse down; a unit test covers it.

## 6. Roadmap guard

- **M4:** functional homepage skeleton (VIS-C11; merged), Explore with collection and evidence filters (merged), categories, graph, curation checklist, first ten topics.
- **M6 (Release 1):** Planet Viewer and Black Hole Visualization with the observatory chrome (VIS-C3).
- **M7:** cinematic homepage, final astronaut artwork, choreography, polish.
- **Release 2 (M9 to M18):** Exoplanet Finder (M12, v2 in M14), Mars Terrain (M15), Spacecraft Anomaly (M16); the wormhole illustrative prototype (M18, approved 20 December 2026; experience type not approved).
- **Later:** multiverse simulator, branching timeline / What If, Asterion, Propulsion Lab.

## 7. Changes

**Since the 19 December 2026 version (20 December 2026):**
- **Section 1:** the owner decisions of 20 December 2026 added (M18, H1 wording, H3-S, H3-L, P9 visual classification, E1, E2); C22 now also records M18.
- **Section 2:** M4 updated for PR #41 (merged 20 December 2026); the batch-1 dossiers remain unmerged; the graph API's frontend use recorded; the working-tree row updated.
- **Section 3:** B-J4 / Q-N, H1 wording, H3-S, H3-L and P9 removed as decided; the M18 experience type, the unresolved architecture decisions AD-1 and AD-2 (AD-3 joins the M3 exit row) and the pending future-exploration content added; the specification row now records the approved order and its one open point.
- **Section 4 (new):** the audio documentation gap and the temporary audio-kind mismatch (E2).
- **Section 6:** Release 2 is M9 to M18.

**In the 19 December 2026 version (since 15 December 2026):**
- **Section 1:** C22, D28, the future-exploration record and the specification's restoration status added. "C21 holds every visual decision by ID" corrected: in the tracked SRS, C21 holds only the decisions recorded in tracked documents.
- **Section 2:** M4 statuses taken from the Git history; the merged and the unmerged M4 work separated; the planet-viewer demo recorded as committed; the M3 end-to-end tests counted.
- **Section 3:** Q-N decided as B-J4 (its milestone stayed open); four open items added (H1 wording, H3 form and scope, P9, specification restoration); Blueprint questions extended to Q18.
- **Section 5 (now 6):** the wormhole moved from Later to Release 2.
- **Second update, 19 December 2026:** the H3 structure recorded (three separate topics; INC-MW and INC-CM answered); H3 form and scope replaced by H3-S and H3-L; proposed resolutions added for B-J4, H1, P9 and the specification. Blueprint Q18 stated that Release 2 is decided and only the milestone is open.
