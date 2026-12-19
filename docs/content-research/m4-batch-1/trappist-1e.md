# TRAPPIST-1e: research dossier

**Status:** for owner review. All sources CANDIDATE; all text and labels PROPOSED. **No new measurements.** Measurements come only from the existing records below. Three CANDIDATE sources found during the review (`REVIEW-trappist-1-and-1e.md`) are listed in §8.1 and are **not approved**.

- `docs/TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md` (the verification record, prepared 2026-12-01)
- `docs/TRAPPIST-1e_V2_SEED_READINESS.md` (gates, owner checks P1 to P7, G1, V1 to V8)
- `docs/TRAPPIST-1e_VISITOR_EXPERIENCE_PLAN.md`

## Part A: Visitor content (PROPOSED)

Plain-language text for the topic page, written for visitors with no science background. Section 3 (Part B) checks every sentence. Exact values, uncertainties and sources stay in Part B; on the site they belong in the collapsed "Explore the Science" section.

**Hook:** An Earth-sized world circling a tiny star. Does it have air? The James Webb Space Telescope is trying to find out.

### What is it?

TRAPPIST-1e is an **exoplanet**: a planet that orbits a star other than our Sun. It is a rocky world, slightly smaller than Earth, and one of seven planets circling the small, cool star TRAPPIST-1.

### Why is it fascinating?

It sits in its star's **habitable zone**: the range of distances where, with the right atmosphere, liquid water might exist on a planet's surface. Very few rocky planets are both in that zone and possible to study with today's telescopes. TRAPPIST-1e is one of them.

Picture life there. A whole year, one trip around its star, lasts about six Earth days. You would have a birthday every week.

### How does it work?

How do you study a planet you can't see? You watch its star.

Each time TRAPPIST-1e crosses in front of its star, a sliver of starlight passes through the edge of the planet, and through its air, if it has any. Every gas leaves its own "fingerprint" in that light, like missing colours in a rainbow. The James Webb Space Telescope is searching for those fingerprints.

Its mass was found another way: by timing its crossings very precisely.

### What do we know?

- It is slightly smaller than Earth, with about 70% of Earth's mass.
- It gets about two-thirds of the starlight Earth gets from the Sun.
- Webb has ruled out one kind of atmosphere: a thick blanket made mostly of hydrogen.

### What don't we know?

- **Does it have any atmosphere at all?** The data so far fit two very different worlds: a bare, airless rock, or a planet wrapped in nitrogen-rich air. Nitrogen is also the main gas in Earth's air.
- **Is there water? Could it support life?** There is no evidence either way.
- **The search goes on.** Astronomers are watching it again with Webb, timing its crossings next to those of its airless neighbour, TRAPPIST-1b, to filter out its star's flickering.

### Explore further

- **Why is its star so hard to study?** Visit **TRAPPIST-1**.
- **Is there a world even closer to us?** Visit **Proxima Centauri b**.

---

## Part B: Curator notes (internal, not shown to visitors)

Topic metadata, the claim check for Part A, sources, what each source supports, uncertainties and relationships. Section numbers are kept so cross-references still work.

## 1. Name and proposed slug

- Name: **TRAPPIST-1e** (v0.3 uses this name). The NASA archive's name is "TRAPPIST-1 e" (fixture `pl_name`); it is an alias candidate.
- Slug: `trappist-1e` (as in Blueprint v0.3).

## 2. Approved collection

`exoplanets-life` (Exoplanets & Search for Life).

## 3. Visitor-text claim check

Key:
- **S:** sourced.
- **C:** sourced only from a CANDIDATE source found in the review (C1 to C3, not yet approved).
- **D:** derived from a sourced value (needs a reviewed rule or constant).
- **A:** analogy.
- **T:** term definition (glossary source needed).
- **G:** general background (source it, or cut it, before publishing).
- **E:** editorial framing.

| Visitor claim | Type | Basis |
| --- | --- | --- |
| Earth-sized; slightly smaller than Earth | D | Agol 2021 candidate primary: 0.920 (−0.012/+0.013) R⊕ |
| Rocky | C | C1 ("rocky exoplanet"). Before this, it rested only on the word "terrestrial" in Gillon's title (review 2.3). If C1 is not approved, use "Earth-sized" |
| Exoplanet definition | T | Glossary |
| One of seven planets; small, cool star | S | Gillon 2017 (title) |
| Habitable zone; "with the right atmosphere… might" | C + T | C1: "a distance from its star such that it might, with the right atmosphere, sustain liquid water on its surface" |
| Very few rocky planets are both in the zone and possible to study | C | C1: "one of the very few rocky exoplanets that is both amenable to atmospheric characterization and that resides in the habitable zone" |
| A year of about six days; a birthday every week | D + A | Ducrot 2020 candidate primary: 6.0996 d. The birthday line is a playful analogy (six days, not seven): the owner may prefer "almost every week" |
| Starlight through the planet's air; gas fingerprints | G + A | Transmission spectroscopy is general background (C1 and C2 use the method); the fingerprint is an analogy |
| Mass from timing the crossings | S | Agol 2021 (title: "Transit-timing… Masses"). This replaces the unsourced "planets tug on each other" (review 2.5) |
| About 70% of Earth's mass | D | Agol 2021 candidate primary: 0.692 ± 0.022 M⊕ |
| About two-thirds of Earth's starlight | D | Agol 2021 candidate primary: 0.646 ± 0.025 S⊕ |
| Webb ruled out a thick atmosphere made mostly of hydrogen | C | C1: cloudy, primary H₂-dominated (≳80% by volume) atmospheres ruled out at better than 3σ; C2: excludes H₂-rich atmospheres with CO₂ and CH₄. **"Thick blanket"** is a simplification of "primary H₂-dominated": check the wording |
| Data fit a bare rock or nitrogen-rich air | C | C2: "Both a bare rock and N₂-rich atmospheric scenario provide adequate fits"; "no strong evidence for or against an atmosphere" |
| Nitrogen is the main gas in Earth's air | G | General background |
| Water and life: no evidence | E | No source establishes either |
| New Webb observations alongside airless TRAPPIST-1b, filtering the star's flickering | C | C3 (a multi-cycle programme; "close transits of the airless TRAPPIST-1 b" used "to model-independently correct for stellar contamination"); C2 ("ongoing JWST observations") |

**Not in Part A** (pending): see section 4.

## 4. Writing notes, visuals and future paths

- **Review findings addressed:**
  - atmosphere updated (2.1);
  - "rocky" re-based on C1 (2.3);
  - transit basis corrected to the fixture (2.4; see `trappist-1.md`);
  - the tugging sentence replaced (2.5);
  - habitable-zone wording taken from C1 (2.7);
  - repetition reduced: each number now appears once, in "What do we know".
- **If C1 to C3 are not approved,** revert to the earlier, simpler unknowns ("Whether it has an atmosphere"; "whether there is water"; "whether it could support life"), and drop "rocky", "habitable zone" and the Webb lines.
- **Pending derived value (not in Part A):** "From TRAPPIST-1e, its star would look about four times wider in the sky than our Sun does from Earth, yet give only two-thirds of the light." Basis: R★/a = 0.1192 R☉ ÷ 0.02925 au ≈ 4.08 ± 0.06 (review §5). It waits on derived-value approval.
- **M6 planet viewer (unchanged):** TRAPPIST-1e's one experience slot is the planned `PLANET_VIEWER`. Ideas such as the habitable zone and "what Webb found" belong there as hotspots, not as a second experience. The planet's surface is an **artist's impression** and must be labelled so; nothing about its surface, colour or clouds is known.
- **Visual storytelling (proposed):**
  - **Atmosphere fingerprint:** starlight passing through a thin ring of air, with a few colours missing. Class: scientific illustration, captioned "How the method works, not real data for this planet".
  - **Two possible worlds:** bare rock beside nitrogen-rich air, side by side. Class: artist's impression with a "Hypothetical" caption ("Both fit today's data").
- **Future exploration paths (proposals):** a "Habitable zone" concept topic; the combined "Journey to the stars" experience (linked to the star, not here, because of the one-experience rule).

## 5. Evidence label (PROPOSED)

**Observed.** The planet's existence and its transits are direct observations, and its mass comes from transit-timing measurements. The readiness document (section 4.1) left this label to the reviewer and proposed no value. This is a first proposal for that decision.

Any statement about habitability is **not** covered by this label. It would be Hypothesis at most.

## 6. Research status (PROPOSED)

**Proposed: Under investigation**, with the note "Atmosphere being studied with JWST" (a candidate value; changed from `NONE` after review finding 2.2).
- **Basis:** C2 says "Ongoing JWST observations of TRAPPIST-1 e", and C3 describes a JWST multi-cycle programme on planet e. Both are CANDIDATE sources.
- **Conditions:** this proposal holds only if C2 and C3 are approved; if they are not, the status stays `NONE`. The reviewer sets it (readiness U8), and it stays separate from the evidence label (Observed).

## 7. Important facts

From the verification record only. Nothing new is added.

- Discovery year: 2017 (fixture `disc_year`; Gillon 2017, "Seven temperate terrestrial planets…").
- **Nine candidate primary measurements**, approved as candidate selections on 2026-12-01, are in verification section 4. They are not repeated here. All are subject to the owner's open publisher-PDF checks (V1 to V8, P1 to P7).
- Eccentricity: **no primary** (owner decision).
- Distance: belongs to the host star (`trappist-1.md`). It is a CANDIDATE only.

## 8. Primary sources

All CANDIDATE. Identifiers are from verification section 2.

| Source | Identifier |
| --- | --- |
| Gillon et al. 2017, Nature 542, 456–460 | DOI 10.1038/nature21360 |
| Grimm et al. 2018, A&A (journal reference not confirmed) | DOI 10.1051/0004-6361/201732233; arXiv:1802.01377 |
| Agol et al. 2021, PSJ 2, 1 | DOI 10.3847/PSJ/abd022; arXiv:2010.01074 |
| Ducrot et al. 2020, A&A 640, A112 | DOI 10.1051/0004-6361/201937392; arXiv:2006.13826 |
| Hirano et al. 2020, ApJL 890, L27 | DOI 10.3847/2041-8213/ab74dc; arXiv:2002.05892 |

### 8.1 Candidate sources found in review (CANDIDATE: **not approved**)

These were found in `REVIEW-trappist-1-and-1e.md` (§2). The TRAPPIST instruction was "reuse, no new research", so **using them needs owner approval.** Verification is abstract-level (arXiv API, 2026-12-15). They add no measurement.

| ID | Source | Identifier | Supports |
| --- | --- | --- | --- |
| C1 | Espinoza et al. 2025, "JWST-TST DREAMS: NIRSpec/PRISM Transmission Spectroscopy of the Habitable Zone Planet TRAPPIST-1 e" | DOI 10.3847/2041-8213/adf42e; arXiv:2509.05414 | "Rocky"; habitable-zone wording ("might, with the right atmosphere"); stellar contamination; cloudy, primary H₂-dominated (≳80%) atmospheres ruled out at better than 3σ |
| C2 | Glidden et al. 2025, "JWST-TST DREAMS: Secondary Atmosphere Constraints for the Habitable Zone Planet TRAPPIST-1 e" | DOI 10.3847/2041-8213/adf62e; arXiv:2509.05407 | "No strong evidence for or against an atmosphere"; bare rock and N₂-rich both fit; CO₂-rich weakly disfavoured (2σ); "ongoing JWST observations" |
| C3 | Allen et al. 2025, "JWST TRAPPIST-1 e/b Program: Motivation and first observations" | arXiv:2512.07695 (journal not confirmed) | A multi-cycle programme; close transits with "the airless TRAPPIST-1 b" used to correct stellar contamination; flares can break that correction |

## 9. What each source supports

As recorded in the verification document. Summary:

- **Gillon 2017:** the discovery of the seven-planet system. Alternate values for planet e (not primary).
- **Agol 2021:** the default archive row. Primary for radius, mass, semi-major axis, inclination, density (CANDIDATE) and insolation.
- **Ducrot 2020:** primary for orbital period and equilibrium temperature. Two checks are open: the period definition (P1) and the irradiation unit (P2).
- **Grimm 2018:** alternate values only.
- **Hirano 2020:** a stellar-obliquity paper. It gives only an orbital period for planet e, which is not suitable as a primary.

## 10. Uncertainties and unresolved questions

- **Atmosphere** (if C1 to C3 are approved):
  - primary hydrogen-dominated atmospheres are ruled out (C1, C2);
  - there is no strong evidence for or against any atmosphere, and bare rock and N₂-rich atmospheres both fit (C2);
  - stellar contamination is the main obstacle and is not fully modelled (C1, C3).
- **Surface conditions and habitability** remain unknown. Nothing in the record establishes habitability.
- Open checks: the Agol density inconsistency (P3), the Agol equilibrium-temperature assumptions (P4), and the published text versus the arXiv text (P6).
- Every value was read through extracted text, not a publisher PDF (verification section 1, limits).

## 11. Proposed relationships (placeholders)

| Type | Target | Explanation (draft) | Source |
| --- | --- | --- | --- |
| **Stored here:** `ORBITS` (Blueprint example; `label` "Orbits", `inverseLabel` "Host star of") | `trappist-1` | TRAPPIST-1e orbits the star TRAPPIST-1. | Gillon 2017 |
| *Inverse view only:* `SIMILAR_TO` (stored once, from `proxima-centauri-b`; `label` = `inverseLabel` = "Similar to") | `proxima-centauri-b` | Both are small planets in temperate orbits around nearby red dwarf stars. | Gillon 2017; Anglada-Escudé 2016 |

**Validator rules** (`backend/seed/relationships/README.md`):
- An edge is stored once; a reciprocal edge with the same type is rejected.
- `inverseLabel` is always explicit.
- Both topics must be PUBLISHED, and the source must be VERIFIED.

Both sources above are still CANDIDATE, so neither edge can load yet.

## Owner decisions needed

Evidence label; text; aliases; the `published_on` date for each source (Crossref); and the open checks above. They are listed in readiness section 5.2.
