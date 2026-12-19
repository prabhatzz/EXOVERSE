# Review: TRAPPIST-1 and TRAPPIST-1e dossiers

**Status:** review for owner decision. **The dossiers themselves are not changed.** No seed JSON, migration, code or published content. Nothing committed. Prepared 2026-12-15, M4 content review.

**Reviewed:**
- `trappist-1.md` and `trappist-1e.md` (Part A visitor text and Part B curator notes)
- this folder's `README.md`
- against `CLAUDE.md`, SRS v2.0, Blueprint v0.4 with v0.3, Visual Guide v2.0, Scope Alignment v0.1, `UI_UX_REFERENCE.md`, `TRAPPIST-1e_VISITOR_EXPERIENCE_PLAN.md`, and the seed bundle rules in `backend/seed/relationships/README.md` and `backend/seed/experiences/README.md`

**Rule kept:** no candidate source or measurement is approved here. New sources found during this review are listed as **CANDIDATE: not added to the dossiers**.

---

## 1. TRAPPIST-1 (host star): scientific review

| # | Finding | Severity | Recommendation |
| --- | --- | --- | --- |
| 1.1 | **The hook says "nearly 2,000 times" more light.** The basis, L = 0.000553 ± 0.000019 L☉, gives 1 ÷ 0.000553 ≈ **1,810 (±~60)**. "Nearly 2,000" overstates it by about 10%. | Accuracy | Say "about 1,800 times". |
| 1.2 | **"Its planets can huddle close and still not be scorched"** generalises to all seven planets. Only TRAPPIST-1e's starlight is in the record (0.646 S⊕). A candidate source calls TRAPPIST-1 b "airless" (C3 below), and the inner planets were not checked. | Accuracy | Limit the sentence to TRAPPIST-1e. |
| 1.3 | **"That makes TRAPPIST-1's planets easier to study"** is unsourced general background. It is also only half the story: candidate JWST papers (C1, C3) report that the star's surface features and flares **contaminate** the planets' spectra and are hard to model. | Accuracy and missing nuance | Turn it into the star's own story: deep transits help to find and measure the planets, but the star's spots and flares make their atmospheres hard to read (C1, C3, if approved). |
| 1.4 | **The only "What we don't know" item is about planets' atmospheres**, which is the planet topics' subject. | Focus | Use an unknown about the star itself, from a source. C1: "current stellar modeling frameworks are unable to explain the stellar contamination features". If C1 is not approved, omit the section; the UI/UX rule is that "unknown" is shown only when a source says so. |
| 1.5 | **Width (about 1/8 of the Sun) and mass (about 9%)** are derived correctly from Agol Table 7 (0.1192 ± 0.0013 R☉; 0.0898 ± 0.0023 M☉). | OK | Keep. The original stellar reference (Mann et al.) is still unread: readiness §4.3. |
| 1.6 | **The distance, "about 40 light-years"**, is CANDIDATE (Gaia-based 40.66 ± 0.04 ly, not VERIFIED, with corrections G1 to G7 open). | Gate | Keep it out of any approved text until it is verified. |
| 1.7 | **A curator note is embedded in a visitor bullet** (the distance line). | Format | Move it to Part B before the text is approved. |
| 1.8 | **Evidence label Observed; research status `NONE`.** | OK | No change. C1 and C3 concern the planets' study, not the star as a topic. |

## 2. TRAPPIST-1e: scientific review

| # | Finding | Severity | Recommendation |
| --- | --- | --- | --- |
| 2.1 | **The atmosphere statement is out of date.** "We don't know whether it has an atmosphere" is still true, but 2025 JWST work has narrowed it. Hydrogen-dominated atmospheres are ruled out at better than 3σ (C1). The data show "no strong evidence for or against an atmosphere"; bare rock and a nitrogen-rich atmosphere both fit (C2). Observations are ongoing (C2, C3). The visitor experience plan (F11) already says the atmosphere is omitted "until a reviewed, cited source exists": these are candidates for that. | **High** | Update "What we know" and "What we don't know" once C1 to C3 are approved (draft in §5). |
| 2.2 | **Research status.** The dossier says `NONE` because no source stated active study. C2 states "Ongoing JWST observations of TRAPPIST-1 e", and C3 describes a JWST multi-cycle programme. | Decision | Propose **Under investigation** (with a note "Atmosphere being studied with JWST"), subject to approving C2 and C3. The reviewer sets it (U8). |
| 2.3 | **"Rocky" (hook) and "terrestrial"** rest only on the word "terrestrial" in Gillon's title. C1's abstract says "rocky exoplanet" and "habitable zone" directly. | Weak source | Cite C1 if approved; otherwise keep "Earth-sized" rather than "rocky". |
| 2.4 | **The transit claim** cites "Gillon 2017 (found by transits)", but no Gillon text about the method was read in this batch. The committed NASA fixture says `"discoverymethod": "Transit"`. | Basis fix | Cite the fixture plus Gillon 2017. |
| 2.5 | **"The planets tug on one another… timing gives their masses."** Agol's title covers transit timing and masses; the tugging mechanism is general background (G). | Weak | Keep only with a source, or reduce it to "by timing the planet's crossings very precisely, scientists can work out its mass", which is backed by Agol's title. |
| 2.6 | **Derived numbers check out** against the candidate primaries: 92% of Earth's width (0.920); about 70% of its mass (0.692 ± 0.022); about two-thirds of its starlight (0.646 ± 0.025 includes 0.667); a year of about six days (6.0996 d). | OK | Keep. All are still CANDIDATE pending V1 to V8. The rounding rule needs approval (visitor plan: controlled templates). |
| 2.7 | **"Habitable zone" wording.** Part A says the planet "could have… water". C1 says it lies in the habitable zone, "such that it might, with the right atmosphere, sustain liquid water on its surface". | Wording | Use C1's careful wording, with "might" and "with the right atmosphere". Never "habitable" on its own. |
| 2.8 | **Evidence label Observed** (the planet). Habitability is not covered by the label. | OK | No change. |

### Candidate sources found in this review (not added; owner approval needed)

The earlier instruction for TRAPPIST was "reuse, no new research". These were found only because checking accuracy required it. Verification is abstract-level (arXiv API, 2026-12-15).

| ID | Source | Identifier | Supports |
| --- | --- | --- | --- |
| C1 | Espinoza et al. 2025, "JWST-TST DREAMS: NIRSpec/PRISM Transmission Spectroscopy of the Habitable Zone Planet TRAPPIST-1 e" | DOI 10.3847/2041-8213/adf42e; arXiv:2509.05414 | "Rocky", "habitable zone" and the "might, with the right atmosphere" wording; stellar contamination that current star models can't explain; cloudy, primary H₂-dominated (≳80%) atmospheres ruled out at better than 3σ |
| C2 | Glidden et al. 2025, "JWST-TST DREAMS: Secondary Atmosphere Constraints for the Habitable Zone Planet TRAPPIST-1 e" | DOI 10.3847/2041-8213/adf62e; arXiv:2509.05407 | "No strong evidence for or against an atmosphere"; bare rock and N₂-rich atmospheres both fit; CO₂-rich atmospheres weakly disfavoured (2σ); "ongoing JWST observations" |
| C3 | Allen et al. 2025, "JWST TRAPPIST-1 e/b Program: Motivation and first observations" | arXiv:2512.07695 (journal not confirmed) | A multi-cycle JWST programme on planet e; stellar contamination and flares; refers to "the airless TRAPPIST-1 b" |

## 3. Unsupported or weakly sourced claims

| Topic | Claim (Part A) | Status | Action |
| --- | --- | --- | --- |
| TRAPPIST-1 | "Nearly 2,000 times" | Wrong by rounding | "About 1,800" |
| TRAPPIST-1 | "Planets… not be scorched" | Unsupported generalisation | Limit it to planet e |
| TRAPPIST-1 | A small star makes a bigger dip; "easier to study" | G (unsourced) and incomplete | Source it, or replace it with the C1/C3 story |
| TRAPPIST-1 | "About 40 light-years" | CANDIDATE | Gate it on Gaia verification |
| TRAPPIST-1 | Atmospheres unknown (on the star page) | Belongs to the planet pages | Remove it from the star page |
| TRAPPIST-1e | "Rocky" | Weak (a word in a title) | C1, or "Earth-sized" |
| TRAPPIST-1e | Planets tug on each other | G | Source it or simplify it (2.5) |
| TRAPPIST-1e | Atmosphere simply "unknown" | Outdated | C1 to C3 |
| TRAPPIST-1e | Found by transits | Basis mis-cited | Cite the fixture |

## 4. Repeated content to simplify

| Where | Repetition | Recommendation |
| --- | --- | --- |
| TRAPPIST-1e Part A | Size appears 4 times (hook, What is it, Why fascinating, What we know). Starlight appears 2 times; year length 3 times. | Numbers appear **once**, in "What we know"; the hook can keep one. "Why it's fascinating" carries the question and one image instead of restating facts. |
| TRAPPIST-1 Part A | The planet's six-day year and starlight are restated from TRAPPIST-1e; the atmosphere question is restated too. | The star page talks about the **star and the family**. It mentions planet e once, as a link. |
| Both, Part B | Section 7 "Important facts" overlaps the section 3 claim check. | Acceptable internally. Optionally have section 7 point to section 3 to avoid divergence. |

## 5. Recommended visitor-facing improvements (proposed drafts; not applied)

Drafts assume C1 to C3 are approved. Lines marked † depend on a decision in §8.

**TRAPPIST-1: hook:** A tiny star, about one-eighth the width of the Sun and about 1,800 times dimmer, with a family of seven planets.

> **Why it's fascinating:** Small stars are a blessing and a curse. When a planet crosses a tiny star, it blocks a large share of its light, so planets are easier to find and measure. But TRAPPIST-1's own spots and flares get in the way when astronomers try to read the planets' air, and today's models of the star can't fully explain them.
>
> **What we don't know:** Exactly how the star's surface spots and flares behave, which is one reason its planets' atmospheres are so hard to study.

**TRAPPIST-1e: hook:** An Earth-sized world in the habitable zone of a tiny star. Does it have air? The James Webb Space Telescope is trying to find out.

> **Why it's fascinating:** Imagine standing on TRAPPIST-1e. Its star would look about four times wider in the sky than our Sun does †, yet it would give only two-thirds of the light. A whole year lasts six days: you could celebrate a birthday every week. And the planet sits where, with the right atmosphere, liquid water might exist on its surface.
>
> **What we know:** *(numbers once, as now)* … plus: "Webb has already ruled out an atmosphere made mostly of hydrogen." (C1: cloudy, H₂-dominated ≳80%; C2: H₂-rich with CO₂ and CH₄)
>
> **What we don't know:** Whether it has any atmosphere at all. Current data fit both a bare rock and a nitrogen-rich atmosphere, a bit like Earth's †. Astronomers are still observing it.

† **"Four times wider"** is a derived value: R★/a = 0.1192 R☉ ÷ 0.02925 au ≈ **4.08 ± 0.06** times the Sun's apparent width from Earth, from Agol's candidate primaries, with simple error propagation. It needs approval as a derived fact (`UI_UX_REFERENCE.md`, "Derived facts").

† **"A bit like Earth's"** is an analogy that the C2 abstract doesn't make. Drop it unless it is approved as an analogy.

**Further optional cards** (from the existing TRAPPIST-1e visitor plan, not new):
- F8 equilibrium temperature, "a calculated estimate: about 250 K", with its assumptions shown;
- F13 discovery year.

## 6. Proposed connections to futuristic exploration themes (proposals only)

There are two different mechanisms. Each has its own validation rules.

- **Topic relationship** (`relationships.json`):
  - both topics must exist and be PUBLISHED;
  - an approved type with a `label` and an explicit `inverseLabel`;
  - an explanation;
  - a VERIFIED source;
  - stored once (no reciprocal edge with the same type);
  - an explicit `displayPriority`.
- **Experience link** (`experiences.json`):
  - every linked topic is PUBLISHED;
  - an explicit evidence label;
  - `experienceType` from the approved vocabulary, which is **`PLANET_VIEWER` only** (a new type is added only together with an approved experience that uses it);
  - **each topic may have at most one PUBLISHED experience.**

| # | Proposal | Mechanism | Fits the rules? | Evidence label (proposed) | Roadmap |
| --- | --- | --- | --- | --- | --- |
| E1 | **TRAPPIST-1 → "Journey to TRAPPIST-1"** (fly out from the Sun, feel the distance, arrive at a seven-planet system) | Experience linked to `trappist-1` | Needs a new type (for example `JOURNEY`) and the **verified distance**. The star has no other experience, so the one-per-topic rule is fine | The destination is Observed; the travel itself is visualised, not real. The owner picks one label (probably Established for the distances, with the scene marked as a visualisation) | **Later**: no milestone (journeys are not in M6) |
| E2 | **TRAPPIST-1e → "Explore a potentially habitable exoplanet"** | Experience linked to `trappist-1e` | Its one slot is already planned for the **TRAPPIST-1e planet viewer** (first vertical slice, `PLANET_VIEWER`, M6). A second experience would break the one-per-topic rule | Observed for the planet; surfaces and colours are labelled as an artist's impression | **M6.** Fold the idea into the planned viewer (hotspots: "habitable zone", "what Webb found"). Use "in the habitable zone" rather than "potentially habitable" in the title |
| E3 | **Proxima Centauri b → "Journey to the nearest known planetary system"** | Experience linked to `proxima-centauri-b` | Needs a new type; Proxima b must be approved and published; the distance (1.295 pc) has **no uncertainty** in the source read. Linking it would use Proxima b's only slot, ruling out a planet viewer there | As E1 | **Later** |
| E1+E3 alt | **One "Journey to the stars" experience** (the Sun → Proxima → TRAPPIST-1), linked to `trappist-1` **and** `proxima-centauri-b` | One experience, two links (`experience_topic` is many-to-many) | Uses one new type and one review; each topic's slot is still used | As E1 | **Later**. **Recommended** over two separate journeys |
| E4 | **Wormholes → a theoretical spacetime exploration experience** | Experience linked to `wormholes` | Needs a new type. It must visibly say "theoretical/hypothetical visualisation" (Visual Guide §6), and must not model an operational wormhole (SRS §2) | Theoretical | **The documents disagree:** SRS FR-07 (R1) says "a wormhole journey **may** be a clearly labelled illustrative prototype"; Blueprint v0.3 lists the wormhole illustrative prototype under **Release 2 (should)**. Owner to decide; not M4 |
| R1 | `trappist-1` ↔ future **Interstellar travel** topic | Topic relationship | Only once that topic exists and is published, with a VERIFIED source | n/a | Later |
| R2 | `proxima-centauri-b` ↔ future **Interstellar travel** topic | Topic relationship | Same as R1 | n/a | Later |
| R3 | `trappist-1e` ↔ future **Habitable zone** concept topic | Topic relationship | Same as R1 | n/a | Later |

**Relationship fixes within this batch** (M4):
- **`SIMILAR_TO`** is listed as outgoing from both `trappist-1e` and `proxima-centauri-b`. Store it **once** (the README has `proxima-centauri-b → trappist-1e`). Show the other only as the inverse view, with `label` = `inverseLabel` = "Similar to".
- **`ORBITS`**: stored once, `trappist-1e → trappist-1`. `label` "Orbits", `inverseLabel` "Host star of" (or "Is orbited by"). The graph API returns the stored direction with the type code; the star page reads the inverse label.
- **Source status:** both edges cite sources that are still CANDIDATE, so neither can load until those sources are VERIFIED.

## 7. New topic candidates worth researching later (not added)

None is a topic. Each needs owner approval, then its own dossier and sources.

| Candidate | Collection (approved names) | Likely label after sourcing | Why it fits |
| --- | --- | --- | --- |
| Interstellar travel and the distances between stars | `future-spacecraft` | Established (distances); Speculative (crewed travel) | Hub for E1 and E3; realistic travel limits |
| Near-light-speed travel and time dilation | `multiverse-theory` or `future-spacecraft` | Established (time dilation); Speculative (the craft) | "What happens to time as you speed up" |
| Antimatter propulsion | `future-spacecraft` | Theoretical or Speculative | Owner theme |
| Generation ships | `future-spacecraft` | Speculative | Links to the SRS's Asterion concept (later, labelled speculative) |
| Warp drives | `future-spacecraft` or `multiverse-theory` | Theoretical (a mathematical concept), never operational | SRS: do not model it as operational |
| Time travel | `multiverse-theory` | Theoretical or Speculative | Links to wormholes |
| Parallel universes and the multiverse | `multiverse-theory` | Hypothesis or Speculative | Owner theme |
| The Many-Worlds interpretation | `multiverse-theory` | Owner decision (an interpretation of quantum mechanics) | Owner theme |
| Branching timelines and alternate realities | `multiverse-theory` | Speculative; fiction marked separately | Owner theme (fiction box) |
| The habitable zone (concept) | `exoplanets-life` | Established | A natural bridge from TRAPPIST-1e and Proxima b |
| TRAPPIST-1 b, d and f | `exoplanets-life` | Observed | d and f are already in scope as "two more planets" (readiness §4.4); b ("airless", C3) contrasts with e |

Not every collection needs a topic in this batch.

## 8. Owner decisions required before approval

1. **C1 to C3:** accept them as candidate sources for TRAPPIST-1e (and C1 and C3 for the star), even though the TRAPPIST instruction was "reuse only".
2. **TRAPPIST-1e research status:** change it to Under investigation, based on C2 and C3.
3. **Derived visitor values and rounding:** "about 1,800 times dimmer", "one-eighth", "9%", "92%", "about 70%", "two-thirds", "six days", and the proposed "four times wider" star.
4. **The candidate distance:** show it (with a "being checked" marker) or withhold it until it is verified.
5. **Relationship labels and direction:** `ORBITS` ("Orbits" / "Host star of"); `SIMILAR_TO` stored once, from `proxima-centauri-b`.
6. **Experience strategy:** TRAPPIST-1e's single slot is the M6 planet viewer (E2 folded into it); one combined "Journey to the stars" (E1 plus E3), or two separate journeys.
7. **A new `experienceType`** (for example `JOURNEY`): only together with an approved experience. It is not needed for M4.
8. **The wormhole experience's release:** SRS R1 "may" versus Blueprint v0.3 Release 2 "should". **The documents conflict; please decide.**
9. **Habitability wording:** "in the habitable zone… might, with the right atmosphere" (C1) rather than "potentially habitable".
10. **The topic name:** "TRAPPIST-1" (the star), or "TRAPPIST-1 system". Keep it as the star unless you decide otherwise; v0.3 calls it the host star.

## 9. M4 work versus the future roadmap

| Now: M4 content review | M6: 3D experience (planned) | Later: no milestone yet |
| --- | --- | --- |
| Visitor text and claim checks for the batch topics | TRAPPIST-1e planet viewer (`PLANET_VIEWER`), absorbing E2 | Journey experiences (E1, E3, or the combined one) |
| Source review (V1 to V8, P1 to P7, G1, C1 to C3) | Stylised black-hole prototype (SRS M6) | Wormhole experience E4 (the release is disputed, see 8.8) |
| Evidence labels and research status decisions | | Spacecraft Vault, What If, propulsion lab, Asterion, multiverse visualisations |
| Relationships **between batch topics** (vocabulary, direction, explanations) | | New topics from §7 |
| | | Curated-fact storage for the six-section layout (Blueprint Q17) |

**Not part of this task:** Release 2 features, the AI assistant, ML, accounts, migrations, seed JSON, code, publishing, commits and stash changes.
