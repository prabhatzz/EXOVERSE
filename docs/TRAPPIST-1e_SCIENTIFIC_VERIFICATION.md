# TRAPPIST-1e Scientific Verification

**Status:** research record for owner review. Documentation only. No seed data, migration, code, API or DTO is created or changed, no measurement is inserted, published or marked `VERIFIED` in the database, and no existing primary is changed. All recommendations are proposals for the owner to approve.

**Prepared:** 2026-12-01, against `docs/TRAPPIST-1e_VISITOR_EXPERIENCE_PLAN.md` and the committed NASA fixture (`backend/src/test/resources/fixtures/nasa/trappist-1e-ps.json`, five `ps` rows, SHA-256 `b717c411…06ec5`, retrieved 2026-11-27).

## 1. Labels and how far this verification goes

| Label | Meaning in this document |
| --- | --- |
| **VERIFIED** | The value (and its uncertainty and unit) was read in the paper's full text, in the version named, and equals the fixture value, or the difference is explained. It is **not** the database status `VERIFIED` and is not approval to publish: that remains the owner's decision. |
| **CANDIDATE** | A value that is usable but has a stated caveat, or was read in only one place, or differs from the fixture. |
| **UNRESOLVED** | Not obtained, contradictory, or needing an owner decision. |

A DOI or bibliography entry never makes a measurement VERIFIED.

**Limits of this check (read these first)**

1. **How the papers were read.** I read them through a page-fetching tool that returns extracted text, using subagents. No PDF was opened by a person. Automated extraction can drop or garble table cells, and one first-pass summary had swapped ± signs (corrected here by re-reading). Every VERIFIED value therefore rests on two independent transcriptions that agree: the extracted paper text and the NASA archive. Where only one exists, the value is CANDIDATE. **I recommend you spot-check the nine primary values below in the publisher PDFs before seeding.**
2. **Versions read.** The published versions of Gillon 2017 (Nature, login wall), Grimm 2018 (A&A, HTTP 403) and Ducrot 2020 (A&A, HTTP 403) were **not** readable. I read Gillon's author manuscript on PubMed Central (PMC5330437), and arXiv v1 of Grimm and Ducrot. Agol 2021 was read on the IOP page (through Table 5) and on arXiv HTML (Tables 6 and 7, which is where the values are). Hirano 2020 was read on both IOP and arXiv. Published versions can differ from preprints.
3. **Portions not read verbatim.** Grimm: the last about 20% of the text. Ducrot: two stretches of the arXiv text (about characters 79,900 to 139,900, and the last about 29,400). Agol: Sections 9.2.2 to 11 in the first pass, and the appendix tables after about character 219,841 in the second.
4. **Gaia.** The ESA Gaia archive could not be queried from the fetch tool. The Gaia DR3 record in section 5 was read from two third-party mirrors (Heidelberg ARI TAP and VizieR on the CfA mirror), not from the ESA archive.

## 2. Papers

| Paper | DOI | Version read | Role in the fixture |
| --- | --- | --- | --- |
| Gillon et al. 2017, "Seven temperate terrestrial planets around the nearby ultracool dwarf star TRAPPIST-1", Nature 542, 456–460 | 10.1038/nature21360 | Author manuscript (PMC5330437). Table 1 read from PMC HTML | row 1 (not default) |
| Grimm et al. 2018, "The nature of the TRAPPIST-1 exoplanets", A&A 613, A68 (journal reference **not confirmed** from the pages read; DOI listed on arXiv) | 10.1051/0004-6361/201732233 | arXiv:1802.01377 v1 (ar5iv). Tables 2 and 3 | row 2 |
| Agol et al. 2021, "Refining the Transit-timing and Photometric Analysis of TRAPPIST-1: Masses, Radii, Densities, Dynamics, and Ephemerides", PSJ 2, 1 | 10.3847/PSJ/abd022 | IOP page (to Table 5) and arXiv:2010.01074 HTML (Tables 2, 5, 6, 7). Note: the arXiv HTML header dates differ from the published article, so that rendering is a pre-publication text | row 3 (**`default_flag = 1`**) |
| Ducrot et al. 2020, "TRAPPIST-1: Global Results of the Spitzer Exploration Science Program *Red Worlds*", A&A 640, A112 | 10.1051/0004-6361/201937392 | arXiv:2006.13826 v1 (ar5iv). Table 4 | row 4 |
| Hirano et al. 2020, "Evidence for Spin–Orbit Alignment in the TRAPPIST-1 System", ApJL 890, L27 | 10.3847/2041-8213/ab74dc | IOP page and arXiv:2002.05892 v1 | row 5 |

Correction to the earlier plan: Hirano 2020 is a stellar-obliquity paper. K2 data are used only to refine transit ephemerides (its Table 1). It reports an orbital period for planet e and nothing else for planet e among the nine properties.

## 3. Property-by-property comparison

All values are for TRAPPIST-1 e. "Fixture" is the NASA `ps` value. Uncertainties are given as −/+ . Locations are the table in the paper.

### 3.1 Planet radius (R⊕)

| Paper | Paper value | Location | Fixture | Difference |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 0.918 ± 0.039 | Table 1 | 0.918 ± 0.039 | none |
| Grimm 2018 | 0.910 (−0.027/+0.026) | Table 2 | 0.910 (−0.027/+0.026) | none |
| Agol 2021 | **0.920 (−0.012/+0.013)**; also 5.868 (−0.075/+0.082)×10⁸ cm | Table 6 | 0.920 (−0.012/+0.013) | none |
| Ducrot 2020 | 0.944 ± 0.025 (3.6 µm) and 0.945 ± 0.026 (4.5 µm), two radii, no adopted single value | Table 4 | **empty** | The archive carries no radius for this paper |

- **Method and assumptions.** Radius = (Rp/R★) × R★. Agol: photodynamic fit of 188 Spitzer transits, R★ = 0.1192 ± 0.0013 R☉ (Table 7). Gillon: global MCMC of Spitzer 4.5 µm transits, circular orbits, informative stellar priors, R★ = 0.117 ± 0.0036 R☉. Grimm: per its Table 2 caption uses the stellar radius of Delrez et al. 2018, so Grimm's radius is **not independent** of the transit papers. Ducrot: global MCMC of Spitzer 3.6 and 4.5 µm, R★ = 0.1234 ± 0.0033 R☉.
- **Consistency.** All four agree within 1 σ (Agol vs Ducrot 0.86 σ, Agol vs Grimm 0.35 σ).
- **Status:** **VERIFIED** for Gillon, Grimm and Agol (paper = fixture). Ducrot's radii are VERIFIED in the paper but absent from the archive.
- **Recommended primary:** **Agol 2021, 0.920 (−0.012/+0.013) R⊕**, because it has the smallest uncertainty, is the most recent full analysis, and its radius, mass and density come from one coherent fit. The Ducrot radii are a possible alternate row.

### 3.2 Planet mass (M⊕)

| Paper | Paper value | Location | Fixture | Difference |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 0.62 ± 0.58 ("from TTVs") | Table 1 | 0.62 ± 0.58 | none |
| Grimm 2018 | 0.772 (−0.075/+0.079) | Table 2 | 0.772 (−0.075/+0.079) | none |
| Agol 2021 | **0.692 ± 0.022**; also 4.132 ± 0.130×10²⁷ g | Table 6 | 0.692 ± 0.022 | none |
| Ducrot 2020, Hirano 2020 | not reported | n/a | empty | none |

- **Method.** Transit-timing variations. Agol: N-body fit of 447 transit times, mass ratio μ = 0.6932 ± 0.0128 (in units of M⊕ per 0.09 M☉, Table 2), converted with M★ = 0.0898 ± 0.0023 M☉ (Mann et al., with Gaia parallax), which is why Table 6's ±0.022 is larger than the ratio's ±0.0128. Grimm: GPU N-body with fixed M★ = 0.09 M☉ in the fit, 28 transit timings for planet e. Gillon: three TTV codes on 98 transit times.
- **Consistency.** Agol vs Grimm: 0.080 M⊕, 1.0 σ (consistent). Gillon is consistent with both (huge uncertainty).
- **Status:** **VERIFIED** (all three).
- **Recommended primary:** **Agol 2021, 0.692 ± 0.022 M⊕** (about 3% precision, versus about 10% for Grimm). Grimm 0.772 stays a non-primary current row; no averaging.

### 3.3 Orbital period (days)

| Paper | Paper value | Location | Fixture | What the value is |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 6.099615 ± 0.11×10⁻⁴ (= ±0.000011) | Table 1 | 6.099615 ± 0.000011 | Global fit of Spitzer transits; circular orbits |
| Agol 2021 | 6.101013 ± 0.000035 | Table 2 | 6.101013 ± 0.000035 | **Osculating Jacobi period at the start of the N-body integration** (reference epoch BJD_TDB − 2,450,000 = 7257.93115525) |
| Ducrot 2020 | 6.09956479 ± 0.00000178 | Table 4 | 6.09956479 ± 0.00000178 | Global MCMC of Spitzer transits (the paper's Section 2.4 elsewhere describes linear-regression ephemerides from timings) |
| Hirano 2020 | 6.09705 (−0.00093/+0.00096) | Table 1 | 6.09705 (−0.00093/+0.00096) | Constant period fitted to LCOGT + K2 data, circular orbit, short baseline |
| Grimm 2018 | not in the text read | n/a | empty | Eq. 10 gives a Kepler relation only |

- **Why Agol differs.** Table 2's caption states that P, t0, e cos ω and e sin ω "describe the osculating Jacobi elements at the start of the simulation". An osculating period is the period the planet *would have* around the star plus interior planets with no perturbation from the others. It is not the average interval between observed transits. Agol's value is 0.001448 d (about 125 s) longer than Ducrot's, about 40 times Agol's own stated uncertainty. The same paper (Section 2.4) uses a separately computed mean ephemeris from Ducrot et al. for its timing offsets, and I found **no linear-ephemeris period for planet e in Agol** and no sentence comparing its periods with the other papers. This explains the disagreement, but it is my reading of the caption, not a statement by the authors, so it stays CANDIDATE.
- **Other differences.** Gillon vs Ducrot: 0.0000502 d (about 4 s), 4.5 σ. Their 1 σ intervals do not overlap, so the v0.3 rule would show "Studies differ". The visible sentence "about 6.1 days" is unaffected: every row rounds to 6.1. Hirano's error is about 500 times larger than Ducrot's, so it adds nothing.
- **Status:** all values **VERIFIED** as printed (paper = fixture). What each value *means* is the issue.
- **Recommended primary:** **Ducrot 2020, 6.09956479 ± 0.00000178 d** (mean transit period from the longest, most precise Spitzer baseline). Do **not** use Agol's osculating period as the primary. If Agol's row is stored at all it needs a visible qualifier ("osculating period at epoch …"), otherwise a reader would take it as a competing mean period. Hirano's row is not suitable. **UNRESOLVED:** Ducrot's Table 4 gives no explicit "mean period" wording in the portion read; confirm in the published paper.

### 3.4 Semi-major axis (au)

| Paper | Paper value | Location | Fixture | Difference |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 28.17 (−0.87/+0.83)×10⁻³ au = 0.02817 | Table 1 | 0.02817 (−0.00087/+0.00083) | none |
| Grimm 2018 | 0.02928285 ± 3.4×10⁻⁷ | Table 3 | 0.02928285 ± 0.00000034 | none |
| Agol 2021 | **0.02925 ± 0.00025** (printed 2.925 ± 0.025 ×10⁻² au); also 4.376 ± 0.037×10¹¹ cm | Table 6 | 0.02925 **± 0.00250** | **Archive uncertainty is 10× the paper's** |
| Ducrot 2020 | 29.24 (−0.23/+0.25)×10⁻³ au = 0.02924 | Table 4 | 0.02924 (−0.00023/+0.00025) | none |

- **The Agol discrepancy is real.** The paper's own cgs row (±0.037×10¹¹ cm ÷ 1.496×10¹³ cm/au ≈ 0.00025 au) confirms ±0.00025. The archive's ±0.0025 looks like a transcription error (cause not established). **Do not seed the archive's uncertainty.** Seed the paper's, and record the discrepancy.
- **Why the values differ.** Semi-major axis follows from Kepler's third law with the period and the stellar mass assumed. Gillon used M★ = 0.0802 M☉; Agol and Ducrot used 0.0898 M☉; Grimm fixed 0.09 M☉. Scaling Agol's value by (0.0802/0.0898)^⅓ gives 0.02817 au, which matches Gillon's, so the offset is explained by the stellar-mass assumption (my arithmetic check, not a statement in the papers).
- **Grimm's tiny uncertainty** (3.4×10⁻⁷ au, about 0.001%) is statistical only, because the stellar mass is fixed in the fit. It does not include the 8% stellar-mass uncertainty (about 2.6% in a) and must not be shown as the real uncertainty of the orbit size.
- **Status:** Gillon, Grimm, Ducrot **VERIFIED**; Agol **VERIFIED for the value, fixture uncertainty WRONG** (corrected).
- **Recommended primary:** **Agol 2021, 0.02925 ± 0.00025 au**, the same stellar-mass basis as the recommended radius and mass (Ducrot's 0.02924 agrees and could be the alternate).

### 3.5 Eccentricity

| Paper | Paper statement | Location | Fixture | Difference |
| --- | --- | --- | --- | --- |
| Gillon 2017 | **< 0.085**, a 2 σ upper limit from TTVs | Table 1 | 0.085 with `pl_orbeccenlim = 1`, string "<0.085" | The archive stores the limit in the value column; the **limit flag** carries the meaning |
| Grimm 2018 | 0.00510 ± 0.00058 (fitted) | Table 3 | 0.00510 ± 0.00058 | none |
| Agol 2021 | **no single value**. e cos ω = 0.00433 ± 0.00149, e sin ω = −0.00461 ± 0.00087 | Table 2 | empty | none |
| Ducrot, Hirano | not reported for planet e (Hirano fixes circular orbits) | n/a | empty | none |

- **Method and assumptions.** Grimm fitted √e cos ω and √e sin ω with no priors, e < 0.2, coplanar orbits, inclinations fixed to π/2, M★ fixed 0.09 M☉; its Section 6.2 says "below 0.025 for all planets" while the Figure 7 caption says "below 0.015" (internal inconsistency). Agol fitted the eccentricity vector with a prior peaked at zero. The magnitude √(0.00433² + 0.00461²) ≈ 0.0063 is **my arithmetic**, not a published value.
- **Disagreement.** 0.085 (limit), 0.0051 (fit) and the Agol components are different kinds of quantity. They are not in conflict, but they are not comparable either. The factor of about 17 noted in the plan is between an upper limit and a fit, so it is not a real disagreement.
- **Status:** Grimm **VERIFIED** (value). Gillon **VERIFIED** only if stored as an **upper limit** (maps to the existing `LimitFlag`). Agol none.
- **Recommended primary:** **none.** There is no model-independent measured eccentricity. Grimm's 0.0051 ± 0.00058 depends on a fixed stellar mass, coplanar edge-on orbits, and an N-body model, and is not suitable as the single page value. Omit eccentricity from the key properties (the existing rule: a property with no primary is omitted). Store the Grimm value and the Gillon limit only if you want them in "Explore the Science"; the owner decides. (U14 part.)

### 3.6 Orbital inclination (°)

| Paper | Paper value | Location | Fixture | Difference |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 89.86 (−0.12/+0.10) | Table 1 | 89.86 (−0.12/+0.10) | none |
| Agol 2021 | **89.793 ± 0.048** | Table 5 | 89.793 ± 0.048 | none |
| Ducrot 2020 | 89.663 ± 0.092 | Table 4 | 89.663 ± 0.092 | none |
| Grimm 2018 | not measured: fixed to π/2 (Section 3.3) | n/a | empty | none (correctly empty) |

- **Method.** Photodynamic or global transit fits of Spitzer photometry. Agol derives it from the impact parameter with Winn (2010) Eq. 12, which neglects eccentricity; b/R★ = 0.191 ± 0.041. Gillon assumed circular orbits.
- **Consistency.** Agol vs Ducrot 1.25 σ, Gillon vs Agol 0.56 σ: consistent.
- **Status:** **VERIFIED** (all three).
- **Recommended primary:** **Agol 2021, 89.793 ± 0.048°**, the smallest uncertainty and the same fit as radius and period inputs.

### 3.7 Equilibrium temperature (K)

| Paper | Paper value | Location | Fixture | Assumption stated |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 251.3 ± 4.9 | Table 1, footnote b | 251.3 ± 4.9 | "Assuming a null Bond albedo." No redistribution factor stated |
| Ducrot 2020 | 249.7 ± 2.4 | Table 4, footnote b | 249.7 ± 2.4 | Teq = [(1 − A)·Sp/(4σ)]^¼ with a null Bond albedo (A = 0). Heat redistribution not named as such |
| Agol 2021 | not reported in the text read (Figure 12 is coloured by it, no value) | n/a | empty | n/a |
| Grimm 2018 | not reported | n/a | empty | n/a |

- **What it is.** A calculated zero-albedo equilibrium temperature from the star's luminosity and the orbit. It is not a measured temperature and says nothing about a surface, an atmosphere or habitability. Both papers use a null Bond albedo (A = 0), which is a modelling choice.
- **Consistency.** Gillon vs Ducrot: 1.6 K, 0.29 σ.
- **Unit anomaly (UNRESOLVED).** Ducrot's table labels its irradiation row "S⊙" (solar units). The value 0.645 is physically about 0.65 of the **Earth's** insolation, and the archive lists it as S⊕. The label is probably a typo in the paper, but I cannot confirm that from the unread published version.
- **Status:** **VERIFIED** (both values, fixture = paper).
- **Recommended primary:** **Ducrot 2020, 249.7 ± 2.4 K**, with value kind DERIVED, because it is the newer, tighter value with the formula and albedo stated. Gillon's 251.3 ± 4.9 K stays a non-primary row. This property is not in the default Agol row, so choosing it is an explicit reviewer decision. Visitor wording must say "calculated, assuming zero albedo, not a surface temperature".

### 3.8 Density

| Paper | Paper value | Location | Fixture (g/cm³) | Difference |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 0.80 ± 0.76 ρ⊕ | Table 1 | 4.4 ± 4.2 | Archive converted ρ⊕ to g/cm³ |
| Grimm 2018 | 1.024 (−0.070/+0.076) ρ⊕ (Table 2 gives no g/cm³ value) | Table 2 | 5.646 (−0.386/+0.419) | Archive converted |
| Agol 2021 | **4.885 (−0.182/+0.168) g/cm³** and **0.889 (−0.033/+0.030) ρ⊕** | Table 6 | **4.901605 (−0.181949/+0.165408)** | Archive differs from the paper's printed g/cm³ by 0.017 (0.3%); its numbers equal 0.889/0.033/0.030 ρ⊕ times about 5.514 |
| Ducrot, Hirano | not reported (Ducrot's Table 3 density is the *stellar* density) | n/a | empty | none |

- **Archive conversion.** The ratios 5.646/1.024, 4.4/0.80 and the Agol uncertainties all imply a factor of about 5.514 g/cm³ per ρ⊕ (the value Agol's text gives for Earth's mean density). That factor is my inference from the numbers, not a documented archive rule.
- **Agol's internal inconsistency (UNRESOLVED).** 4.885 ÷ 5.514 = 0.886, but the paper also prints 0.889 ρ⊕. I cannot tell whether this is rounding of posterior medians or a typo, because the published PDF was not read.
- **Disagreement.** Agol 4.885 (+0.168) vs Grimm 5.646 (−0.386): 0.761 apart, 1.8 σ, and the 1 σ ranges (up to 5.053 and from 5.260) do not overlap, so "Studies differ" applies. Gillon's range overlaps both. All three derive from mass and radius, so this mirrors the Agol/Grimm mass difference plus differing radii, not an independent measurement.
- **Status:** Gillon and Grimm **VERIFIED** (in ρ⊕; the g/cm³ is an archive conversion). Agol: **CANDIDATE** (value in g/cm³ read in paper but conflicts with the archive and with its own ρ⊕ row).
- **Recommended primary:** **Agol 2021, 4.885 (−0.182/+0.168) g/cm³** as printed (the paper's own unit), **not** the archive's 4.901605. If the owner prefers a single unit, store the paper's ρ⊕ value and convert at display with a stated constant. A derived quantity (DERIVED) in all cases. Resolve the 0.886/0.889 question in the published PDF first.

### 3.9 Insolation (S⊕)

| Paper | Paper value | Location | Fixture | Difference |
| --- | --- | --- | --- | --- |
| Gillon 2017 | 0.662 ± 0.051 | Table 1 ("Irradiation Sp [S_Earth]") | 0.662 (±0.051) | none |
| Agol 2021 | **0.646 ± 0.025 S⊕** (also 0.879 ×10⁶ erg cm⁻² s⁻¹) | Table 6 | 0.646 ± 0.025 | none |
| Ducrot 2020 | 0.645 ± 0.025 (printed unit **S⊙**) | Table 4 | 0.645 ± 0.025 | Unit label (see 3.7) |
| Grimm, Hirano | not reported | n/a | empty | none |

- **Method.** Computed from the star's luminosity and the semi-major axis. Agol's defining formula was not read. Consistency: Agol vs Gillon 0.28 σ.
- **Status:** Gillon and Agol **VERIFIED**; Ducrot value verified, unit label **UNRESOLVED**.
- **Recommended primary:** **Agol 2021, 0.646 ± 0.025 S⊕** (unit stated as Earth units, same fit and stellar parameters).

## 4. Summary of recommended primaries (approved by the owner as candidate selections, subject to the outstanding paper checks: see section 9)

| Property | Recommended primary | Value | Kind (proposed) | Check level |
| --- | --- | --- | --- | --- |
| Radius | Agol 2021, Table 6 | 0.920 (−0.012/+0.013) R⊕ | MEASURED | VERIFIED |
| Mass | Agol 2021, Table 6 | 0.692 ± 0.022 M⊕ | MEASURED | VERIFIED |
| Orbital period | **Ducrot 2020**, Table 4 | 6.09956479 ± 0.00000178 d | MEASURED | VERIFIED value; meaning CANDIDATE |
| Semi-major axis | Agol 2021, Table 6 | 0.02925 ± 0.00025 au (**not** ±0.0025) | DERIVED | VERIFIED value; archive uncertainty corrected |
| Eccentricity | **none** | n/a | n/a | no suitable primary |
| Inclination | Agol 2021, Table 5 | 89.793 ± 0.048° | MEASURED | VERIFIED |
| Equilibrium temperature | **Ducrot 2020**, Table 4 | 249.7 ± 2.4 K | DERIVED | VERIFIED value; unit label for its inputs UNRESOLVED |
| Density | Agol 2021, Table 6 | 4.885 (−0.182/+0.168) g/cm³ | DERIVED | CANDIDATE |
| Insolation | Agol 2021, Table 6 | 0.646 ± 0.025 S⊕ | DERIVED | VERIFIED |

- **Never silently NASA's default.** Two of nine primaries are not the Agol (default) row, and the three Agol-derived items correct or qualify the archive row (semi-major axis uncertainty, period meaning, density).
- **No averaging.** No value was averaged or merged.
- **Value kinds and evidence labels** above are proposals for the reviewer. The existing `value_kind` and `evidence_label` rules and `SeedInvariants` still apply to any later seed.
- **Rows to keep as non-primary alternates** if stored: Gillon (all), Grimm (radius, mass, density, eccentricity, semi-major axis with the caveat in 3.4), Ducrot radii (not in the archive), Gillon eccentricity as an upper limit, Gillon temperature and insolation. Hirano's period is not suitable. Agol's period only with a qualifier.

## 5. Distance from Earth (U4 / V7)

**Status: CANDIDATE only. The Gaia DR3 record was retrieved and a distance was computed from it, but the source review is not complete, so the distance is not VERIFIED and no final value is approved.**

### 5.1 What was retrieved

The ESA Gaia archive returned only a landing page to the fetch tool (and VizieR's main server and SIMBAD returned 404 or timed out), so the record below comes from **two third-party mirrors**, which agree: the Heidelberg ARI Gaia DR3 TAP service (all fields) and the VizieR catalogue `I/355/gaiadr3` on the CfA mirror (cross-check of position, parallax, proper motion, RUWE, magnitudes). Read on 2026-12-01.

| Field | Value as returned |
| --- | --- |
| **Gaia DR3 source_id** | **2635476908753563008** |
| Position, epoch 2016.0 | RA 346.6265216276°, Dec −5.0435283194° |
| **Parallax** | **80.21231612635748 mas** |
| **Parallax uncertainty** | **0.07160574 mas** (parallax_over_error 1120.194) |
| Proper motion | pmra 930.7875 mas/yr, pmdec −479.0375 mas/yr |
| **astrometric_params_solved** | **31** (see 5.3) |
| nu_eff_used_in_astrometry | 1.1423253 µm⁻¹ |
| pseudocolour | blank in the response (NOT OBTAINED) |
| ecl_lat | 0.6297° |
| G, BP−RP | 15.622554 mag, 4.9018507 mag |
| RUWE | 1.0505682 |
| astrometric_excess_noise | 0.47338536 mas (its significance was not retrieved) |
| astrometric_n_good_obs_al, visibility_periods_used | 220, 15 |
| duplicated_source | 0 |

**Identification.** Not from memory. Of 31 sources within 180″ of the J2000 position, only three have a proper motion above 50 mas/yr; this is the only one with a proper motion of hundreds of mas/yr and a parallax near 80 mas. Its epoch-2016 position lies about 16″ east and 8″ south of the J2000 position, which is what its proper motion predicts over about 16 years (my arithmetic, residual about 1″). The NASA archive's parallax (80.45 mas) was used only as a plausibility check, not as an input.

### 5.2 Gaia EDR3 and DR3 are the same astrometry

Gaia DR3 did **not** re-measure TRAPPIST-1. The DR3 summary paper's abstract says DR3 contains the same source list, positions, proper motions, parallaxes and broad-band photometry that were already in Gaia Early Data Release 3 (EDR3). The EDR3 summary paper states that astrometry and photometry would not be updated between EDR3 and DR3, and the EDR3 astrometric-solution paper says the basic astrometry for DR3 sources has already been provided in EDR3 and will not change. (Read in the introductions of arXiv:2208.00211, 2012.01533 and 2012.03380; the DR3 summary's section 3 wording was seen only in an automated summary.)

Consequences for citation and wording:

- The parallax above is **the EDR3 parallax, reissued in DR3**. It is not an independent, newer measurement, and it must not be described as "DR3 confirms EDR3".
- The astrometry should be cited to the EDR3 papers (the EDR3 summary and the EDR3 astrometric solution, Lindegren et al. 2021) as well as to DR3. **UNRESOLVED:** the journal references and DOIs of those EDR3 papers were not confirmed from the pages read (arXiv prints the EDR3 summary's journal reference as an erratum entry, "A&A 650, C3", with a DOI ending in "e"). The DR3 summary paper's A&A 674, A1 and DOI 10.1051/0004-6361/202243940 were confirmed through Crossref earlier.
- The NASA archive's distance (12.4299 pc, parallax 80.4512 ± 0.1211 mas) cites **Gaia DR2**, a different release. The two parallaxes differ by 0.239 mas, which is 1.7 σ of their combined stated uncertainties (my arithmetic). I did not read the DR2 catalogue record; the DR2 figure is NASA's.

### 5.3 Systematic corrections and assumptions

| Item | Finding | Applied? |
| --- | --- | --- |
| Astrometric solution | `astrometric_params_solved` = 31. The EDR3 astrometric-solution paper's section 2.3 is said (in an automated summary only) to define 31 as a standard five-parameter solution and 95 as six-parameter. **That meaning is not confirmed verbatim.** The blank pseudocolour is consistent with a five-parameter solution but does not prove it | n/a |
| Global parallax zero point | EDR3 parallaxes carry a systematic offset. The EDR3 papers give about −17 µas as the median quasar parallax (weighted mean about −21 µas). Lindegren et al. give a **tentative** correction as a function of G, colour and ecliptic latitude; their abstract says a definitive recipe is not possible and that the expressions are for use at the researcher's discretion | **No** |
| Why the recipe was not applied | The recipe was derived from quasars with ν_eff of about 1.24 to 1.72 µm⁻¹ and G of about 13.4 to 21.0, and the paper says it is in practice valid only where quasars populate the space (not redder than ν_eff about 1.48, not brighter than G about 14). This star has **ν_eff = 1.142 µm⁻¹** (BP−RP = 4.90), far redder than the validated range. G = 15.62 is inside the magnitude range. The correction code (ESA's EDR3 code page, named in the arXiv comments) was not run | **No** |
| Size of the effect, illustration only | Shifting the parallax by +0.017 mas (the global quasar median, not a valid correction for this colour) would change the distance by about −0.0026 pc (−0.02%) | **No** |
| Parallax uncertainty | The EDR3 solution paper states that the published standard uncertainties are already adjusted for excess noise and should not be inflated further from goodness-of-fit statistics. I found **no** statement that parallax uncertainties are underestimated (not found in the portions read; sections 2.3 to 5.2 of that paper were seen only in summary). It also cautions that excess-noise statistics need care at colour extremes, and this star is at one (extract truncated) | Taken as stated |
| Data-quality flags | RUWE 1.0506; duplicated_source 0; astrometric_excess_noise 0.473 mas with no significance retrieved; five-parameter solution assumed (see above). The usual RUWE threshold was not looked up | Reported only |
| Angular covariance and other systematics | Not looked up | **No** |

### 5.4 Distance calculation and uncertainty treatment

- **Method.** Inverse of the parallax: d = 1000 ÷ ϖ(mas) pc. **No zero-point correction, no prior.**
- **Result.** d = 1000 ÷ 80.21231612635748 = **12.4669 pc**. Propagated statistical uncertainty σ_d = d × σ_ϖ/ϖ = 12.4669 × 0.07160574/80.21232 = **±0.0111 pc** (0.089%). In light-years (× 3.261563777, a constant that still needs a reviewed source, U5): **40.66 ± 0.04 ly**.
- **What the uncertainty omits.** The zero-point systematic, angular covariance, and the constant. It is a statistical figure only.
- **Why inversion is acceptable here (my judgement).** At a parallax signal-to-noise of about 1,120, the difference between simple inversion and a prior-based distance is expected to be negligible. This was **not checked**: the Bailer-Jones et al. 2021 geometric distance (catalogue `I/352`, DOI 10.3847/1538-3881/abd806) could not be retrieved, and I did not read that paper's body.

### 5.5 Comparison of the candidate distances

| Source | Distance | Light-years | Note |
| --- | --- | --- | --- |
| Gaia DR3 (= EDR3), inverse parallax, no zero-point correction | 12.4669 ± 0.0111 pc | 40.66 ± 0.04 | This review. Mirrors, not the ESA archive |
| NASA archive, Gaia DR2 | 12.42988881 ± 0.0187 pc | 40.54 | Archive composite table; differs from DR3 by 0.30% |
| Gillon et al. 2017, Table 1 | 12.1 ± 0.4 pc | 39.5 | Cites Gillon et al. 2016; method not stated in the text read |

All three round to "about 40 light-years". That phrase is robust to the choice of source. A more precise figure is not yet approved.

### 5.6 What is still needed before the distance can be VERIFIED

1. Read the DR3 row directly from the ESA Gaia archive (the values above come from two mirrors).
2. Decide how to treat the zero point for a star outside the correction's validated colour range (apply nothing and state it, or adopt a documented method).
3. Retrieve the Bailer-Jones et al. 2021 geometric distance for the same source_id, or document why simple inversion is used.
4. Confirm the meaning of `astrometric_params_solved` = 31 from the paper's own text, and the EDR3 citation details.
5. Approve the parsec-to-light-year constant and its source (U5).
6. Owner approval of the final value and wording.

**Recommended wording until then:** "about 40 light-years". Distance is MEASURED (trigonometric parallax); light-years and light-travel time are DERIVED.

## 6. Disagreements, explained

| Topic | Finding | Cause | Action |
| --- | --- | --- | --- |
| Orbital period | Agol 6.101013 vs Ducrot 6.0995648 (0.0014 d) | Agol's P is an osculating Jacobi period at an epoch, not a mean transit period (CANDIDATE reading of its Table 2 caption) | Primary = Ducrot; qualify or omit Agol's row |
| Orbital period | Gillon vs Ducrot 4.5 σ | Different data and analysis; both are mean-period fits | "Studies differ" if both published |
| Density | Agol vs Grimm 1.8 σ, ranges do not overlap | Different mass and radius inputs; archive converted units from ρ⊕ | "Studies differ"; show both with their units |
| Density | Archive 4.9016 vs Agol printed 4.885 | Archive converted from ρ⊕ (about ×5.514) | Seed the paper's printed value; check 0.886 vs 0.889 |
| Eccentricity | upper limit vs fits vs components | Different quantities and assumptions | No primary; omit from key properties |
| Semi-major axis | Archive Agol ±0.0025 vs paper ±0.00025 | Archive uncertainty 10× the paper's (cause unestablished) | Seed the paper's value |
| Semi-major axis | Gillon 0.02817 vs Agol 0.02925 | Gillon assumed M★ = 0.0802 M☉, Agol 0.0898 | Explained, no action |
| Equilibrium temperature | Gillon 251.3 vs Ducrot 249.7 | Consistent (0.29 σ); both null Bond albedo | Primary = Ducrot; label as calculated |
| Radius | Ducrot 0.944 vs Agol 0.920 | Consistent (0.86 σ); archive omits Ducrot | Note only |
| Mass | Agol 0.692 vs Grimm 0.772 | Consistent (1.0 σ) | Primary = Agol |

## 7. Corrections this finding implies for earlier documents

1. `docs/TRAPPIST-1e_VISITOR_EXPERIENCE_PLAN.md` section 2.2 and fact F6 use Agol's semi-major-axis uncertainty of 0.0025 au (8.5%). The paper gives 0.00025 au (0.9%). The "about ±9%" on the star's apparent size was therefore wrong (the relative uncertainty from *a* is 0.85%, and the stellar radius adds 1.09%). **Corrected in the plan on 2026-12-01** (F6, T3 and the fixture-table annotation). The F6 calculation also had a mislabelled intermediate (a half-angle called a diameter), now fixed.
2. The plan lists an "eccentricity differs by a factor of about 17" disagreement. It compares an upper limit with a fit and is not a true disagreement (section 3.5). **Corrected in the plan on 2026-12-01.**
3. The plan treats F1 "year length" as one measured quantity. The visible "about 6.1 days" holds, but the exact period depends on which paper and on the osculating versus mean distinction (section 3.3). **Corrected in the plan on 2026-12-01.**

## 8. Unresolved issues

| ID | Issue |
| --- | --- |
| V1 | Published versions of Gillon (Nature), Grimm (A&A) and Ducrot (A&A) were not read; preprint or manuscript values may differ. Spot-check the nine primaries in the publisher PDFs |
| V2 | Ducrot Table 4 period: confirm it is defined as a mean period |
| V3 | Ducrot irradiation unit printed as S⊙; confirm S⊕ in the published paper |
| V4 | Agol density 4.885 g/cm³ versus 0.889 ρ⊕ inconsistency; confirm in the published PDF |
| V5 | Agol equilibrium temperature: confirm absence across the full paper (portions unread) |
| V6 | Archive's ±0.0025 au for Agol: cause unknown; consider reporting it to the archive |
| V7 | Gaia DR3 record retrieved from mirrors (source_id 2635476908753563008, parallax 80.2123 ± 0.0716 mas) and distance computed as 12.4669 ± 0.0111 pc, **CANDIDATE only**. Open: read the ESA archive row, decide the zero-point treatment (the star is outside the correction's validated colour range), retrieve the Bailer-Jones distance, confirm solution type and EDR3 citations (section 5.6) |
| V8 | Grimm journal reference (volume and article number) not confirmed from the pages read |
| V9 | Owner decisions: approve the primary selections in section 4, the "no eccentricity primary" choice, and which alternates to store (this closes U1 and U14 only after your approval) |

## 9. Owner decision (recorded 2026-12-01)

The owner approved the recommended primary selections in section 4 as **approved candidate selections**, including **no primary for eccentricity** (omit it from the key properties) and Ducrot 2020 for orbital period and equilibrium temperature. They are not final: each stays subject to the outstanding paper checks below. The selection part of U1 and U14 are decided provisionally on that basis.

**Approved with conditions still open.** Approval does not clear V1 to V8. Before any V2 seed: the nine primaries are spot-checked in the publisher PDFs (V1); the Ducrot period definition and the Ducrot irradiation unit are confirmed (V2, V3); the Agol density inconsistency is resolved (V4), after which the density primary stays a CANDIDATE; and a Gaia DR3 parallax is read (V7), with the archive's Gaia DR2 value as the interim candidate. Which non-primary alternates to store is still to be decided. No measurement is marked `VERIFIED` in the database by this decision.

## 10. What was not done

No V2 seed, migration, Java, API, DTO or database change. No measurement was inserted, published or marked `VERIFIED`. No existing primary was changed. Nothing was committed or pushed.
