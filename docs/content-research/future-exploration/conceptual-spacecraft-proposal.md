# Conceptual Spacecraft: A New Direction for Future Spacecraft & Space Travel (PENDING OWNER APPROVAL)

**[N1a — collection direction](DECISION-REVIEW.md#n1a--collection-direction-future-spacecraft--space-travel) and [H5a — scientific context topic](DECISION-REVIEW.md#h5a--scientific-context-topic): APPROVED — MODIFIED.** H5a settles the optional topic's purpose and ESTABLISHED label only. No topic creation, publication, relationship, experience, experience type, seed, schema, API, code or roadmap change is made or implied.

**What this file is.** The owner asked to refocus the collection on *conceptual spacecraft for extraordinary journeys*, with real spacecraft and measured capabilities as supporting context rather than the central attraction. This file researches that direction. It sits **beside** the existing research and replaces none of it:
- [futuristic-spacecraft.md](futuristic-spacecraft.md) (the entry-topic draft A0, the concept cards, the tier definitions) stays as it is;
- [journey-beyond-stars-experience.md](journey-beyond-stars-experience.md) (the Beyond the Stars proposal) stays as it is; §8 below proposes how it could evolve;
- [SOURCE-REGISTER.md](SOURCE-REGISTER.md) is not edited. New and re-inspected sources are recorded in §5 of this file, to be merged only after approval.

**Owner decisions already taken in this review session (respected here, not reopened):** H1 (collection pages are the navigation hubs; one true label per topic), H2 as modified (a topic's label is true of its subject and main claims; claims at another level are kept short, worded at their own level, and never shown under a stronger label), H3, H4, N1a as modified and H5a as modified. **Every other decision, including H5b, H6 and H7, is still pending.** §9 lists the pending decisions this proposal affects; it does not decide them.

---

## 0. Constraints this proposal must respect

| Source | Constraint | Consequence for this proposal |
|---|---|---|
| SRS §2.2 (non-goal) | "Do not attempt to model a physically operational wormhole, warp drive or inter-universe vehicle." | Warp-drive, wormhole and inter-universe concepts can appear only as **inspection exhibits of what the mathematics would require**: no launch, engage or travel control, no faster-than-light flight, no arrival scene. Changing this would need an SRS amendment (an owner decision outside this task; §10, N2) |
| SRS §2.2 | "Do not build a full-scale space simulator or scientifically validated spacecraft engineering CAD tool." | Guided exhibits and comparisons only. No free flight, no design editor |
| SRS FR-04 | Five labels; SPECULATIVE = "hypothetical future technologies or possibilities"; THEORETICAL = "supported by mathematical or physical models but not directly confirmed"; "Labels must not imply more certainty than the sources support" | The four classification layers the owner asked for (§4) describe **claims inside a topic's text**. They are not labels. "Hypothetical engineering" is not a sixth label |
| H1, H2 (approved) | One true label per topic; no container topics; no per-section badges | Each recommended topic is one subject with one label. Concepts that cannot carry their own true label stay exhibits or sections |
| Visual Guide §6 | The Spacecraft Vault distinguishes existing spacecraft, researched concepts, proposed designs and speculative vehicles; Asterion is fiction; wormhole and multiverse scenes state that they are hypothetical | Every exhibit carries its tier and the "Hypothetical visualisation" wording. Asterion stays separate |
| SRS milestone table | "Expansion: Spacecraft Vault, Asterion concept, propulsion lab… Later" | The experience in §8 is Expansion: Later. No milestone changes |
| Experience rules | Only `PLANET_VIEWER` is an approved type (`ExperienceBundleValidator.APPROVED_TYPES`); each experience has its own required label; each topic at most one PUBLISHED experience | No new experience type is created. The working name `SPACECRAFT_JOURNEY` stays conceptual |
| Owner restrictions (this brief) | No confirmed traversable wormholes; no demonstrated warp technology; no known mechanism for travel between universes; no invented efficiencies, energies, speeds or travel times | Every number below is either quoted from a source or **Derived** from stated inputs with every assumption listed (§2.1) |

---

## 1. Collection direction

**Conceptual spacecraft and extraordinary journeys are the primary attractions.** Their scientific foundations, engineering requirements and limitations are essential to exploration. Real spacecraft and observed achievements provide context. The [owner's N1a wording](DECISION-REVIEW.md#n1a--collection-direction-future-spacecraft--space-travel) governs; the specific arrangements below remain proposals.

The collection becomes a gallery of the spacecraft humanity has imagined, designed or analysed for the hardest journeys: to the nearest stars, to other galaxies, and to the frontiers where physics itself stops giving answers. Each concept is shown with the same honest frame:

1. **What physics already establishes** (light-speed limit, time dilation, light pressure, annihilation energy).
2. **What theory allows on paper** (warp metrics, wormhole solutions).
3. **What engineering would have to achieve** (power, shielding, life support, fuel production).
4. **What remains speculation** (anything needing unknown physics, or performance far beyond any design).

Real spacecraft (Voyager 1, Parker Solar Probe, IKAROS) and measured limits stay, but as **context**: the opening scale, the comparison baseline and the proof that some of the physics is real. Nothing they establish is lost.

**Why this works with the approved model (H1, H2):** the collection page is the hub. The concept topics carry their own labels. The real-craft context lives in one supporting topic. No topic has to pretend to be more or less certain than it is.

**What would make it fail:** a gallery that looks like a catalogue of real future ships. The visual and interaction rules in §7 and §8 exist to prevent that.

---

## 2. Proposed spacecraft concepts: does each deserve its own topic?

| # | Concept | Own topic? | Why | Proposed label (pending) | Tier (Visual Guide §6, definitions in futuristic-spacecraft.md §1) |
|---|---|---|---|---|---|
| 1 | Near-light-speed exploration craft | **Yes: new topic "Near-light-speed starships"** (changes pending H7, which kept it a section) | A distinct journey class with enough sourced physics for a page: time dilation (X-01), relativistic travel time (SC-08), dust erosion (SC-07), the energy problem (Derived), an expert assessment (SC-05). It is the clearest "dream ship" for visitors | SPECULATIVE (a hypothetical future vehicle; its physics is established) | Speculative vehicle (condition b: far beyond any published design) |
| 2 | Antimatter propulsion spacecraft | **Yes: the existing proposed topic `antimatter-propulsion`** | Already researched (SC-13, SC-14, SC-15) | Pending H8-AM (SPECULATIVE recommended earlier; owner to decide) | Researched concept |
| 3 | Generation ships | **Yes: the existing proposed topic `generation-ships`** | Already researched (SC-16, SC-18) | Pending H8-GS | Researched concept |
| 4 | Laser-sail interstellar probes | **Yes: the existing proposed topic `light-sail-probes`** | The best-documented concept (SC-05, SC-06, SC-07) | Pending H8-LS | Proposed design (programme on hold or paused; sources disagree in framing) |
| 5 | Warp-drive spacecraft | **The existing proposed topic `warp-drive`**, about the spacetime geometry. The "spacecraft" is an exhibit inside the experience, never a separate topic | The subject with literature is the metric (SC-08 to SC-12), not a vehicle. SRS §2.2 forbids an operational warp vehicle | Pending H8-WD (THEORETICAL for the concept) | Speculative vehicle |
| 6 | Wormhole exploration craft | **No new topic.** An exhibit that points to batch-1 **Wormholes** | The physics question is the wormhole, not the craft: Morris & Thorne describe the constraints on "the material that generates the wormhole's spacetime curvature" (SC-21 abstract). No reviewed source designs a wormhole craft. Pending row 3.4 already proposes no new topic | n/a (Wormholes: THEORETICAL, batch 1) | Speculative vehicle |
| 7 | Intergalactic exploration vessels | **No topic now.** An experience thought experiment, plus a section of the context topic | The only intergalactic engineering source in the register (SC-20, Armstrong & Sandberg) has been seen as metadata only. Two attempts to read it failed (§5.3). A topic would rest on derived arithmetic alone | n/a | Speculative vehicle (condition c) |
| 8 | Inter-universe exploration concepts | **No craft and no topic.** An honest closing exhibit, "The Edge of the Map", that explains why no vessel can be drawn, and points to the Multiverse & Theoretical Physics topics | No known physical mechanism (BT-01, BT-06, BT-07). SRS §2.2 forbids an operational inter-universe vehicle. Drawing a ship would imply a mechanism that does not exist | n/a | No tier: no vehicle is shown |

**Concepts not on the owner's list, recorded for future research only (no claims made, no sources reviewed):** fusion-propelled probes (for example the British Interplanetary Society's Project Daedalus study), nuclear-pulse propulsion, and the interstellar ramjet. Each would need its primary sources read before it could become a topic or an exhibit (§10, N12).

### 2.1 Rules for every number in this file

- **Quoted:** taken from a source, with its ID. The source's own assumptions apply.
- **Derived:** calculated here from stated inputs. **Every Derived figure lists its assumptions.** The relativistic formulas used are standard special relativity:
  - Lorentz factor γ = 1/√(1 − v²/c²); kinetic energy per kilogram = (γ − 1)c².
  - Constant proper acceleration *a*, accelerating for the first half of the distance and decelerating for the second half: on-board time τ = 2(c/a)·arcosh(1 + a·d/(2c²)); Earth time t = 2(c/a)·sinh(arcosh(1 + a·d/(2c²))).
  - Ideal photon rocket mass ratio (accelerate and decelerate) = e^(2·arcosh(1 + a·d/(2c²))).
  - **A textbook source for these equations is not yet in the register.** It must be added before any Derived figure is shown to visitors (§10, N10).
- **Not given:** where no reviewed source publishes a figure (for example an antimatter starship's travel time), this file gives none, and an exhibit would show "No published figure".

---

## 3. Recommended topic hierarchy (PENDING OWNER APPROVAL)

```
Future Spacecraft & Space Travel ......... collection page (navigation hub; no label; exists)
│
├── CONTEXT (the yardstick)
│   ├── Optional scientific context topic (H5a) ... ESTABLISHED
│   │     working title: The Interstellar Gap (H5b pending)
│   │     proposed sections (H6/H7 pending): real craft as benchmarks (Voyager 1, Parker Solar Probe, IKAROS) ·
│   │               interstellar and intergalactic distances · the light-speed limit ·
│   │               why faster-than-light travel is ruled out for anything with mass
│   └── Time dilation ........................ ESTABLISHED (pending H8-TD; topic approved in principle by H4)
│
├── CONCEPT CRAFT (the attraction)
│   ├── Light-sail probes .................... label pending (H8-LS) · tier: Proposed design
│   ├── Antimatter propulsion ................ label pending (H8-AM) · tier: Researched concept
│   ├── Generation ships ..................... label pending (H8-GS) · tier: Researched concept
│   ├── Near-light-speed starships ........... NEW in this proposal · SPECULATIVE (pending N3) · tier: Speculative vehicle
│   └── Warp drive ........................... label pending (H8-WD) · tier: Speculative vehicle
│
└── EXHIBITS WITHOUT A TOPIC OF THEIR OWN (inside the experience, §8)
    ├── Wormhole exploration concept → points to batch-1 Wormholes (Multiverse & Theoretical Physics)
    ├── Intergalactic thought experiment → section of the context topic
    └── The Edge of the Map (no craft) → points to Branching Timelines, Many-Worlds, Cosmological Multiverse
```

**"CONTEXT" and "CONCEPT CRAFT" are editorial groupings in this proposal, not data.** The schema has no sub-collections and no parent topics (H1). On the collection page every topic is an ordinary card with its own label. Ordering, if wanted, would come from the collection page's normal sorting; no change is proposed.

**Counts if every recommendation here were approved** (compare DECISION-REVIEW §5a):

| Count | Current proposal | With this proposal |
|---|---|---|
| New topics across both future-exploration areas | 9 | **10** (adds Near-light-speed starships) |
| Reused from batch 1 | 1 (Wormholes) | 1 |
| Deferred | 1 (Time Travel) | 1 |
| Distinct topics | 10 (11 with deferred) | **11 (12 with deferred)** |
| Topics in Future Spacecraft & Space Travel | 6 | **7** |
| Published in the database | 0 | 0 |

---

## 4. Scientific classification of each concept

The four layers the owner asked for. They describe **claims**, not topic labels. Inside a topic's text, each claim is worded at its own level (H2).

| Concept | Established physics | Theoretical physics | Hypothetical engineering | Speculative |
|---|---|---|---|---|
| Near-light-speed starship | Light-speed limit (SC-23, SC-24, SC-12); time dilation measured (X-01) | — | Any propulsion and energy source able to deliver the required energy; shielding (SC-07 models the threat) | A crewed ship actually doing it |
| Antimatter propulsion | Annihilation releases energy (SC-15); E = mc² sets the energy per kilogram (SC-13) | — | Beamed-core engine and magnetic nozzle (simulated, SC-13, a preprint); production and storage at useful scale (SC-14 shows how far away) | A working antimatter starship |
| Generation ship | Human biology changes in long spaceflight (SC-18, one person, one year) | — | Population model (SC-16, a preprint); closed life support; a habitat for millennia | A ship and society that survive the voyage |
| Laser-sail probe | Light pressure pushes a sail in space (IKAROS: SC-04, SC-26) | — | Laser array, sail, gram-scale probe, communications (SC-05, SC-06; SC-28 for communications, a participant's claim) | — (the probe is a proposed design, not speculation, but it is unbuilt) |
| Warp-drive concept | — | A solution of general relativity (SC-08); its energy requirements (SC-09, SC-11, SC-12; SC-10 disputed) | — | Any vehicle; any way to create, steer or stop a bubble |
| Wormhole concept | No wormhole has been observed (batch-1 Wormholes) | Traversable wormhole solutions exist on paper, with conditions (SC-21 abstract; BT-09) | — | Any craft passing through one |
| Intergalactic voyage | Andromeda's distance (SC-19) | — | — | Every vessel and every route (Derived thought experiment only) |
| Inter-universe travel | No experiment has detected another universe (BT-07 null search; BT-01 §6) | Many-Worlds (THEORETICAL) and the cosmological multiverse (HYPOTHESIS, pending P2) as ideas | — | Any travel or message between universes: no known mechanism |

---

## 5. Research source register (additions and re-inspections; PENDING OWNER APPROVAL)

**Statuses follow SOURCE-REGISTER.md §1.1** (Claude's review status, never the database `VERIFIED` mark, which only the owner sets). **Nothing here changes SOURCE-REGISTER.md** until the owner approves a merge.

### 5.1 New sources read for this proposal

| ID (proposed) | Source | Type | Inspected | What it supports | Limitations | Status |
|---|---|---|---|---|---|---|
| **SC-29** | *Prospects for Breakthrough Propulsion From Physics* · M. G. Millis · NASA Glenn Research Center · NASA/TM-2004-213082 · May 2004 · NTRS 20040070788 | Official agency technical memorandum (**not a peer-reviewed journal paper**) | Full text, extracted from the NTRS PDF | NASA's Breakthrough Propulsion Physics Project ran 1996 to 2002, with three grand challenges (propellantless propulsion, hyper-fast travel, breakthrough power). Warp drives and wormholes "require enormous quantities of 'negative energy' (equivalent mass of planets or suns), and evoke time-travel paradoxes". The challenges are "presumably far from fruition, and perhaps even impossible". "The desired breakthroughs might be impossible to achieve." Of 16 research tasks, "about a third were found not to be viable" and "the rest remain unresolved" (a quarter had sequels) | A 2004 programme summary. The energy phrase is a summary, not a calculation; for figures use SC-09 to SC-12 | VERIFIED (for the quoted statements) |
| **SC-30** | *Assessing Potential Propulsion Breakthroughs* · M. G. Millis · NASA Glenn Research Center · NASA/TM-2005-213998 · December 2005 · NTRS 20060000022 | Official agency technical memorandum (**not peer-reviewed**) | Abstract and introduction, extracted from the NTRS PDF | "Although no such breakthroughs appear imminent, a variety of investigations into these goals have begun"; breakthroughs "are still only notional concepts"; NASA's project was "Confronted by the physical limits of rocketry and space sails"; of 14 tasks, "6 reached null conclusions, 4 remain unresolved, and 4 have opportunities for sequels" | Only the abstract and introduction were read | VERIFIED (for the quoted statements) |

### 5.2 Existing source re-inspected

| ID | Source | Before | Now | What the newly read text says | Effect |
|---|---|---|---|---|---|
| **SC-21** | Morris & Thorne, *Wormholes in spacetime and their use for interstellar travel: A tool for teaching general relativity*, *Am. J. Phys.* 56(5), May 1988, DOI 10.1119/1.15620 | METADATA ONLY | **ABSTRACT ONLY** (the OSTI record, osti.gov/biblio/5435651, read through a fetch tool; full text not seen) | "Rapid interstellar travel by means of spacetime wormholes is described"; solutions "that, in principle, could be traversed by human beings"; the throat must have no horizon; the material must have a tension that "must exceed the material's density of mass-energy"; "No known material has this… property"; such material "would violate all the 'energy conditions'"; "it is not possible today to rule out firmly the existence of such material"; quantum field theory "gives tantalizing hints that such material might, in fact, be possible" | **Bears on pending P6b** (the Interstellar Gap ↔ Wormholes edge): the abstract states the relation itself. P6b is **not** decided here, and an edge still needs the owner's VERIFIED mark. The page range (395–412) was not shown on the OSTI page |

### 5.3 Sources tried and not read

| Source | Attempt | Result | Consequence |
|---|---|---|---|
| SC-20, Armstrong & Sandberg, *Eternity in six hours* (Acta Astronautica 89, 2013) | (1) the Future of Humanity Institute PDF; (2) an Oxford Research Archive file | (1) The host no longer resolves. (2) The file was a **different paper** (Sandberg, Armstrong & Ćirković, "That is not dead which can eternal lie: the aestivation hypothesis…"), so nothing from it is used | SC-20 stays METADATA ONLY. The intergalactic concept makes no claim from it |

### 5.4 Existing sources used per concept (statuses from SOURCE-REGISTER.md, unchanged)

| Concept | Sources | Peer-review status |
|---|---|---|
| Near-light starship | X-01 (*PRL*), SC-07 (*ApJ*), SC-08 (*Class. Quantum Grav.*), SC-05 (*JBIS*; author is a proponent), SC-23 (NASA), SC-24 (old NASA Q&A), SC-12 (*Class. Quantum Grav.*), SC-18 (NASA summary) | Peer-reviewed, except the NASA pages and the Q&A |
| Antimatter | SC-13 (**preprint**; JBIS acceptance reported only by blogs), SC-14 and SC-15 (CERN pages) | Engine claims rest on a preprint |
| Generation ship | SC-16 (**preprint**; arXiv copy in JBIS layout, citation unconfirmed), SC-18 (NASA summary) | Population model rests on a preprint |
| Laser sail | SC-05 (*JBIS*), SC-06 (*Acta Astronautica*), SC-07 (*ApJ*), SC-04 and SC-26 (JAXA), SC-25 (journalism), SC-27 (programme page), SC-28 (a participant's essay) | Engineering peer-reviewed; status from secondary sources that disagree in framing |
| Warp | SC-08, SC-09, SC-10 (disputed), SC-11, SC-12 (all peer-reviewed); SC-29 (NASA TM) | Peer-reviewed |
| Wormhole | SC-21 (abstract only), BT-09 (**conference survey, arXiv**), SC-08; batch-1 Wormholes | Mixed: the key paper is read at abstract level only |
| Intergalactic | SC-19 (NASA); SC-30 (NASA TM); Derived arithmetic | — |
| Inter-universe | BT-01 (Stanford Encyclopedia, a proponent author), BT-06 (*J. Phys. A*), BT-07 (*PRL*, WMAP-era) | Peer-reviewed, plus a reference work |

---

## 6. Concept dossiers

Each dossier follows the owner's template. **Names are descriptive working names.** Evocative exhibit names (codenames) are an owner choice (§10, N13); none is invented here.

### 6.1 Near-light-speed starship (NEW topic proposed)

**Identity**
- **Purpose:** carry a crew to a nearby star within a human lifetime *as experienced on board*.
- **Destination:** the nearest stars (Proxima Centauri, about 4.2 light-years; SC-22, CANDIDATE per batch 1).
- **Classification:** established physics; hypothetical engineering; speculative vehicle.

**Engineering concept**
- **Propulsion and energy:** unspecified. No reviewed source publishes a crewed near-light design. The energy problem can be stated without inventing a design (**Derived**, assumptions listed):

| Speed (fraction of c) | Lorentz factor γ | Kinetic energy per kg of ship | Compared with the rest-mass energy of that kg |
|---|---|---|---|
| 0.1 | 1.005 | ≈ 4.5 × 10¹⁴ J | 0.5% |
| 0.5 | 1.155 | ≈ 1.4 × 10¹⁶ J | 15% |
| 0.866 | 2.0 | ≈ 9.0 × 10¹⁶ J | **100%** |
| 0.99 | 7.09 | ≈ 5.5 × 10¹⁷ J | 609% |

  *Assumptions:* kinetic energy only; no losses, no fuel mass, no deceleration. At 0.866 c each kilogram of ship needs energy equal to its whole rest-mass energy, which is also what annihilating one kilogram of matter and antimatter in total releases (SC-13, "9 × 10¹⁶ joules"; E = mc²).
- **The rocket problem (Derived):** even an *ideal photon rocket* (all fuel turned into a perfectly aimed light beam), accelerating at a constant 1 g for half the way to 4.22 light-years and decelerating for the other half, needs about **38 kg of fuel for every kilogram delivered**. *Assumptions:* 100% conversion, no losses, constant 1 g, no shielding or structure mass counted separately. No real engine approaches these assumptions.
- **Structure:** a forward shield. SC-07 models a craft at 0.2 c losing about 0.1 mm of quartz to gas and up to about 0.5 mm to dust; damage at higher speeds was not reviewed here. All other structure is unspecified.
- **Navigation and communication:** not addressed by any reviewed source. A message takes at least as many years as the distance in light-years (Derived, by definition of the light-year).
- **Crew:** crewed by definition. Health effects beyond about a year in space are unknown (SC-18; one person).

**Journey**
- **Imagined:** a voyage to the nearest star, with a dual clock.
- **Derived profiles (assumptions as above):**
  - cruising at 0.866 c, ignoring acceleration: ≈ 4.9 years on Earth, ≈ 2.4 years on board;
  - constant 1 g, accelerate then decelerate: ≈ 5.8 years on Earth, ≈ 3.5 years on board, peak ≈ 0.95 c.
- **Physical limits:** the light-speed limit (SC-23, SC-24, SC-12); the energy and rocket problem (Derived); erosion (SC-07).
- **What makes it difficult or impossible today:** no energy source or engine of the required kind exists; Lubin: human spaceflight to the stars "is not within our power" (SC-05); NASA: "no such breakthroughs appear imminent" (SC-30).

**Scientific foundation**
- **Physics:** special relativity; time dilation measured to ±2.3 × 10⁻⁹ (X-01); "the time measured by the person making the round trip can be made arbitrarily small if his (or her) speed approaches that of light" (SC-08).
- **Experimental evidence:** for the physics, yes (X-01). For the vehicle, none.
- **Unanswered:** an energy source; shielding at high fractions of c; the crew's health; how to stop.

**Visual direction**
- **Silhouette:** dominated by its fuel and engine. The honest image is a small habitat on a very long spine, with a broad forward shield, because the mass ratio says most of the ship is fuel.
- **Propulsion visualisation:** a schematic engine with no specific mechanism claimed; the label "Propulsion unknown" is part of the exhibit.
- **Interior:** none recommended. An interior would imply a designed vessel.
- **Scale comparison:** a bar showing about 38 parts fuel to 1 part ship, beside Voyager 1 for scale (Voyager's dimensions to be sourced before use).

### 6.2 Antimatter-propelled starship (existing topic `antimatter-propulsion`)

**Identity**
- **Purpose:** a fast probe or ship powered by the most energy-dense reaction known.
- **Destination:** nearby stars (no reviewed source sets a specific mission).
- **Classification:** established physics (annihilation); hypothetical engineering (engine, production, storage); a working starship is speculative.

**Engineering concept**
- **Propulsion:** a "beamed-core" engine: charged particles from annihilation steered out of a magnetic nozzle. Simulated exhaust about 0.69 c, against an earlier estimate of 0.33 c; nozzle field about 10 T (SC-13, **a preprint; a simulation only**).
- **Energy source:** antimatter, about 9 × 10¹⁶ J per kilogram annihilated (SC-13; E = mc²).
- **Production:** today, about one ten-billionth (10⁻¹⁰) of the energy invested comes back. All the antimatter CERN has ever made would "light a single electric light bulb for a few minutes" (SC-14).
- **Storage:** antimatter annihilates on contact with matter (SC-15). No reviewed source describes storage at starship scale.
- **Structure, navigation, communication, crew:** no vehicle-level design was reviewed (Frisbee 2003 is a candidate, not read). Nothing is specified here.

**Journey**
- **Imagined:** a fast voyage to a nearby star.
- **Travel time:** **none given.** No reviewed source publishes one for a complete vehicle.
- **What makes it difficult:** production efficiency (SC-14); storage; an engine that has only been simulated.

**Scientific foundation:** annihilation (SC-15); the nozzle simulation (SC-13, preprint). **Unanswered:** production at useful scale; safe storage; a full vehicle design.

**Visual direction**
- **Silhouette:** a compact payload, ring-shaped field coils around a nozzle, and fuel-trap vessels, shown as a **cutaway** in the semi-schematic "researched concept" style (journey doc §5).
- **Propulsion visualisation:** the nozzle field lines and particle paths as a diagram, labelled "Simulated nozzle concept (preprint)". No firing plume in the cinematic view.
- **Scale comparison:** the CERN light-bulb comparison (SC-14) as the exhibit's key graphic.

### 6.3 Generation ship (existing topic `generation-ships`)

**Identity**
- **Purpose:** carry a self-sustaining community to another star over many lifetimes.
- **Destination:** one study's target is Proxima Centauri b (SC-16).
- **Classification:** hypothetical engineering; the ship and its society are speculative. **Not Asterion**, Exoverse's separate, fictional generation ship (Visual Guide §6).

**Engineering concept**
- **Propulsion and energy:** not specified by the reviewed source.
- **Speed (Derived):** SC-16's 6,300-year voyage over about 4.22 light-years implies an average of about 200 km/s, roughly Parker Solar Probe's record speed (SC-03), sustained for six millennia. *Assumptions:* the 4.22 light-year distance (SC-16's own distance value was not checked); constant average speed.
- **Structure:** no ship design was reviewed. A rotating habitat for artificial gravity would be an **invented** design element, labelled as such.
- **Crew:** under the study's parameters, a minimum crew of 98 people (SC-16, a preprint; "a model of one part of the problem").
- **Navigation and communication:** not addressed.

**Journey:** a 6,300-year voyage in one model. **Difficulties:** closed life support that never fails; radiation; the effects of long spaceflight (SC-18 covers one person over about a year); social stability; the ethics of choosing a life for descendants (editorial framing, not a sourced claim).

**Scientific foundation:** SC-16 (a population model, a preprint); SC-18 (agency summary). **Unanswered:** almost everything about the ship itself.

**Visual direction**
- **Silhouette:** a habitat ring or cylinder, slow and massive, with no visible high-energy engine.
- **Interior:** a cutaway habitat section is useful here, because the subject is life aboard. It is marked "Invented interior".
- **Propulsion:** none shown working.
- **Scale comparison:** generations as a timeline (6,300 years against the length of recorded history, which would need its own source) rather than a physical scale.

### 6.4 Laser-sail interstellar probe (existing topic `light-sail-probes`)

**Identity**
- **Purpose:** send gram-scale probes to the nearest stars within a human lifetime.
- **Destination:** the Alpha Centauri system (SC-06: "Send 1 gram of scientific instrumentation to the Centauri System").
- **Classification:** established physics (light pressure, IKAROS); a published proposed design; unbuilt.

**Engineering concept**
- **Propulsion:** a ground-based laser array pushing a thin sail. Point design: 4.1 m sail, accelerated for about 9 minutes, 0.2 c; "$8.0B capital cost"; about US$6 million in energy per launch; a 3.6 g sailcraft (SC-06, under its stated assumptions). Lubin: about 0.26 c in about 10 minutes; the nearest star in about 20 years (SC-05).
- **Energy source:** the ground laser array, powered from Earth.
- **Structure:** sail plus chip-scale probe. Erosion by interstellar gas and dust is modelled (SC-07).
- **Communication:** Benford (a former sail-team lead) wrote that Phase I "confirmed that short wavelength optical communications can provide the required down-link capability" (SC-28, Part II, a participant's view; not checked against a technical report).
- **Crew:** none. Autonomous.
- **Status:** on hold (SC-25, 2025) or paused since 2024 and not cancelled (SC-28, 2026). No official statement (SC-27). **Never shown as operational.**

**Journey:** about 20 years to the nearest star (SC-05), as a flyby. **Difficulties:** "A number of hard engineering challenges remain" (SC-06); the laser array; a sail that survives the beam; erosion (SC-07).

**Scientific foundation:** IKAROS demonstrated solar-sail acceleration (SC-04, SC-26). **Unanswered:** the laser array, sail survival, communications at interstellar range (beyond one participant's statement), the programme's future.

**Visual direction**
- **Silhouette:** a vast, nearly invisible sail with a tiny chip at its centre: the most striking silhouette in the gallery.
- **Propulsion visualisation:** the laser beam from a ground array as an annotated schematic, with the published dimensions (blueprint lines, the "proposed design" style).
- **Scale comparison:** the 4.1 m sail beside IKAROS's 14 m × 14 m sail (SC-04), which flew.

### 6.5 Warp-drive concept (existing topic `warp-drive`; exhibit, never a vehicle)

**Identity**
- **Purpose:** the idea of moving a region of spacetime, with a ship inside it, faster than light as seen from outside.
- **Destination:** any; no journey is shown (SRS §2.2).
- **Classification:** theoretical physics (a solution of general relativity, SC-08); any vehicle is speculative.

**Engineering concept (what the mathematics would require; nothing is designed)**
- **Mechanism:** space contracts ahead and expands behind (SC-08).
- **Energy:** exotic or negative energy. One study: a 100 m bubble needs about ten orders of magnitude more than the mass of the visible universe; with 1 m walls, about a quarter of the Sun's mass, "still not attainable" (SC-09). Later work: "two orders of magnitude" less (SC-12); a positive-energy claim (SC-10) is **disputed** (SC-11). NASA's summary: "equivalent mass of planets or suns" (SC-29).
- **Control:** "no known way of accelerating a warp drive beyond the speed of light" (SC-12).
- **Structure, navigation, communication, crew:** none can be specified.

**Journey:** none. The exhibit shows *why* no journey can be shown.

**Scientific foundation:** SC-08 to SC-12, SC-29. **Unanswered:** whether negative energy exists in usable amounts; how a bubble could be created, steered or stopped; causality (SC-29: such concepts "evoke time-travel paradoxes").

**Visual direction:** a diagram of curved space (contracting ahead, expanding behind), with the ship as a small passive marker; the energy ladder from the Beyond the Stars proposal (§4 of that file). ◎ ILLUSTRATIVE_VISUALIZATION + "Hypothetical". No warp flash, no starlines, no arrival.

### 6.6 Wormhole exploration concept (exhibit; points to batch-1 Wormholes)

**Identity**
- **Purpose:** the idea of crossing interstellar distances through a shortcut in spacetime.
- **Classification:** theoretical physics (traversable wormhole solutions, SC-21 abstract); no wormhole has been observed (batch-1 Wormholes); any craft passing through one is speculative.

**What the physics would require (nothing is designed)**
- A throat "at which there is no horizon" (SC-21).
- Material whose tension "must exceed the material's density of mass-energy"; "No known material has this… property"; it "would violate all the 'energy conditions'" (SC-21 abstract).
- Morris & Thorne also note that "it is not possible today to rule out firmly the existence of such material" (SC-21). Both statements are kept, so the exhibit is neither dismissive nor hopeful.
- Traversable wormholes "seem almost generically to lead to the creation of time machines" (BT-09, a conference survey).
- **The craft itself:** no reviewed source designs one. The exhibit makes no claim about it.

**Journey:** none (SRS §2.2).

**Visual direction:** a throat diagram (◎ + "Hypothetical"), with hotspots for the throat, the exotic material and the open questions. It reuses the batch-1 Wormholes visual language. No travel through it.

### 6.7 Intergalactic voyage (thought experiment; section of the context topic)

**Identity:** the farthest journey a visitor can imagine with known physics. Destination: the Andromeda Galaxy, about 2.5 million light-years away (SC-19; no uncertainty given, so "about").

**The thought experiment (Derived):** an ideal photon rocket accelerating at 1 g to the midpoint and decelerating after it:
- on-board time ≈ 28.6 years;
- Earth time ≈ 2.5 million years;
- fuel ≈ **6.7 × 10¹² kg for every kilogram delivered**.

*Assumptions:* 100% conversion of fuel to a perfectly aimed light beam; constant 1 g; no losses, shielding or collisions; flat, static space over the route.

**What it teaches:** physics does not forbid a crew from reaching another galaxy within a lifetime on board, but the energy is beyond anything imaginable, and everyone at home would be gone millions of years before arrival.

**Sources:** SC-19; SC-30 ("no such breakthroughs appear imminent"). SC-20 is not used.

**Visual direction:** no detailed vessel. A point of light crossing a scale bar towards a real image of Andromeda (● OBSERVATION, licensed and captioned), with the two clocks. Labelled "Thought experiment".

### 6.8 The Edge of the Map (inter-universe concepts; no craft)

**Identity:** the closing exhibit. It answers the visitor's last question, "Could a ship reach another universe?", honestly.

**What is known:**
- Many-Worlds: nobody knows any way to visit another world or even send it a message; tests are "far beyond the reach of current or foreseeable technology" (BT-01 §6).
- Bubble universes: other pocket universes are unobservable (BT-06); one search for collision marks found no clear sign (BT-07, WMAP-era).
- No known physical mechanism allows travel between universes (owner's restriction; consistent with BT-01 and BT-06).

**Why there is no ship:** drawing one would imply a mechanism. SRS §2.2 forbids modelling an operational inter-universe vehicle.

**Visual direction:** a map whose edge fades into an unlabelled dark band, with the gallery's ship silhouettes stopping at the edge. Text points to the Branching Timelines (THEORETICAL, as the owner clarified on 19 December 2026; earlier SPECULATIVE), Many-Worlds and Cosmological Multiverse pages. ◎ + "Hypothetical". It is the experience's quiet ending, not a spectacle.

---

## 7. Engineering feasibility and visual design direction

### 7.1 Feasibility at a glance

| Concept | Physics status | What is demonstrated | Main show-stoppers | Feasibility category |
|---|---|---|---|---|
| Laser-sail probe | Established | Light pressure (IKAROS) | Laser array, sail survival, erosion, funding | **Engineering-limited** (a published design; unbuilt) |
| Generation ship | Established | About a year of human spaceflight studied | Life support and society for millennia | **Engineering- and biology-limited** |
| Antimatter starship | Established (annihilation) | Antimatter is made in laboratories in tiny amounts | Production (10⁻¹⁰ efficiency), storage, engine | **Engineering-limited, far beyond any current capability** |
| Near-light starship | Established | Time dilation measured | Energy (Derived), shielding, health | **Energy-limited** |
| Intergalactic voyage | Established | — | Energy beyond any conceivable source (Derived) | **Thought experiment** |
| Warp-drive concept | Theoretical; needs unknown physics | Nothing | Negative energy; control; causality | **Physics-limited** (may be impossible: SC-29) |
| Wormhole concept | Theoretical; needs unknown physics | No wormhole observed | Exotic material; stability; causality | **Physics-limited** |
| Inter-universe | No mechanism | Nothing | No physics describes one | **No physical basis** |

### 7.2 Visual direction for the gallery

Builds on the Beyond the Stars proposal §5 (tier-coded rendering, restrained "conceptual glass", one key light, no neon or glossy product-hero rendering) and the four-class visual model in Visual Guide §14.3.

**Rules that keep visuals honest:**
1. **Every view shows the tier and the "Hypothetical visualisation: not a real or working vehicle" wording**, including posters and fallbacks (tier badges burned into stills).
2. **Nothing unbuilt is shown working in the cinematic view.** Engines that exist only on paper appear as annotated schematics; plumes and beams appear only in the Science lens as diagrams (§8).
3. **Warp, wormhole and inter-universe concepts are never vessels in motion.** They are diagrams of curved space or maps (SRS §2.2).
4. **Only sourced dimensions are drawn to scale** (for example the 4.1 m sail, IKAROS's 14 m sail). Everything else is marked "Invented proportions".
5. **No interior for a concept without a design**, except the generation ship's habitat cutaway, marked "Invented interior".
6. **Scale lineup:** the real craft stand at the entrance as the measuring stick. Concept craft are compared by *journey* (time, energy, fuel ratio) more than by size, because their sizes are mostly invented.

**Silhouette language, one per concept, so each is recognisable at a glance:**

| Concept | Silhouette | Treatment (tier) |
|---|---|---|
| Laser-sail probe | A vast, faint sail with a chip at its centre | Blueprint annotations (Proposed design) |
| Antimatter starship | Field-coil rings around a nozzle; compact payload | Semi-schematic cutaway (Researched concept) |
| Generation ship | A slow, massive habitat ring or cylinder | Semi-schematic cutaway (Researched concept) |
| Near-light starship | A long spine with a broad forward shield; tiny habitat | Conceptual glass (Speculative vehicle) |
| Warp concept | No hull: a bubble of curved-space grid lines | Diagram, ◎ + "Hypothetical" |
| Wormhole concept | No hull: a throat in a grid | Diagram, ◎ + "Hypothetical" |
| Intergalactic | A point of light on a scale bar | Data graphic |
| Edge of the Map | No ship | Map graphic |

---

## 8. Proposed immersive experience: "The Hangar" (working title; PENDING OWNER APPROVAL)

**Recommendation: evolve the existing Beyond the Stars proposal into this experience, rather than create a second one.** It keeps one spacecraft experience, reuses its constraints, technical architecture (Three.js through React Three Fiber, plus GSAP), performance, accessibility and fallback rules (journey doc §6 and §7), and needs no new experience type: `SPACECRAFT_JOURNEY` stays a conceptual working name. Expansion: Later, with no milestone change.

### 8.1 The visitor's path

| # | Space | What happens | Honesty device |
|---|---|---|---|
| 1 | **The Entrance** | The real craft (Voyager 1, Parker Solar Probe, IKAROS) stand as the measuring stick, with the astronaut companion for human scale (VIS-C5; entrance only). One line: how far the stars are | Real craft in the documentary "existing" style |
| 2 | **The Hangar floor** | Concept craft in bays, grouped by tier. The visitor walks (camera moves on request) and picks a craft | Tier badge and "Hypothetical visualisation" on every bay |
| 3 | **Inspection** | Rotate the craft (OrbitControls); open hotspots: propulsion, energy, structure, what is unknown | Hotspots show only sourced or Derived content, each with its ID |
| 4 | **The lens switch** | **Science lens:** diagrams, equations, sources, the four classification layers (§4). **Concept lens:** the cinematic render. The evidence label, tier and visual class stay visible in both | The lens changes presentation, never the facts or labels |
| 5 | **Journey Comparator** | Compare journeys to the nearest star: Voyager speed, Parker speed, generation ship (one study), laser-sail probe, near-light profiles. Then the Andromeda thought experiment | Every row shows its basis (Quoted or Derived) and assumptions. Warp and wormhole rows read "No figure: the physics is unknown". Antimatter reads "No published figure" |
| 6 | **The Challenge Board** | For each craft, "What stops us today": energy, materials, biology, physics. Includes the warp energy ladder and the near-light fuel ratio | Always visible beside the craft, never hidden behind a toggle |
| 7 | **The Edge of the Map** | The closing exhibit (§6.8): why no ship can be drawn to another universe | No craft; pointers to the multiverse topics |

### 8.2 Mapping the owner's requested interactions

| Requested interaction | Where it lives | Limit |
|---|---|---|
| Inspect spacecraft from different angles | Inspection (3) | Invented geometry is marked |
| Explore propulsion systems | Inspection hotspots; Science lens | Unbuilt engines shown as schematics, never firing in the Concept lens |
| Compare journey capabilities | Journey Comparator (5) | Only Quoted or Derived figures, with assumptions |
| Discover energy and engineering challenges | Challenge Board (6) | Sourced or Derived only |
| Explore hypothetical journey scenarios | Comparator; the Voyage sequences from Beyond the Stars for eligible craft (sail, generation ship, near-light) | **No warp, wormhole or inter-universe journey** (SRS §2.2) |
| Switch between explanation and visualisation | The lens switch (4) | Labels identical in both lenses |

### 8.3 Classification (proposal)

- **Experience evidence label:** SPECULATIVE (its subject, journeys humanity might one day attempt, is speculative). Pending, as in H18b.
- **Scene class:** ○ ARTIST_IMPRESSION + "Hypothetical" (composite rule R-2), as in Beyond the Stars §5a. Diagram views show ◎ in their information panel.
- **Poster:** one, from the Hangar's opening view, with tier badges burned in (O8, R-3).
- **Topic attachment:** an open decision (§10, N8). Options: the context topic (keeps the concept topics' experience slots free; an ESTABLISHED topic may host a SPECULATIVE experience, because the experience has its own required label and the validator does not compare the two), or one concept topic.

---

## 9. Relationship to existing content

**Nothing is deleted or discarded.** Every existing element keeps a home:

| Existing content (futuristic-spacecraft.md, journey doc) | Proposed home | Role |
|---|---|---|
| Real spacecraft achievements (Voyager 1, Parker, IKAROS; Cards 1 and 2; A0) | Proposed for the optional context topic (coverage pending H6) and the proposed Hangar entrance | Supporting yardstick, not the attraction |
| Interstellar distances (A0; the Gap chapter) | The context topic; the Comparator | Scale |
| Light-speed limitation (A0; Card 8) | The context topic | The rule every concept must face |
| Time dilation (Card 6) | The `time-dilation` topic (H4 approved its separation; label pending H8-TD) | Physics behind the near-light dual clock |
| Near-light-speed travel (Card 7; A0 section) | **The proposed new topic** (N3); A0 keeps one short pointer | Becomes an attraction |
| Faster-than-light concepts (Cards 8, 9, 10) | Card 8's limit stays in the context topic; warp → `warp-drive` topic plus exhibit; wormhole → batch-1 Wormholes plus exhibit | Exhibits, not vehicles |
| Intergalactic travel (Card 11) | A section of the context topic, plus the thought experiment | Thought experiment |
| Concept cards 3, 4, 5 | Seeds of the light-sail, antimatter and generation-ship topics, enriched by §6 | Attractions |
| Tier definitions (futuristic-spacecraft.md §1) | Unchanged; used for every exhibit | — |
| Beyond the Stars (journey doc) | Evolves into "The Hangar" (N7); its constraints and architecture are reused | — |

**[H5a](DECISION-REVIEW.md#h5a--scientific-context-topic) — APPROVED — MODIFIED.** The ordinary ESTABLISHED topic explains the physical challenge of interstellar travel. It is optional, not a navigation hub, mandatory introduction or spacecraft catalogue. Visitors can explore conceptual spacecraft and extraordinary journeys independently. The placements above remain proposals.

**Pending decisions this proposal affects:**
- **H5b** (context topic title): the name remains a working title.
- **H6** (real craft as sections): consistent with this proposal.
- **H7** (near-light, faster-than-light and intergalactic as sections): N3 would move near-light travel to its own topic.
- **H8-LS, H8-AM, H8-GS, H8-WD, H8-TD** (labels): unchanged by this proposal.
- **H15** ("Speculative vehicle" wording): used throughout.
- **H18a, H18b, H18c** (experience attachment, label, Expansion: Later): N7 and N8 add options.
- **Rows 3.1** (topic set; would gain one topic), **3.2**, **3.4** (consistent: no wormhole topic), **4.1 to 4.4** (tiers; used as defined), **6.7** and **6.8** (Beyond the Stars structure and name), **12.2** (future content batch).
- **P6b** (Interstellar Gap ↔ Wormholes edge): new abstract-level evidence (§5.2). Not decided.

**Candidate relationships (proposals only; none created; each would need an owner-approved type, inverse label, explanation and VERIFIED source):**
- `near-light-speed-starships` ↔ `time-dilation`: SC-08 ("the time measured by the person making the round trip can be made arbitrarily small if his (or her) speed approaches that of light") directly relates relativistic travel to time dilation.
- `near-light-speed-starships` ↔ `antimatter-propulsion`: **no direct source** found; the link here is Derived reasoning (energy per kilogram), which is not enough (H10). Excluded.

---

## 10. Owner decisions

Original N1 is split below. Of the N decisions, only N1a is settled; N1b and N2–N13 remain **PENDING**.

| # | Decision | Recommendation | Why | Exact decision needed |
|---|---|---|---|---|
| N1a | [Collection direction](DECISION-REVIEW.md#n1a--collection-direction-future-spacecraft--space-travel) | Adopt with revised wording | Conceptual spacecraft and extraordinary journeys lead; real missions provide context | **APPROVED — MODIFIED** (16 December 2026) |
| N1b | Apply the direction to the scientific context topic | See §9 | H5a settles role and label; H5b, H6 and H7 remain open | **PENDING** — review through the remaining decisions |
| N2 | How to handle SRS §2.2 for warp, wormhole and inter-universe concepts | **Comply:** exhibits of requirements only, no operational vehicles | The SRS is authoritative; compliance still allows striking, honest exhibits. Amending it would be a separate, explicitly approved SRS task | Comply, or ask for a separate SRS-amendment proposal |
| N3 | New topic "Near-light-speed starships", SPECULATIVE, tier Speculative vehicle | **Approve** | Enough sourced physics; it is the gallery's natural flagship; its label is true of its subject | APPROVE (topic and label separately if preferred), REJECT (keep it a section, as H7 proposes), MODIFY or DEFER |
| N4 | Wormhole exploration concept: exhibit only, pointing to batch-1 Wormholes; no new topic | **Approve** | No source designs a wormhole craft; the physics belongs to Wormholes | APPROVE, REJECT, MODIFY or DEFER |
| N5 | Intergalactic voyage: thought experiment and context-topic section; no topic until SC-20 (or another source) is read | **Approve** | The only engineering source could not be read | APPROVE, REJECT, MODIFY or DEFER |
| N6 | Inter-universe: no craft and no topic; the "Edge of the Map" closing exhibit | **Approve** | No mechanism exists; SRS §2.2; a ship would imply one | APPROVE, REJECT (no exhibit at all), MODIFY or DEFER |
| N7 | Evolve Beyond the Stars into "The Hangar" (one experience), rather than adding a second | **Approve** | One spacecraft experience; reuses all prior constraints and architecture | APPROVE, REJECT (two experiences), MODIFY or DEFER |
| N8 | Which topic the experience attaches to | **The context topic** | Keeps the concept topics' single experience slots free; allowed by the schema | Choose the context topic, a named concept topic, or DEFER |
| N9 | The Science/Concept lens switch | **Approve** | Lets visitors enjoy the cinema without losing the science; labels never change | APPROVE, REJECT, MODIFY or DEFER |
| N10 | Show Derived relativistic figures (energy per kg, fuel ratios, 1 g travel times) in exhibits | **Approve, after a textbook source for the equations is added and reviewed** | They are the most honest way to show the limits without inventing designs | APPROVE with that condition, REJECT, or DEFER |
| N11 | Source approvals for SC-29, SC-30 and the SC-21 re-inspection, and their merge into SOURCE-REGISTER.md | Approve the merge; the owner reads and marks sources as usual (checklist §4) | Keeps one register | Approve the merge (a separate documentation task), or not |
| N12 | Research backlog: Armstrong & Sandberg full text; Frisbee 2003; Morris & Thorne full text; fusion (Daedalus), nuclear-pulse and ramjet concepts; a world-ship design source | Approve as a backlog, not as scope | Each could add an exhibit or topic later | Approve as backlog, edit, or reject |
| N13 | Exhibit names: descriptive only, or evocative codenames | **Descriptive** for topics; codenames only for exhibits, chosen by the owner, never resembling real programme names | Avoids implying real projects | Choose |

**Still pending:** H5b, H6, H7 and all other unresolved H-rows and P-items in the review ledger.
