# TRAPPIST-1 (host star): research dossier

**Status:** for owner review. All sources CANDIDATE; all text and labels PROPOSED. **No new measurements.** Two CANDIDATE sources found during the review (C1, C3) are listed in section 8 and are **not approved**. This dossier points to `docs/TRAPPIST-1e_V2_SEED_READINESS.md` section 4.3 and `docs/TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md` section 5.

## Part A: Visitor content (PROPOSED)

Plain-language text for the topic page, written for visitors with no science background. Section 3 (Part B) checks every sentence. Exact values, uncertainties and sources stay in Part B; on the site they belong in the collapsed "Explore the Science" section.

**Hook:** A star so small and dim that our Sun outshines it about 1,800 times, yet it holds a family of seven planets.

### What is it?

TRAPPIST-1 is a star: a tiny, cool one. It is only about one-eighth as wide as our Sun and far fainter. Seven known planets circle it, a whole planetary family in miniature.

### Why is it fascinating?

For astronomers, a small star is both a blessing and a curse.

**The blessing:** when a planet passes in front of a tiny star, it blocks a big share of the star's light. That makes the planets easier to find and measure.

**The curse:** TRAPPIST-1 is a restless star. Patches on its surface and sudden flares change its light from moment to moment. That flickering gets mixed into what telescopes see when they look through its planets' skies, and even today's best models of the star can't fully explain it.

### How does it work?

Hold a coin in front of a torch and it blocks a large part of the beam. Hold the same coin in front of a stadium floodlight and it barely makes a difference. TRAPPIST-1 is the torch.

Astronomers watch the star's brightness. Each small, regular dip means a planet has just crossed in front of it. This crossing is called a **transit**.

### What do we know?

- It is about one-eighth as wide as the Sun and has about 9% of the Sun's mass.
- It gives off about 1,800 times less light than the Sun.
- Seven known planets orbit it.
- Its surface patches and flares make its planets' atmospheres (their layers of gas) hard to study.

### What don't we know?

- Exactly how the star's surface patches and flares behave. Working that out is one of the keys to finding out whether any of its planets have air.

### Explore further

- **Could any of these seven worlds have air?** Visit **TRAPPIST-1e**, an Earth-sized world in this family.

---

## Part B: Curator notes (internal, not shown to visitors)

Topic metadata, the claim check for Part A, sources, what each source supports, uncertainties and relationships. Section numbers are kept so cross-references still work.

## 1. Name and proposed slug

- Name: **TRAPPIST-1**
- Slug: `trappist-1`

## 2. Approved collection

`stars-galaxies` (Stars & Galaxies). The readiness doc noted that the SRS lists this collection; the owner has since approved its name and slug.

## 3. Visitor-text claim check

Key:
- **S:** sourced.
- **C:** sourced only from a CANDIDATE source found in the review (C1 to C3, not yet approved).
- **D:** derived from a sourced value (needs a reviewed rule or constant).
- **A:** analogy.
- **T:** term definition (to be covered by one approved glossary source).
- **G:** general background (source it, or cut it, before publishing).
- **E:** editorial framing.

| Visitor claim | Type | Basis |
| --- | --- | --- |
| Tiny, cool star ("ultracool dwarf") with seven planets | S | Gillon 2017 (title) |
| Outshone about 1,800 times; about 1,800 times less light | D | L = 0.000553 ± 0.000019 L☉ (Agol Table 7, attributed to Ducrot); 1 ÷ 0.000553 ≈ 1,810 ± 60. **Corrected from "nearly 2,000"** (review 1.1) |
| One-eighth as wide | D | R★ = 0.1192 ± 0.0013 R☉ (Agol Table 7; original source Mann et al., not read) |
| About 9% of the Sun's mass | D | M★ = 0.0898 ± 0.0023 M☉ (as above) |
| Small star: bigger dip, easier to find and measure | G | General transit physics. Source it, or cut the "blessing" paragraph |
| Restless star: surface patches and flares affect its light and get mixed into the planets' spectra | C | C1 ("stellar contamination"); C3 ("stellar surface features", "strong stellar flares") |
| Today's models can't fully explain it | C | C1: "current stellar modeling frameworks are unable to explain the stellar contamination features" |
| Coin, torch and floodlight | A | n/a |
| Dip means a planet crossing; "transit" | S + T | NASA fixture `discoverymethod` "Transit"; Gillon 2017 |
| Atmosphere = a layer of gas | T | Glossary |
| How the patches and flares behave is unknown; key to the planets' air | C + E | C1, C3 |

**Removed on review:**
- "its planets… not scorched": a generalisation to all seven planets (review 1.2);
- the planets' atmospheres as the star's own unknown (review 1.4);
- the candidate distance (review 1.6); it is held in section 7 until it is verified.

## 4. Writing notes, visuals and future paths

- **Repetition removed:** the star page no longer restates TRAPPIST-1e's year or starlight. It links to the planet once.
- **If C1 and C3 are not approved,** delete the "curse" paragraph, the fourth "What do we know" bullet and the "What don't we know" section. The page would then have no sourced unknown, and the UI/UX rule is to omit the section rather than invent one.
- **Visual storytelling (proposed):**
  - **Size comparison:** TRAPPIST-1 beside the Sun, to scale by radius. Class: scientific visualisation from R★. The star's colour needs a source; without one, render it neutral and caption that.
  - **The transit dip:** a planet crossing the disc, with a live brightness line dipping. Class: scientific illustration, not real data, unless a reviewed light curve is used.
- **Future exploration paths (proposals; not topics or experiences):**
  - a "Journey to the stars" experience (Sun → Proxima → TRAPPIST-1), recommended in the review (E1 and E3 combined). It is linked here, and needs the distance VERIFIED, a new experience type and owner approval;
  - an "Interstellar distances" concept topic.
- **Pending derived values:** light-travel time ("the light you see left about 41 years ago") depends on the CANDIDATE distance. Hold it.

## 5. Evidence label (PROPOSED)

**Observed.** The star is directly observed. Its stellar parameters come from published analyses (see section 7).

## 6. Research status (PROPOSED)

`NONE` (no source stating active study was read).

## 7. Important facts (from existing records only)

- Stellar values in Agol 2021 Table 7, as recorded in readiness section 4.3:
  - R★ = 0.1192 ± 0.0013 R☉ and M★ = 0.0898 ± 0.0023 M☉, attributed there to Mann et al.;
  - Teff = 2566 ± 26 K;
  - luminosity 0.000553 ± 0.000019 L☉, attributed to Ducrot et al.

  **Mann et al. was not read**, so the original reference for these values is not established.
- **Distance (CANDIDATE only).** Verification section 5 records the Gaia DR3 source 2635476908753563008 (parallax 80.212 ± 0.072 mas, which is EDR3 astrometry reissued in DR3). The distance derived from it, 40.66 ± 0.04 ly, has statistical uncertainty only. It is not VERIFIED, and its corrections (section 5.3, G1 to G7) are still open.
- **Not established:** a discovery event for the star. No source for it was read in this project.

## 8. Primary sources (CANDIDATE)

| Source | Identifier | Note |
| --- | --- | --- |
| Agol et al. 2021, PSJ 2, 1 | DOI 10.3847/PSJ/abd022 | Table 7 stellar values (secondary for mass and radius) |
| Ducrot et al. 2020, A&A 640, A112 | DOI 10.1051/0004-6361/201937392 | Luminosity, as attributed in Agol |
| Gaia DR3 summary, A&A 674, A1 | DOI 10.1051/0004-6361/202243940 | Distance only; EDR3 papers' references UNRESOLVED |
| Gillon et al. 2017, Nature 542, 456–460 | DOI 10.1038/nature21360 | The planetary system |
| Mann et al. | **NOT VERIFIED** (not read) | The original source for mass and radius |
| C1: Espinoza et al. 2025 | DOI 10.3847/2041-8213/adf42e; arXiv:2509.05414 | **CANDIDATE, not approved** (found in review). Stellar contamination that current star models can't explain |
| C3: Allen et al. 2025 | arXiv:2512.07695 | **CANDIDATE, not approved** (found in review). Stellar surface features and flares; uses "the airless TRAPPIST-1 b" |

C1 and C3 are described in full in `trappist-1e.md` §8.1. Part A's "curse" paragraph and its unknown depend on them.

## 9. What each source supports

Recorded in the documents named above. No additional reading was done.

## 10. Uncertainties and unresolved questions

- The original stellar-mass reference (Mann et al.) has not been read.
- Gaia systematic corrections are open (verification 5.3), and so is the decision on where the distance is stored (readiness G7).
- Whether the star topic carries measurements at all is an open owner decision (readiness 4.3).
- **The star's surface features and flares** are not fully modelled (C1, C3; candidate). This is the star's own open question in Part A.
- **The distance** is withheld from Part A until it is VERIFIED (review 1.6).

## 11. Proposed relationships (placeholders)

| Type | Target | Explanation (draft) | Source |
| --- | --- | --- | --- |
| *Inverse view only:* `ORBITS` (stored once, `trappist-1e → trappist-1`; shown here with its `inverseLabel` "Host star of") | `trappist-1e` | TRAPPIST-1 is the host star of TRAPPIST-1e. | Gillon 2017 |

The bundle rejects storing the same type in both directions, so this is the inverse view of the edge in `trappist-1e.md`, not a second edge. The graph API returns the stored direction with the type code; `/related` shows the inverse label on this page.

**Experience proposal** (not a relationship; not implemented): the combined "Journey to the stars" experience (review E1 plus E3) would link here through `experience_topic`. It needs:
- a new experience type, which needs approval together with an approved experience (the vocabulary is `PLANET_VIEWER` only);
- a VERIFIED distance;
- published topics.

It is later-roadmap work, not M4.
