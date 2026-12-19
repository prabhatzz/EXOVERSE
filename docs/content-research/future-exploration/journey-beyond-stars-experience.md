# Experience Proposal: Beyond the Stars (earlier working title: Journey Beyond the Stars) (PROPOSED)

**Status:** PROPOSED experience concept and visual/technical architecture. Created 2026-12-16; revised 2026-12-16 after the decision review; **revised again 2026-12-16 in the final owner review** against the owner's Visual and Interaction Specification decisions (held, uncommitted, in the preserved stash `stash@{0}`): asset hosting (VIS-D19), the poster (O8), the scene class (O1, R-2), lighting and rejected looks (spec §9), the companion (VIS-C5), and the name. **This is not permission to implement.** No code, dependency, asset, experience type or seed data is created.

**About the name.** In the owner's five-layer model, "L4 Journey" means continuous travel between destinations. It is gated by the K7 sequence and is not in Release 1 (SRS FR-07 clarification). This experience is **not** L4: it is one L3 observatory scene whose chapters are camera moves inside that scene, as spec §19.4 reasons for the branching timeline. To avoid confusion, the working title is changed to **"Beyond the Stars"**, and chapter 3 is renamed "The Voyage". The visitor-facing title is the owner's call.
**Topic:** attached to the proposed hub, Futuristic Spacecraft & Extraordinary Space Travel ([futuristic-spacecraft.md](futuristic-spacecraft.md)), in the collection Future Spacecraft & Space Travel. One PUBLISHED experience per topic, so this would be the hub's only experience. The child topics (light-sail probes, warp drive and so on) keep their own experience slots free. *(Hub content-model review, 2026-12-16: the hub is recommended to become an ESTABLISHED entry topic, working title "The Interstellar Gap: Humanity and the Limits of Space Travel" (not approved). The experience keeps its own SPECULATIVE label and still attaches there (DECISION-REVIEW H5, H18).)*
**Technology decision (owner, 2026-12-16):** Three.js through React Three Fiber, plus GSAP. Anime.js stays optional and is not introduced without a clear, effect-specific justification. The approved stack is unchanged.
**Roadmap position:** SRS milestone table, "Expansion: Spacecraft Vault, Asterion concept, propulsion lab — Later". No milestone changes.

---

## 1. Purpose

**Let a visitor feel how far the stars are, try the ideas that might get us there, and see honestly which ideas are real, which are on paper, and which are speculation.**

### Success looks like

A visitor leaves knowing:

1. even our fastest spacecraft would take thousands of years to reach another star;
2. light-sail probes have a detailed published plan, and it is for chip-sized probes, not people (corrected in the final review: "the most concrete plan" was an unsupported superlative, the same problem as W3);
3. time slows for fast travellers (this is real);
4. warp drives and wormholes are equations, not machines, and they know *why*.

---

## 2. Constraints this proposal respects

| Source | Constraint | How the proposal meets it |
|---|---|---|
| SRS §2.2 | "Do not attempt to model a physically operational wormhole, warp drive or inter-universe vehicle." | Warp and wormhole are **inspection exhibits** with no "launch", "engage" or "travel" control, no faster-than-light flight animation, and no arrival scene |
| SRS §2.2 | "Do not build a full-scale space simulator or… spacecraft engineering CAD tool." | It is a guided, chaptered narrative: no free flight, no orbital mechanics, no design editor |
| Owner, 2026-12-16 | Near-light-speed travel and generation ships may be hypothetical journeys, with realistic limits | Allowed as journeys, each with a "What stops us today" panel |
| Owner, 2026-12-16 | Never simulate a theoretical technology as though it has been demonstrated | Speculative and proposed craft carry a persistent tier badge and hypothetical-visualisation label; no invented performance readouts |
| Visual Guide §6 | Spacecraft are split into four tiers; Asterion is fiction; wormhole scenes are visibly hypothetical | The tier badge sits on every craft, in every view, including fallbacks. Asterion is excluded (later, separate) |
| Visual Guide §7–§8 | 200–500 ms UI transitions; reduced motion; pause off-screen; lazy-load 3D; lower detail on low-power devices | See §7 |
| Visual Guide §10 | No neon overload, no autoplay audio, no overloaded 3D on first load | See §5 and §7 |
| Performance doc (M6 row) | Lazy-loaded viewer, compressed assets, preview and fallback states, device testing; no promised frame rate | See §7 |
| Experience bundle rules | `experienceType` comes from the approved vocabulary, `PLANET_VIEWER` only (enforced by `ExperienceBundleValidator.APPROVED_TYPES`; the database column is free text). Add a type only together with an approved experience. Each topic at most one PUBLISHED experience; **every experience has its own required evidence label** | `SPACECRAFT_JOURNEY` stays a **conceptual working name** until the experience is approved for build in the Expansion phase. Experience label: SPECULATIVE (§5a) |
| VIS-D19, O5 | No large models, textures or audio in Git; hosting resolved before substantial assets are integrated; M8 S3/CloudFront is the default | §6.3 item 7 (corrected in the final review) |
| O1, O8, R-1 to R-3 | A published experience has a scene class and caption; exactly one poster, rendered from the scene, with the scene's class; a composite is never more observational than its least observational part | §5a |
| VIS-C2 | No 3D asset before the visitor enters | §7.1 |
| Spec §9 (rejected looks) | No neon, glossy product-hero rendering, glowing outlines or decorative telemetry | §5 |
| VIS-C5, VIS-C9 | The companion is restrained, never obstructs, and outside the canvas leaves the class unchanged | §5b |
| SRS FR-07 clarification; K7 | No continuous travel between destinations (L4) in Release 1 | Not L4: one scene with chapters (see "About the name") |

---

## 3. The visitor journey

There are five chapters. The visitor moves with "Next" or by choosing a craft. The camera never moves unless the visitor asks for the next chapter.

| # | Chapter | What happens | Tier and label |
|---|---|---|---|
| 1 | **The Hangar** | Craft stand in four bays, one per tier: *Real spacecraft*, *Studied by scientists*, *Designed on paper*, *Speculative* (Visual Guide order). Each has a 3D model, its badge and a one-line premise. **The Speculative bay shows the near-light ship as a vessel, but the warp drive and the wormhole as diagrams of curved space, never as ships.** The visitor picks one. | The badge is always visible |
| 2 | **The Gap** | A scale journey: Earth → Voyager 1 at one light-day (November 2026) → Proxima at about 1,540 light-days. A distance bar fills; the visitor sees how tiny Voyager's progress is. | Observed (Voyager); Derived (light-days) |
| 3 | **The Voyage** | Only for voyage-eligible craft (table below). A stylised flight with a **dual clock**: Earth time and ship time. A "What stops us today" panel opens beside it. | The craft's tier plus a "Hypothetical journey" label |
| 4 | **The Inspection Bay** | For the warp drive and the wormhole. The visitor rotates a **diagram of curved space**: the warp bubble (space contracting ahead, expanding behind) or the wormhole throat. Hotspots explain exotic matter, the energy problem and the missing acceleration mechanism. **The energy ladder** (added in the final review): a log-scale bar of the published estimates for a ship-sized warp bubble, each with its source: about ten orders of magnitude above the visible universe's mass (SC-09); about a quarter of the Sun's mass if the walls could be 1 m thick (SC-09); "two orders of magnitude" less after optimisation (SC-12); a positive-energy claim marked **Disputed** (SC-10, SC-11). The visitor sees *why* it is not an engineering problem. **There is no travel control.** | Speculative · "Hypothetical visualisation: not a working vehicle" |
| 5 | **Race to Proxima** | A comparison of every craft's travel time, with its assumptions shown. Warp and wormhole rows read "No travel time: the physics is unknown". | Mixed, per row |

### Which craft get which treatment

| Craft | Tier | Chapter 3 journey? | Chapter 4 inspection? | Notes |
|---|---|---|---|---|
| Voyager 1 | Existing | Yes, as the baseline | n/a | Real speed (17 km/s); about 74,000 years to Proxima's distance (Derived; Voyager is not heading there) |
| Parker Solar Probe | Existing | No: Hangar and comparison only | n/a | It is bound to the Sun; its top speed is used only as a hypothetical "if it kept going" comparison (Derived) |
| IKAROS | Existing (retired) | No: Hangar only | n/a | The sail that proved light can push a spacecraft; shown beside the light-sail probe |
| Light-sail probe (Starshot design) | Proposed design | Yes: about 20 years, about 0.2 c | n/a | A probe, **not crewed**; shows the laser array, the sail and dust erosion. A status chip reads "Programme on hold (2025)" (SC-25). *Refinement review, 2026-12-16:* a former sail-team lead calls it paused since 2024, not cancelled (SC-28); both sources agree it is on hold, so the chip stays accurate, and it must never suggest the mission is operational |
| Antimatter-propelled craft | Researched concept | No journey; an engine **cutaway** only | n/a | There is no published vehicle design, so no speed or range readout. Shows the CERN "one light bulb" scale |
| Generation ship | Researched concept | Yes: a centuries-long voyage | n/a | Shows generations passing; "98 people under one study's assumptions" (SC-16). Not Asterion |
| Near-light crewed ship | Speculative | Yes: the dual clock at a chosen speed | n/a | Time dilation is real (Established); the ship is speculative. No propulsion is shown as working |
| Warp-drive concept | Speculative | **No** | Yes | Never moves; never shows faster-than-light travel |
| Wormhole concept | Speculative | **No** | Yes | Never traversed |
| Intergalactic concept | Speculative | No | No | A text panel only, with the Andromeda distance (Observed) and the Hubble image |

### Chapter 3: what the visitor controls

- **Speed (near-light ship only):** a slider from 0.1 c to 0.99 c. The ship clock and Earth clock update from γ = 1/√(1 − v²/c²). The trip time to Proxima's distance (4.22 ly) is shown at **constant speed, ignoring acceleration and deceleration**. Every number is badged **Derived**, with the formula one tap away.
- **"What stops us today" panel:** always open beside the flight, never behind a toggle. Its content comes from the topic's concept cards, for example:
  - for the near-light ship: energy, dust impacts, slowing down;
  - for the generation ship: closed life support, radiation, society and ethics.
- **No invented engineering:** no thrust, fuel mass or power numbers for any craft whose sources don't publish them. Starshot shows only SC-06 figures, such as the 4.1 m sail, 9 minutes of acceleration and 0.2 c.

### Chapter 5: Race to Proxima (draft rows)

| Craft | Time to Proxima's distance | Basis | Kind |
|---|---|---|---|
| Voyager 1 speed | More than 70,000 years | 4.22 ly ÷ 17.0 km/s | Derived (hypothetical heading) |
| Parker top speed, sustained | Thousands of years (≈ 6,600) | 4.22 ly ÷ ≈ 192 km/s | Derived (hypothetical) |
| Generation ship (one study) | 6,300 years | SC-16 assumption | Model assumption |
| Starshot probe | About 20 years | SC-05 | Proposed design (probe only) |
| Near-light ship at 0.866 c | ≈ 4.9 years on Earth; ≈ 2.4 years on board | 4.22 ly ÷ 0.866 c; ÷ γ ≈ 2 | Derived; speculative vehicle |
| Warp drive | No figure | The physics is unknown | Speculative |
| Wormhole | No figure | The physics is unknown | Speculative |

---

## 4. Educational purpose

| Chapter | The lesson | The misconception it prevents |
|---|---|---|
| The Gap | Space is vastly bigger than our fastest craft | "We could get there with a better rocket" |
| Voyage: light sail | A published design study exists for gram-scale probes; none has been built (wording revised 2026-12-16 from "a real plan exists") | "Humans could go on Starshot"; "Starshot is flying" |
| Voyage: near-light | Time dilation is real; the ship isn't | "Time dilation is science fiction" |
| Voyage: generation ship | Slow travel trades speed for lifetimes | "Someone has designed one" |
| Inspection Bay | Warp drives and wormholes need exotic matter and impossible energies | "Warp drives are just an engineering problem" |
| Race to Proxima | Compare honestly, with assumptions shown | "All these options are equally real" |

---

## 5. Visual direction: spacecraft design language

The goal is cinematic, detailed, scientifically inspired craft that still look like Exoverse: dark, calm and precise, with "light used as information" rather than decoration.

**Overall rules:**

- **Engineering realism over spectacle.** Visible radiators, shielding, trusses, tanks and sail rigging. No glowing neon hulls and no lens-flare storms (Visual Guide §10).
- **Lighting (corrected in the final review):** one cold key light from the Sun or the destination star, a dark fill and **one glow only**, following the proposed shared lighting language (spec §4.3). There is no coloured rim light: ice is a UI accent, never a scene light.
- **Palette:** hull materials in neutral greys and warm metals. Ice (`#70D6E8`) is reserved for interactive hotspots, selected states and key measured values. Amber is used only for Speculative chips. Violet is used only for comparison series.
- **Typography in the scene:** IBM Plex Mono for derived readouts, and Inter for labels, as proposed in the Homepage Breakdown.
- **Environments:** the Sun and Proxima as lit spheres at diagrammatic scale. The starfield follows §6.4 (a real catalogue where practical; otherwise labelled "Illustrative sky"). Random stars are never presented as the real sky, following the M6 rule.

### Tier-coded rendering

The tier is visible in the rendering itself, not only in the badge.

| Tier | Rendering treatment | Why |
|---|---|---|
| **Existing** | Physically based materials, true colours, matte and documentary in tone: **no glossy product-hero rendering** (spec §9 rejects it). Geometry from licensed NASA or JAXA 3D resources or published drawings. | It is real, so it looks real, but like a photograph, not an advertisement |
| **Proposed design** | Physically based materials plus fine "blueprint" annotation lines showing the published dimensions (for example the 4.1 m sail) | Designed, with numbers, but not built |
| **Researched concept** | A semi-schematic cutaway: clean materials, visible internal systems, a light construction grid | An idea under study, not a vehicle |
| **Speculative** | Detailed and cinematic, but in a restrained **"conceptual glass"** treatment: translucent hull panels, thin edge lines in `mist` (#A7B4C7), over a faint construction grid. **No glow bloom and no ice**, because ice is reserved for interaction and the Visual Guide §10 bans excessive glow and neon. A persistent "Hypothetical visualisation: not a real or working vehicle" label is always visible. | It must never be mistaken for a real vehicle, even in a screenshot, and it must not look like a sci-fi hologram of a real machine either |

Every static poster and screenshot rendered from the scene **burns in** the tier badge and image class, so the label travels with the image.

### 5a. Classification and labels (added in the final review)

| Item | Value | Basis |
|---|---|---|
| **Experience evidence label** (required, one per experience) | **SPECULATIVE** | The experience's subject, human travel to the stars, is speculative. Each craft and claim shows its own tier and label inside |
| **Scene class** (approved model; needs the M6 migration) | **○ ARTIST_IMPRESSION + "Hypothetical"** | The composite rule (R-2): the scene contains in-house speculative vessels, so it can be no more observational than ○. Individual media keep their own classes |
| **Poster** (O8, R-3) | Exactly one, rendered from the Hangar's opening view; class ○; **no companion**; tier badges burned in | R-3, VIS-C5 condition 5 |
| **Chapter classes** | Shown per chapter in the information panel: The Gap ◎ (a diagram, to scale where stated); the Inspection Bay ◎ + "Hypothetical"; the Hangar and the Voyage ○ | The scene's one class stays ○; chapter marks are honest detail, never a higher claim |

### 5b. The astronaut companion (VIS-C5)

- **Where:** only at the Hangar entrance, as a pre-rendered layer outside the canvas, giving human scale beside the craft. It leaves the scene class unchanged (VIS-C9).
- **Never aboard a craft.** Placing an astronaut in a speculative vessel would imply the vessel carries people, and the light-sail probe is uncrewed.
- It steps aside when a craft is selected, and it counts as one of the two animated layers (VIS-D12).
- **Scheduling:** Q-U (open). Nothing is scheduled here.

---

## 6. Technical architecture: Three.js and GSAP

### 6.1 Responsibilities

| Responsibility | Three.js (via React Three Fiber) | GSAP |
|---|---|---|
| Spacecraft models (glTF/GLB), levels of detail, instancing | ✔ | |
| Materials, physically based lighting, environment maps | ✔ | |
| Camera rig and its constraints (OrbitControls in the Hangar and the Inspection Bay) | ✔ | |
| **Camera choreography** between chapters (dolly, orbit, pull-back to scale) | Provides the camera | ✔ tweens camera position and target |
| Flight sequences (sail deployment, generation ship time-lapse) | Owns the objects | ✔ timelines drive their properties |
| Hotspot raycasting and selection | ✔ | |
| UI panels, chapter transitions, text reveals, badge entrances | | ✔ |
| Dual-clock readouts and distance-bar fills | | ✔ (number and progress tweens) |
| Scroll-driven sections | | Not used inside the experience (no scroll hijacking). ScrollTrigger only on the topic page's teaser, if anywhere. |

**Where they meet:**

1. **One rendering mode.** The canvas uses `frameloop="demand"`, as in the M6 viewer, so the GPU is idle unless something changes.
2. **GSAP asks for frames.** GSAP timelines animate plain values or Three.js object properties, and call R3F's `invalidate()` in `onUpdate`. When a timeline is not playing, nothing renders.
3. **Cleanup.** Every timeline is created inside a GSAP context tied to the React component, and reverted on unmount.
4. **Reduced motion.** GSAP's `matchMedia` branches on `prefers-reduced-motion: reduce`. Under reduced motion, timelines jump to their end state (`progress(1)`) or are skipped, and the camera cuts instead of flying.
5. **Hidden tabs.** On `visibilitychange`, the global GSAP timeline is paused, so no rendering is requested while the tab is hidden.

**Anime.js:** not used. Nothing in this design needs an effect that GSAP and Three.js cannot provide.

### 6.2 Proposed module layout

These are responsibilities, not files to create now.

| Module | Role |
|---|---|
| Launcher (reuses the M6 `ExperienceLauncher` pattern) | WebGL 2 probe and reduced-motion check on Launch; loading, error and fallback states |
| Journey shell | Chapter state, Next and Back, the persistent status bar, focus management |
| Scene chunk (lazy) | The R3F `<Canvas>`, camera rig, lights, environment |
| Craft loader | Loads one craft's GLB on selection; preloads the next only on hover or focus intent |
| Choreography | GSAP timelines per chapter; the `invalidate()` bridge |
| Content adapter | Reads the approved topic content, tier, labels and sources from the API; computes Derived values from stored inputs |
| Static journey | The full non-3D fallback (§7.4) |

### 6.3 Shared spacecraft asset strategy (for this experience and a future Spacecraft Vault)

**Principle: one canonical, labelled asset per craft, reused everywhere.** No experience keeps a private copy.

**1. How it fits the existing schema, and where it doesn't.**
- `media_asset` already supports `media_type = MODEL_3D`, with `caption`, `alt_text`, `creator`, `license` and `model_format`.
- `topic_media` links an asset to a topic. A craft with its own topic owns its model through that topic (for example `light-sail-probes`). Real craft that stay hub sections (Voyager 1, Parker, IKAROS; futuristic-spacecraft.md §2) link their models to the hub topic, and move with them if they later get their own topics.
- Beyond the Stars, and later the Spacecraft Vault, reference the same media asset.
- **Two gaps:**
  1. **Visual class on models.** V1 **forbids** `image_class` on `MODEL_3D` rows. The owner's approved model (O5, O7) renames it `visual_class` and **requires** it on `IMAGE`, `VIDEO` and `MODEL_3D`, through an M6 migration that is approved but not yet written. Until then, only posters carry a class.
  2. There is **no field for tier**, nor for the sources of a model's dimensions.

  Until the owner decides otherwise, the tier and the "Hypothetical visualisation" wording would have to live in the 500-character `caption`, and the rest in the asset record below (documentation, not the database). **No schema change is proposed here**; this is listed as a deferred decision (DECISION-REVIEW §2.9, decision 9.3).

**2. One master, several outputs.** From each master model:
- a **hero** GLB;
- a **mobile** GLB (lower detail);
- **posters** (pre-rendered stills for fallbacks, cards and sharing), with the tier badge and image class burned in.

**3. A metadata record for each asset:**
- the owning topic;
- **tier**;
- the image class of its **posters** (images only; see the schema gap above), plus the "Hypothetical" caption wording for speculative craft;
- the **sources for its dimensions** (for example SC-06 for the 4.1 m Starshot sail);
- what is **accurate and what is invented** (for example "hull detailing is artistic");
- licence and attribution (FR-08);
- the levels of detail and their triangle and texture counts;
- a version.

**4. Format:** glTF 2.0 / GLB, compressed with Draco or Meshopt, with KTX2 (Basis) textures. Budgets are set in the device-testing step, not assumed (performance doc).

**5. Real craft:** geometry from NASA or JAXA 3D resources only where the licence allows; otherwise built in-house from published drawings.

**6. Speculative craft:** in-house designs only, in the conceptual-glass style. The metadata marks every dimension as invented.

**7. Delivery (corrected in the final review):** **no model, texture or poster master goes into Git** (VIS-D19, O5 condition 5). Hosting must be resolved before substantial assets are integrated, and M8 S3/CloudFront is the default unless an earlier hosting decision is approved (open question Q-F). The earlier draft's "served as static assets with the frontend" conflicted with VIS-D19 and is withdrawn. Development uses local, git-ignored files.

**8. Vault reuse:** the Vault's "inspect" view is the Hangar model with OrbitControls, so the same asset, tier badge and caption appear.

### 6.4 Starfield

1. **Preferred:** a bright-star subset of a published star catalogue, with positions and magnitudes. It would be pre-processed offline into a small static file and rendered as one instanced point cloud. Which catalogue to use, its licence and its attribution are **to be chosen and sourced** (Expansion phase). Caption: "Stars from [catalogue], as seen from the Solar System".
2. **Fallback:** an illustrative starfield, **always captioned "Illustrative sky: not an accurate map of real stars"**.
3. **Never:** random stars presented as the real sky.

## 7. Performance, mobile, accessibility and fallbacks

### 7.1 Performance

- Nothing 3D loads until Launch (Visual Guide §7); the first chapter loads one craft only.
- `frameloop="demand"`, a pixel ratio capped at 2, and the default GPU preference, matching M6.
- Continuous rendering only while a flight timeline plays.
- Instanced starfield; no heavy post-processing by default. Bloom, if used, is only on capable desktops, behind the measured device tier.
- Test on low-, mid- and high-tier devices before setting budgets (the performance doc's M6 row).

### 7.2 Mobile

- Low detail levels; fewer stars; no post-processing.
- Panels become a bottom sheet (Visual Guide §8).
- Touch targets are at least 44 px. The Hangar becomes a swipeable row with buttons as well as swipe.

### 7.3 Reduced motion and accessibility

- With `prefers-reduced-motion`, the static journey opens directly (the M6 launcher order: reduced motion is checked first).
- If a visitor turns motion off mid-journey, the camera cuts instead of flying, timelines jump to their end, and the clocks show final values.
- Every hotspot has a keyboard path and a visible focus ring (ice).
- Every chapter has a text alternative that a screen reader reads as one region.
- No fact is available only on hover. The "What stops us today" panel is always visible.
- **Sound:** none by default; nothing autoplays.

### 7.4 Fallback: the Static Journey

This is used when there is no WebGL 2, when reduced motion is preferred, when the WebGL context is lost, or when the visitor chooses "Simple view".

- **The same five chapters** as a scrolling page.
- Pre-rendered posters of each craft from the same models. Each poster has its tier badge and image class burned in.
- The distance bar as an SVG.
- The dual clock as a table with the speed slider (numbers only).
- The Inspection Bay as annotated diagrams.
- Race to Proxima as an accessible data table.

**The labels and text are identical** to the 3D version. Only the presentation changes.

---

## 8. Scientific limitations, stated in the experience

1. Journeys are **hypothetical**. No craft shown here, except Voyager 1, Parker Solar Probe and IKAROS, exists.
2. Travel times assume constant speed and ignore acceleration, deceleration, trajectories and stopping. They are labelled Derived, with the formula shown.
3. The antimatter craft has no performance numbers because no vehicle design was reviewed. The engine cutaway shows a simulated nozzle concept only (SC-13).
4. The generation-ship crew figure is one model's output under its assumptions (SC-16). It is not a requirement.
5. **Warp and wormhole exhibits are inspections of equations.** They show what the maths describes and what it would need. They never show the concept working.
6. The scales in "The Gap" are diagrammatic where needed, and are labelled so.

---

## 9. Fit with the existing roadmap (no milestone changes)

| Existing milestone | What it already gives this proposal |
|---|---|
| **M6** (Release 1) | The pattern: a lazy scene chunk, the WebGL probe, reduced-motion first, a static fallback, `frameloop="demand"`, device testing. This proposal **reuses** that pattern and adds nothing to M6. |
| **M7** (Release 1) | GSAP enters the codebase with the homepage intro (Blueprint v0.3: "M7: Home hero… GSAP intro"). Its reduced-motion and cleanup conventions would be reused here. |
| **Expansion, "Later"** | Where this experience belongs, alongside the Spacecraft Vault and propulsion lab. It needs no new milestone. |

**Prerequisites before any build:**

1. an approved hub topic (published);
2. approved sources;
3. an approved experience type;
4. asset licences;
5. the tier definitions approved;
6. a device-test budget.

---

## 10. Decisions needed

These are collected in [DECISION-REVIEW.md](DECISION-REVIEW.md).

1. Keep `SPACECRAFT_JOURNEY` as a conceptual name until the experience is approved for build. Rename the working title to "Beyond the Stars" (the visitor title is the owner's call).
2. Approve the tier-coded rendering, including the restrained **conceptual-glass** style for speculative craft (it replaces "hologram").
3. Starfield: a real catalogue where practical, otherwise labelled illustrative. Choosing the catalogue is deferred to Expansion.
4. Approve the craft list and the journey or inspection split (§3).
5. Approve the shared asset strategy (§6.3): one canonical asset per craft, reused by the Spacecraft Vault, hosted outside Git (VIS-D19).
6. The experience label SPECULATIVE, the scene class ○ with "Hypothetical", and the poster (§5a).
7. The energy ladder in the Inspection Bay.
8. The companion at the Hangar entrance only (§5b).
