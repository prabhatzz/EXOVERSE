# Exoverse — Visual and Interaction Specification v0.3

**Status:** approved direction, 12 December 2026. The document was written from 12 to 15 December 2026 and committed on 20 December 2026; its owner review is still pending, and nothing it marks [Proposed], [Provisional] or [Open] is approved. Amended 14 December 2026: the owner's review decisions VIS-C1 to VIS-C4 (section 2.4), and a **proposed, not approved** direction for the wider universe, the astronaut guide and the branching timeline (section 19). Amended again on 14 December 2026: the owner's decisions VIS-C5 to VIS-C8 on Q-O, Q-R, Q-P and Q-Q (section 2.5). Q-N stays open. Amended on 15 December 2026: the owner's decisions VIS-C9 to VIS-C11 (section 2.6), which decide Q-T. Restored on 20 December 2026 (last row of the version table): Q-N was decided on 19 December 2026 and milestone M18 approved on 20 December 2026.

| Version | What it recorded |
| --- | --- |
| v0.1 | The owner's approval of the direction **Atlas, Instrument and Observatory** and of decisions VIS-D11 to VIS-D20 |
| v0.2 | The resolution of conflicts K1 to K7, the data-model proposals, and the amendment plan |
| v0.3 | The owner's approval of O1 to O6 (section 2.3). The classification and media model becomes normative, with conditions. The base documents' pending notes are converted to requirements, and this specification is added to `CLAUDE.md`. Revised after the owner's final review pass (12 December 2026): decisions O7 to O9 (section 2.3) and the corrections listed in section 17 |
| v0.3, amended 14 December 2026 | The owner's review decisions VIS-C1 to VIS-C4 (section 2.4): the document-level input listener wording, no 3D asset before Enter, the approval of P3, P5, P6 and P9, and Q-H and Q-M recorded in the decision logs. An index of the proposed items P1 to P18 (section 13). A proposed direction for the complete universe, the astronaut guide, scroll and pointer behaviour, the shared observatory shell and the branching timeline (section 19, proposals P19 to P26), with new open questions Q-N to Q-S. The version number is unchanged |
| v0.3, second amendment of 14 December 2026 | The owner's decisions VIS-C5 to VIS-C8 (section 2.5): the astronaut as a recurring companion, allowed inside the observatory as a restrained companion (Q-O); selected spatial transitions beyond the homepage (Q-R); the branching timeline as a later What If experience (Q-P); separate scientific topic records and hypothetical experience records (Q-Q). New open questions Q-T and Q-U. Q-N stays open. P19 to P26 stay proposed except where a decision states the same thing. The version number is unchanged |
| v0.3, amendment of 15 December 2026 | The owner's decisions VIS-C9 (Q-T, the companion and the scene class), VIS-C10 (the black-hole visual direction) and VIS-C11 (the M4 functional homepage and the M7 cinematic homepage) (section 2.6). The P12 chrome wording is aligned with VIS-C3. Q-N and Q-U stay open. The version number is unchanged |
| v0.3, restoration of 20 December 2026 | Committed, with its owner review still pending, together with the amendments it lists in section 17. No decision is added. Later owner decisions supersede some statements here, which are kept as written and read with this row: **Q-N** was decided on 19 December 2026 (owner decision B-J4, option A; SRS C22, Blueprint v0.4 D28): the wormhole illustrative prototype is Release 2 scope, and on 20 December 2026 the owner approved milestone M18 Wormhole illustrative prototype for it, so Release 2 is M9 to M18; its experience type is not approved. The Blueprint questions this document calls Q18 and Q19 (the classification and media models) are numbered **Q19 and Q20** in the committed Blueprint, because Q18 was used for the wormhole milestone. `CLAUDE.md` lists this specification as a source and, since 20 December 2026, the four visual classes; the audio kind is not yet in its scientific honesty list (a deferred step). The branching and multiverse text of section 19 [Proposed] was written before the owner's H3 clarification of 19 December 2026, which keeps three distinct subjects: Branching Timelines & Alternate Realities, the Many-Worlds Interpretation and the Cosmological Multiverse (`docs/content-research/future-exploration/CONSOLIDATED-OWNER-REVIEW.md` §2). Section 19 does not change H3, and nothing here approves topic content, an evidence label or publication. The version number is unchanged |
| v0.3, amendment of 28 December 2026 | The owner's decisions VIS-C12 to VIS-C21 on the Release 1 visual implementation (section 2.7). They are dated exceptions and completions: the earlier rules are kept as written, with a dated note where one applies. Q-C is decided (VIS-C17). The owner review of the specification itself stays pending. The version number is unchanged |

**Role:** the central reference for M6 and M7 visual and interaction work.
- **Precedence:** it is consistent with the amended SRS v2.0, Technical Blueprint v0.4 (read with v0.3 as its base), Visual Guide v2.0 and Homepage Breakdown v0.2. If a conflict is found, the SRS and the Blueprints govern scope and architecture, and work stops until the owner decides.
- **Still not approved:** anything marked **[Proposed]**, **[Provisional]** or **[Open]**.
- **Milestones:** nothing here moves a milestone boundary or pulls Release 2 (M9 to M18; M18 added 20 December 2026) work into M0 to M8.
- **Implementation:** no migration, audio feature or M6/M7 feature is implemented by this document (section 18).

**Decision IDs:** this document's decisions are written **VIS-D11 to VIS-D20**. The Technical Blueprint already uses D1 to D26 for unrelated decisions (for example Blueprint D16, the order of M4 to M6), and the prefix keeps the two apart. For the same reason the owner's review decisions C1 to C4 of 14 December 2026 are written **VIS-C1 to VIS-C4**, because the SRS and the Blueprint already use C1 to C21. The owner's decisions of the same day on Q-O, Q-R, Q-P and Q-Q continue the series as **VIS-C5 to VIS-C8**.

**Base documents:**
- SRS v2.0;
- Technical Blueprint v0.3 and v0.4;
- Visual Requirements & Design Guide v2.0;
- Homepage Visual Breakdown v0.2;
- `EXOVERSE_PERFORMANCE_AND_SCALABILITY.md`;
- `UI_UX_REFERENCE.md`;
- `TRAPPIST-1e_VISITOR_EXPERIENCE_PLAN.md`.

**Tags:**

| Tag | Meaning |
| --- | --- |
| **[Decided]** | Approved by the owner |
| **[Existing]** | Already required by a base document |
| **[Proposed]** | Awaits review |
| **[Provisional]** | A number to be measured |
| **[Open]** | Unresolved |

---

## 1. Intent

Exoverse should feel like entering and exploring one real, digital universe: a scientific atlas with the immersion of the best interactive references. It is not a conventional website with a 3D sphere added to it. **[Decided]**

| Idea | Meaning |
| --- | --- |
| **Atlas** | The readable, navigable, sourced layer: HTML pages served by the Spring Boot backend. It always works, with or without WebGL, motion or sound. |
| **Instrument** | The visual language: precise, labelled and restrained. Hairlines, leader lines that point at something real, monospace annotations, one cold accent, provenance on every image. |
| **Observatory** | The spatial layer the visitor chooses to enter. Celestial bodies, environment and camera are in Three.js; information and controls are in HTML layered over them. |

**Division of labour [Decided]:**
- **HTML** carries readable scientific information, accessible navigation, labels, annotations and controls.
- **Three.js** carries the spatial environment, celestial bodies, environmental effects and camera interaction.

**What Exoverse is not:**
- a creative-developer portfolio;
- a game;
- a dashboard;
- a permanently running full-site canvas.

---

## 2. Decision log

### 2.1 Direction decisions (12 December 2026)

| ID | Decision | Where applied |
| --- | --- | --- |
| VIS-D11 | Five-layer model L0 to L4 (section 3). L4 Journey is a long-term ambition, gated by the sequence in K7. | §3, §14 |
| VIS-D12 | At most two independently animated layers at any moment. Static layers may build depth. | §6.3; Breakdown §2, §5.1, §6 |
| VIS-D13 | Sound is M7 scope: off by default, consent before loading or playback, ambient atmosphere, subtle interaction sounds, a persistent visible toggle, accessibility respected, nothing loaded before consent. | §8; SRS FR-33 |
| VIS-D14 | The backend owns the authoritative classification. The frontend's hard-coded class is fixed in M6. | §10, §11.1 |
| VIS-D15 | Sound "on" is never remembered across visits. | §8 |
| VIS-D16 | F3.6 measurement spike, development-only (section 14). | §14 |
| VIS-D17 | No orbital-element source is invented. Research first; no Journey until approved. | §15 |
| VIS-D18 | Native browser scrolling. No Lenis or other global smooth-scroll library. | Breakdown §6, §10 |
| VIS-D19 | No large textures, models or audio in Git. Resolve hosting before integrating substantial assets; M8 S3/CloudFront unless an earlier hosting decision is approved. | §12 |
| VIS-D20 | Budgets are provisional targets, measured on real devices and GPUs. | §12 |
| — | **One coherent universe** (section 4). | All layers |

### 2.2 Conflict resolutions (12 December 2026)

| ID | Resolution | Status |
| --- | --- | --- |
| K1 | Two-layer parallax rule applied to the hero. Pointer and scroll can never together animate more than two layers. Reduced motion gets a static or minimal experience. | **Decided; applied** to Breakdown §2, §5.1, §6 |
| K2 | The backend owns classification, approved in principle. **Four** classes are distinguished: `OBSERVATION`, `SCIENTIFIC_VISUALIZATION`, `ILLUSTRATIVE_VISUALIZATION`, `ARTIST_IMPRESSION`. A media asset's class is kept separate from a procedural scene's class. Video and audio are investigated separately (U10). | **Decided.** The data model was approved by O1 to O5 (§2.3) and is normative in the base documents. The **final schema and migration plan still need review before implementation** (O1 condition 7). |
| K3 | Subtle cursor-responsive camera drift on desktop fine-pointer devices, under the conditions in §6.1. | **Decided; applied** to Visual Guide §6, §7 and Breakdown §8 |
| K4 | The inline viewer becomes a portal (scene-derived poster, destination title, classification, Enter observatory), opening a full-bleed observatory whose state is in the URL. F3.6 is unchanged; built in M6. | **Decided; applied** to Visual Guide §5, §6, Breakdown §5.5, §8, UI/UX Reference |
| K5 | Native scrolling. Lenis is removed from the design documents. | **Decided; applied** to Breakdown §6, §10 and Visual Guide §16 |
| K6 | Sound is M7 scope, with a proper media architecture (section 11.3). No audio in Git. The M7 estimate is revised honestly. | **Decided; applied** to the SRS and Blueprint; audio data model approved by O5 (§2.3, §11.3) |
| K7 | L4 sequence: (1) complete Release 1; (2) complete the relevant Release 2 orbital-data integration; (3) research and approve the orbital data model; (4) establish provenance, epoch, time standards and uncertainty; (5) propose a Blueprint amendment for L4; (6) obtain approval. M10's JPL integration and orbit visualization do **not** authorize continuous travel. No continuous interplanetary travel in M6 or M7. | **Decided; applied** to the SRS and Blueprint |

### 2.3 Classification, media and estimate decisions (12 December 2026)

| ID | Decision | Conditions |
| --- | --- | --- |
| O1 | **Approved with conditions.** The media asset's visual class (`media_asset.visual_class`, named `image_class` in V1 and renamed by O7) classifies visual media files. `experience.scene_class` and `experience.scene_caption` classify the experience scene itself. Also approved: the four-value vocabulary, the portal poster role, and experience bundle format version 2. | (1) A published experience has a scene class and a scene caption. (2) The portal poster has the same class as its scene. (3) The seed validator enforces the classification consistency rules. (4) Flyway migrations stay separate from editorial data loading. (5) Every target database is audited before the migration is applied; an empty version-controlled seed folder does not prove a database is empty. (6) No existing published record is overwritten, deleted or silently reclassified. (7) No migration is implemented until the final schema and migration plan are reviewed. |
| O2 | **Approved:** `◎ ILLUSTRATIVE`. | The written label always accompanies the symbol, which is never the only signal. Rendering is checked in the chosen fonts and at mobile sizes. |
| O3 | **Approved:** OBSERVATION > SCIENTIFIC_VISUALIZATION > ILLUSTRATIVE_VISUALIZATION > ARTIST_IMPRESSION. This orders how directly a visual is grounded in observation and scientific data, **not visual quality**. A composite cannot claim a more observational class than its least observational visual component. | "Hypothetical" is a separate **qualifier**, not a fifth class. A hypothetical scene still has one of the four classes, which the qualifier never replaces. |
| O4 | **Approved:** the F3.6 neutral procedural sphere is `ILLUSTRATIVE_VISUALIZATION`. The black-hole visualization gets **no final class** until its construction, inputs, assumptions and scientific basis are documented. | `SCIENTIFIC_VISUALIZATION` only if the scene is genuinely derived from stated scientific models and parameters; otherwise `ILLUSTRATIVE_VISUALIZATION`. The label never invents scientific credibility. |
| O5 | **Approved with conditions:** a visual class on `IMAGE`, `VIDEO` and `MODEL_3D`; `AUDIO` as a separate media type; `audio_kind` values `RECORDING`, `SONIFICATION`, `COMPOSED`; no visual class on `AUDIO`; "sound design" attribution for composed ambience. | (1) Every visual media type has a valid class. (2) `AUDIO` has a valid `audio_kind` and no visual class. (3) Non-audio rows carry no `audio_kind`. (4) Credits, attribution, licensing and source provenance stay available. (5) No audio or substantial media in Git. (6) No audio request or `AudioContext` before explicit consent. (7) Sound off on every new visit. (8) Checked against Release 2 ML artifact needs (§11.4). (9) Hosting follows the approved plan; M8 S3/CloudFront is the default. |
| O6 | **Accepted** as rough part-time planning estimates: M6 about 5–7 weeks, M7 about 4–6 weeks. | Not commitments or deadlines. Milestone boundaries and dependencies are unchanged. |
| O7 | **Decided (final review pass):** the media column `image_class` is renamed `visual_class`, because it classifies images, videos and 3D models. | The rename is made by a new M6 Flyway migration (§11.2). The V1 migration is never edited. Tests that assert the V1 schema (`MigrationSchemaTest`, `ReferenceDataConstraintsTest`) change in the same commit as that migration, not before, because until then they describe the schema as it is. Any M5 code that maps `image_class` (card F5.6) is updated in the same change. |
| O8 | **Decided (final review pass):** every experience presented through the portal interaction has exactly one valid poster. | The poster rules and their validation are R-3, R-6 and R-7 (§11.2). |
| O9 | **Decided (final review pass):** existing published experiences and existing `VIDEO` and `MODEL_3D` rows are classified only through an explicit, reviewed, non-destructive process. | The process is §11.5. Nothing is classified silently, and no existing value is overwritten or reclassified. |

**Earlier decisions that stand:** V1 (layered offline-rendered hero) and V4 (pre-rendered pull-back, no WebGL on the homepage). V2 is closed by VIS-D18. V3 and V5 remain open.

### 2.4 Review decisions (14 December 2026)

| ID | Decision | Where applied |
| --- | --- | --- |
| VIS-C1 | **"The only document-level input listener is Escape."** Page-visibility lifecycle events are not input listeners. They are permitted for three things only: pausing rendering when the page becomes hidden; stopping or suspending sound when the page becomes hidden; and resuming only under the approved audio (§8) and visibility rules. | §5.7; Blueprint v0.4 §9.1; performance doc §4.2 |
| VIS-C2 | **No 3D asset is loaded before the visitor explicitly enters the experience.** Only the viewer code may be prefetched, under the conditions in §7.2. Models, textures and other large scene assets wait for Enter; approaching the viewport never loads them. Lazy loading and honest byte-based progress are kept. | §7.2; performance doc §4.2; Blueprint v0.4 §9.1; Visual Guide §7; Visitor Plan §6 |
| VIS-C3 | **Approved, previously [Proposed]:** P3 persistent chrome (§4.6), P5 HTML twins (§5.3), P6 key legend (§6.2) and P9 honest progress (§7.1). Every other proposed item keeps its status (§13, proposed items). | §4.6, §5.3, §6.2, §7.1; Visual Guide §6, §15; Blueprint v0.4 §9.1 |
| VIS-C4 | **Decision logs:** Q-H and Q-M, already decided, are recorded here, in SRS C21 and in Blueprint v0.4 D27, with their original dates. | This table; SRS C21; Blueprint v0.4 D27 |

**Classification-mark decisions recorded by VIS-C4** (detail in §10, R-5 and §13):

| ID | Decided | Decision |
| --- | --- | --- |
| Q-H | 12 December 2026 | Dashed outlines are reserved for computed or model-predicted results, including the Model prediction chip. Artist's impressions use ○ and the written label, never a dashed outline. Also Visual Guide VG-Q10. |
| Q-M | 14 December 2026 | Q-H applies to visual-class marks and the classification treatment around them, not to every dashed style. The AI-generated chip keeps its dashed outline and stays distinct from the Model prediction chip; the Speculative evidence label's dashed circle is an icon shape. Visual class, model-prediction status and evidence label stay separate. Also Visual Guide VG-Q11. |

Both stay closed. Nothing in section 19 reopens them.

### 2.5 Owner decisions on the cosmic direction (14 December 2026)

The owner's final concept review decided four of the questions raised in section 19. Each decision is recorded as the owner stated it. The conditions column lists rules that were already decided and still apply; it adds nothing new. Detail that the owner did not state stays **[Proposed]** in section 19.

| ID | Question | Decision | Conditions from rules already decided | Where applied |
| --- | --- | --- | --- | --- |
| VIS-C5 | Q-O | **The astronaut is a recurring travel companion, and it is allowed inside the observatory as a restrained companion.**<br>**Where it appears:** the homepage, Explore, topic pages, portal transitions, the black-hole, wormhole, multiverse and branching-timeline experiences, the observatory entrance and selected observatory moments, and the transitions between experiences.<br>**Inside the observatory:** it may stand beside the visitor's field of view, appear near the edge of the scene, look toward the object, appear during important transitions or briefly accompany a discovery. When the visitor interacts with a scientific visualization, it moves aside, becomes less prominent or disappears for a while.<br>**It never obstructs** scientific objects, measurements, labels, annotations, navigation or controls. The scientific object is always the primary focus. It is a companion, not permanent decoration.<br>**Character:** the identity of the concept's six-pose guide sheet is kept (suit, proportions, materials, lighting and style). Poses and orientations vary; one image is not pasted repeatedly.<br>**Presentation:** chosen per experience, from pre-rendered assets, skeletal animation or reusable 3D animation. A continuously animated 3D astronaut is not required. | (1) Outside L3, only pre-rendered images: no 3D asset loads before Enter (VIS-C2), and the homepage has no WebGL (V4).<br>(2) Inside L3, any companion asset loads after Enter and counts toward honest progress (P9).<br>(3) The companion counts toward the two animated layers (VIS-D12). Reduced motion and Pause motion hold a still pose.<br>(4) Under R-2, an image or scene that contains the companion is at most ○ ARTIST'S IMPRESSION. Whether a separately labelled companion layer outside the scene canvas leaves the scene class unchanged is open (Q-T).<br>(5) The portal poster never contains the companion, because the poster carries the scene's class (O8, R-3).<br>(6) Decorative instances are hidden from screen readers; the companion's ○ tag is shown while it is visible.<br>(7) Masters and renders stay out of Git (VIS-D19).<br>(8) Nothing is scheduled by this decision. Which appearances are built, and in which milestone, is Q-U. Breakdown §3 option C (a live 3D hero astronaut) stays deferred for the hero. | §19 P19, P23, P26; Visual Guide §1, §5, §6; Breakdown §8 |
| VIS-C6 | Q-R | **Selected spatial transitions are approved beyond the homepage.** The site should feel like one interconnected universe rather than unrelated pages.<br>**Where:** selected sections may trigger camera-driven spatial transitions, and selected experiences are joined by smooth transitions, where the movement improves the journey. Not every scroll becomes an animation.<br>**Kept:** the homepage pull-back sequence.<br>**Every transition:** can be interrupted, respects reduced motion, keeps Back and Forward working, supports keyboard and touch, and never traps the visitor. | (1) Native scrolling (VIS-D18). No new pinned sequence is approved; the pull-back remains the only one.<br>(2) At most two animated layers (VIS-D12).<br>(3) On L0 and L1 pages the "camera" is pre-rendered layers and composited transforms: no 3D asset before Enter (VIS-C2) and no WebGL on the homepage (V4). Inside L3, transitions are camera moves (§6.4; P7 proposed, timings provisional).<br>(4) Page transitions use the GSAP scope already approved (Blueprint v0.4 §9.1). No new dependency.<br>(5) Which sections carry a transition is chosen page by page in design; scheduling is Q-U. The mechanism stays proposed (P20). | §6.3; §19 P20; Visual Guide §5, §7; Breakdown §8 |
| VIS-C7 | Q-P | **The branching timeline is approved as a later What If experience.**<br>**It contains:** a main timeline; alternative hypothetical branches; the premise of each branch; the assumptions behind each scenario; a comparison between branches; and a "Return to main path" interaction.<br>**Framing:** established science and hypothetical scenarios are clearly distinguished, and hypothetical branches are never presented as observed timelines.<br>**Placement:** Later (SRS §12, Expansion), unless an approved roadmap decision changes it. | No milestone, requirement, schema or API is added. Still proposed details of P25 (§19.4): the two kinds of branch, the per-branch labels and the camera behaviour. | §19 P24, P25, §19.4, §19.5 |
| VIS-C8 | Q-Q | **Science and scenario are separate records.** The scientific and theoretical context belongs to topic records in Multiverse & Theoretical Physics. The interactive branching experience belongs to What If. Scientific topic records and hypothetical experience records are kept separate. | The concrete records (scenario, branch, assumption, source) are not designed. They need an SRS amendment, a Blueprint amendment and the reviewed schema and migration process when the experience is scheduled. | §19.4; SRS C21; Blueprint v0.4 D27 |

**Still open after these decisions:**
- **Q-N (wormhole placement) is not decided.** At the owner's direction the wormhole is presented as a Later concept for now, pending a formal reconciliation of SRS FR-07 with Blueprint v0.3 §3 and §11. No document's placement text changes.
- **P19 to P26** stay **[Proposed]**, except where a decision above states the same thing (§13, proposed items).
- **Two new questions** come from VIS-C5 and VIS-C6: Q-T (the companion and the composite rule) and Q-U (scheduling) (§13).
- **Not reopened:** VIS-D11 to VIS-D20, K1 to K7, O1 to O9, and VIS-C1 to VIS-C4.

### 2.6 Owner decisions of 15 December 2026

The owner's execution brief of 15 December 2026 stated three decisions. Each is recorded as stated. The conditions column lists rules that were already decided and still apply.

| ID | Question | Decision | Conditions from rules already decided | Where applied |
| --- | --- | --- | --- | --- |
| VIS-C9 | Q-T | **A companion outside the scientific visualization does not change the visualization's scientific classification.** The companion may appear inside or outside the observatory's 3D canvas. It carries its own ○ Artist's impression label where it applies, never obstructs scientific objects or information, and moves aside, becomes less prominent or disappears during scientific interaction. | (1) Drawn inside the canvas, the companion is part of the scene, and R-2 (O3) applies: the scene is then at most ○ ARTIST'S IMPRESSION. (2) The poster never contains the companion (VIS-C5 condition 5; O8, R-3). (3) VIS-C5 conditions (1) to (8) still apply. | §13 Q-T; Visual Guide §6; SRS C21; Blueprint v0.4 D27, §8.6 |
| VIS-C10 | Black-hole direction | **The black-hole experience has a cinematic direction inspired by the black-hole imagery of the film *Interstellar*:** warm golden and amber accretion-disk colours, dramatic gravitational lensing, deep space backgrounds, strong depth and cinematic lighting. Scene colours are kept separate from the UI accent system. Scientific credibility is not sacrificed for appearance: the experience documents which elements are scientifically grounded and which are illustrative. | (1) The scene class is assigned only after its basis is documented (O4). The basis lists each element as computed, approximated or stylized. (2) The scene caption says what is simplified (§10). (3) No 3D asset before Enter (VIS-C2); the honest-progress, key-legend and HTML-twin rules apply (VIS-C3). (4) V5 (the ember UI accent) stays open; this palette is scene colour, not a UI token. | §9; Visual Guide §6; SRS C21; Blueprint v0.4 D27, §8.6 |
| VIS-C11 | Homepage milestones (Breakdown build order) | **M4 includes the functional homepage skeleton:** a basic homepage layout, navigation, the Explore section, category cards and a placeholder hero. **M7 includes** the final cinematic astronaut artwork, advanced hero animations, scroll-linked visual choreography, and final visual polish and cinematic transitions. The functional homepage is not delayed until M7. | (1) The M4 placeholder hero uses no WebGL (V4) and no scroll choreography; the Breakdown's placeholder plate and grey silhouette stand in for the artwork. (2) Featured topics stay HB-Q2. (3) Blueprint v0.3's M4 card (Explore, categories, graph, curation checklist, first ten topics) is unchanged; this adds the homepage skeleton to it. | Homepage Breakdown amendment note; SRS C21; Blueprint v0.4 D27, §8.6 |

**Assumptions recorded with these decisions (reversible, not owner decisions):**
- "Inspired by" means palette, mood and lensing character only. No frames, assets or likeness from the film are used.
- Whether the disk shows Doppler brightening (one side brighter than the other) is a basis choice. It is recorded in the O4 basis and the caption, not assumed.

**Still open:** Q-N (wormhole placement; a proposed resolution is in `EXOVERSE_STATUS_AND_DECISIONS.md`), Q-U (scheduling), and the questions in §13.

---

### 2.7 Owner decisions of 28 December 2026 (Release 1 visual integration)

On 28 December 2026 the owner approved ten decisions about the Release 1 visual implementation, each with the limits below. Most are dated exceptions: the rule they name is kept as written and still governs everything outside the exception. None of them changes the evidence labels, the four visual classes, the schema or an API.

| ID | Subject | Decision | Limits | Rule it excepts or completes |
| --- | --- | --- | --- | --- |
| VIS-C12 | Invented planet surface and rotation | **The Planet Viewer may show an invented surface, limb glow, light and slow turn**, with a caption that says they are invented. | (1) Only for the synthetic mockup planet. (2) A real object shows only established, sourced properties, as §10 item 2 says. (3) No experience for a real topic is loaded while the viewer draws the invented surface; the owner decides again first. | Exception to §10 item 2 |
| VIS-C13 | Who sets the visual class | **The class written in the frontend stays until the M6 migration**, for the Planet Viewer, the astronaut and the homepage's opening drawing. | Temporary, and for these three only. Backend classification remains the direction: when the API supplies `scene_class` and `scene_caption`, the frontend's own class is removed. | Temporary exception to VIS-D14 and §10 item 1 |
| VIS-C14 | Planet image storage | **The two planet stills may be bundled with the frontend.** | Temporary, until M6. Then the still is the experience's one `POSTER` media row, with its class, alt text, credit and licence (R-3, O8). | Temporary exception to R-3, O8 and VIS-D19 |
| VIS-C15 | Moving layers | **More than two layers may move in Release 1:** the sky's two star depths and its plate, leaning words, unfolding sections (content revealed as the page scrolls; confirmed by the owner on 28 December 2026), the astronaut, and the planet's own movement. | Release 1 only, and only these. Reduced motion shows everything still, and "Pause motion" holds the observatory still. Anything new follows VIS-D12. | Exception to VIS-D12 and §6.3 |
| VIS-C16 | Homepage movement before M7 | **The shared sky may move on the homepage** with the pointer and the scroll. | The homepage gets no scroll choreography of its own before M7: scroll travel and the pull-back stay in M7. No WebGL on the homepage. | Exception to VIS-C11, condition 1 |
| VIS-C17 | Sound before M7, site-wide | **Sound is allowed on every page and may ship before M7.** This decides Q-C. | Off on every visit, started only by the visitor's own press, never remembered. No `AudioContext` and no audio request before that. The toggle is visible on every page. It is generated in the browser, so no audio file is in Git. The rest of §8 applies. | Completes §8 (Q-C); exception to VIS-D13's M7 timing |
| VIS-C18 | Astronaut artwork | **The drawn astronaut is a placeholder** until the final artwork. | The final artwork stays in M7 (VIS-C11). Its provenance and licence are still an open decision. | Within VIS-C5 and VIS-C11 |
| VIS-C19 | Size limits | **Limits for what the frontend ships:** 400 KB for all images together, 450 KB for the main script, 1,000 KB for the 3D scene. | Uncompressed file sizes, 1 KB = 1,000 bytes, as the production build reports them. The provisional targets of §12 stay. | Completes VIS-D20 and §12 |
| VIS-C20 | "Artist's impression" | **The Planet Viewer is labelled ○ Artist's impression** while its surface is invented. | The neutral sphere of O4 keeps ◎ Illustrative visualization if it returns. | Applies O4 to an imagined appearance |
| VIS-C21 | Sound credit | **"Sound design · Prabhat Gupta · MIT licence".** | The credit still says that the sound is not a recording from space. | Applies §11.3 |

**Still open:** the rest of Q-U (further companion appearances and transitions), Q-F (hosting before M8), and how the Planet Viewer shows a real, unresolved world.

**How VIS-C12 is kept (28 December 2026).** The frontend draws the invented planet, its still picture and its turning only for an experience whose `experienceType`, as the API sends it, is `SYNTHETIC_PLANET_VIEWER`. Every other type, `PLANET_VIEWER` included, gets the topic's still collection drawing, captioned "Illustration · Not a picture of …". Names and addresses are never consulted. The new value is used by test fixtures and the local demo only: the seed loader's approved vocabulary is still `PLANET_VIEWER` alone, so no bundle can load it. The mark belongs to the experience; no field says whether a *topic* is a real object. **Owner approval (28 December 2026):** `SYNTHETIC_PLANET_VIEWER` is approved as a synthetic-only experience marker, restricted to local demos and synthetic test fixtures until separately approved for backend support; real astronomical objects must continue to fail safely and never show an invented surface or rotation.

---

## 3. Experience architecture: five layers

| Layer | What it is | Technology | Milestone |
| --- | --- | --- | --- |
| **L0 Atlas** | Every page and route; real data from Spring Boot. Works with no WebGL, motion or sound. | React, HTML, Tailwind | M3 to M5 (exists, growing) |
| **L1 Plate** | Cinematic pre-rendered imagery: homepage hero, pull-back, section openings. Depth from static layers; at most two animated layers. | AVIF/WebP layers, CSS `transform`, GSAP only for the hero intro and pull-back | M7 |
| **L2 Portal** | The door into the observatory: scene-derived poster, destination title, classification mark, **Enter observatory**. Nothing heavy downloads before Enter. | HTML, image | M6 |
| **L3 Observatory** | A full-bleed 3D scene for one destination, with HTML annotations, controls and an information panel over it. Its state is in the URL. | R3F / Three.js, lazy-loaded chunk | Basic viewer from F3.6; shell in M6 |
| **L4 Journey** | Continuous travel between destinations in one connected space. | Not designed | After the K7 sequence; **not** in Release 1, and not authorized by M10 |

**Invariant [Decided, existing]:** no layer above L0 is needed to reach information. Every fact in L1 to L4 is also on an L0 page, and every action has an HTML or keyboard equivalent.

---

## 4. One coherent universe [Decided intent; mechanisms Decided through K4 or Proposed]

1. **The door, not the destination (K4, decided).**
   - On a topic page, the homepage Experiences section and the Experiences gallery, a 3D experience appears as a portal. Enter grows the portal into the full-bleed observatory: a shared-element transition from the poster's bounds to the viewport, about 400–500 ms **[Provisional]**.
   - Close shrinks it back and returns keyboard focus to Enter.
   - A live canvas never sits as a small rectangle beside body text.
2. **One sky [Proposed].** The site background, the pre-rendered plates and the observatory backdrop share one starfield style and one palette, so entering brings the body forward rather than changing the world.
   - The generic starfield is decorative, **not a map of any real sky**, hidden from screen readers, and explained on the "How to read what you see" page.
   - A real sky, as seen from somewhere, would have to come from data (section 10).
   - Whether a decorative starfield counts as a visual component under the O3 composite rule is open (Q-A, section 13). If it does, a scene that contains one can be at most `ILLUSTRATIVE_VISUALIZATION`.
3. **One lighting language [Proposed].** Plates, posters and scenes share one cold key light, a dark fill and **one glow only**, the atmospheric limb (Breakdown §2). No warm accent.
4. **Posters come from the scene [Decided via K4].** Each portal poster is rendered from its own scene's opening camera position. The door shows what is behind it.
5. **One annotation system [Existing, extended].** Every layer uses the same components:
   - the leader line (1 px, ending in a dot, pointing at something real);
   - the monospace label;
   - the classification mark;
   - the value-kind marker.

   In the observatory, leader lines are anchored to each body's projected screen position.
6. **Persistent chrome [Decided VIS-C3, 14 December 2026; P3].** The site navigation, the visual-class mark with its written label, and the sources control are the same components on every layer and stay reachable inside the observatory.
7. **Space follows meaning [Proposed].** A spatial move only follows a real, stored relationship (an `ORBITS` edge, a parent system, a related topic).
8. **Continuity across routes [Existing].** View Transitions where supported (Breakdown §6). Instant change under reduced motion.

---

## 5. 3D environment and navigation [Decided through K4 unless marked]

1. **The URL represents the active experience state.** Entering, selecting a body and closing change the URL. Refresh, Back and sharing restore the same state. Route paths are set in the M6 plan.
2. **Site navigation stays in HTML, outside the canvas,** and is always reachable.
3. **Every meaningful interactive 3D object has an accessible HTML twin:** an annotation with a leader line and an entry in an HTML index list. **[Decided VIS-C3, 14 December 2026; P5]**
4. **Scroll belongs to the page on atlas pages.** Wheel and pinch act on the scene only inside the entered observatory.
5. **Close:** Esc or a visible Close control returns to the original page with correct keyboard focus.
6. **One-way data flow:** Spring Boot → DTO → scene configuration. A scene draws only what the API supplies.
7. **No global input capture:** pointer, wheel, key and audio handling stays scoped to the observatory element while it is open. **The only document-level input listener is Escape** [Decided VIS-C1, 14 December 2026], attached while the observatory is open.
   - Page-visibility lifecycle events (`visibilitychange`) are not input listeners. They are permitted only to pause rendering when the page becomes hidden, to stop or suspend sound when it becomes hidden, and to resume only under the approved audio (§8) and visibility rules.
   - Whether the same rule also applies outside the observatory, for example to the ⌘K search hint in Breakdown §5.6, is open (Q-S).

---

## 6. Interaction specification

### 6.1 Cursor-responsive camera [Decided K3; values Provisional, tuned in the VIS-D16 spike]

- **Where:** desktop, fine-pointer devices only (`(hover: hover) and (pointer: fine)`). The listener is on the canvas element, with no global pointer takeover.
- **Movement:** a small offset toward the pointer, about ±3° yaw and ±2° pitch, eased over about 300–600 ms.
- **Dragging:** stays direct and 1:1, with no easing while the pointer is down. Drift is disabled during a drag and eases back afterwards. Release momentum may decay from the release velocity.
- **Disabled:** on touch-only devices, under `prefers-reduced-motion`, and while "Pause motion" is on.
- **Annotations:** follow their projected anchors, so a label and its body move as one group.

### 6.2 Controls [Existing, extended]

- Drag to rotate, wheel or pinch to zoom, reset, keyboard equivalents (arrows, +/−, R), and Esc to close.
- A small, always-visible key legend that explains the available interactions **[Decided VIS-C3, 14 December 2026; P6]**.
- Single-tap or keyboard alternatives for every drag (WCAG 2.5.7). Targets of at least 24 × 24 px (2.5.8).

### 6.3 Parallax and the animation budget [Decided VIS-D12, K1]

- **At most two independently animated layers at any moment.** Pointer, scroll, drift, intro and any loop all count toward the same total. Static layers may build depth.
  - *(Exception, 28 December 2026, VIS-C15, §2.7.)* The layers of the Release 1 implementation that VIS-C15 names may move together. Every other layer follows this rule.
- **Homepage hero:**
  - Pointer and scroll offsets are **summed onto the same two layers**: the astronaut, and the planet group (the small floating bodies moving as one group).
  - The headline, background plate and limb glow have no independent motion; they scroll with the page.
  - The load reveal is sequenced in steps of at most two animated layers.
  - While the optional plate loop plays, it counts as one layer: only the astronaut may move, and the planet group holds still.
- **Reduced motion:** static layers, one 200 ms fade. **Pause motion:** static.
- **Observatory:** depth is real, so parallax comes from the camera (§6.1).
- **Beyond the homepage (VIS-C6, 14 December 2026):** selected spatial transitions on other pages follow this same budget. The companion (VIS-C5) counts as one of the two layers whenever it moves.

### 6.4 Camera transitions [Proposed]

- Smooth ease-in-out moves, about 1.2–2.5 s **[Provisional]**. Any input interrupts a move, and Esc completes it.
- Under reduced motion, a 200 ms crossfade or a cut.
- Camera easing runs in the scene's frame loop. GSAP stays limited to the hero intro, the pull-back and page transitions (Blueprint v0.3 §8, extended to the pull-back by v0.4 §9.1).

### 6.5 Visual effects [Proposed]

- **Allowed:** the one limb glow; a faint, slow starfield; gentle exposure change on entry.
- **Not allowed:**
  - more than one glow;
  - decorative flares or chromatic aberration;
  - particle overload;
  - flashing more than three times a second;
  - any effect that suggests unestablished features (atmosphere, clouds, aurorae, surface detail).
- Post-processing only if the spike shows it is affordable on mid-tier devices.

### 6.6 Behaviour matrix

| Condition | Homepage (L1) | Portal (L2) | Observatory (L3) |
| --- | --- | --- | --- |
| Desktop, fine pointer | Two-layer parallax and scroll choreography | Poster, Enter | Drift, drag, zoom, transitions |
| Touch | No pointer parallax | Poster, full-width Enter | Drag and pinch; no drift |
| Reduced motion | Static, one 200 ms fade | Poster | No drift, no flights; render on input only |
| Pause motion on | Static | — | No drift; render on input only |
| No WebGL / context lost | — | Poster, explanation, topic link | Static fallback with retry (existing) |
| Save-Data | Static layers | Poster; Enter states the download size | As default once entered |

---

## 7. Loading and entry

### 7.1 Honest progress [Decided: no fake percentages; mechanism Decided VIS-C3, 14 December 2026, P9; timings Provisional]

Loading progress reflects actual asset loading and byte sizes. A percentage or progress state is never invented.

- **Source of truth:** a build-time asset list with each file's byte size. Progress shows files and bytes actually received ("3 of 5 files · 2.1 of 4.8 MB"). A percentage, if shown, is computed only from those bytes.
- **Unknown total:** an indeterminate indicator plus the bytes received.
- **Behaviour:** progress never goes backwards. Under about 1 s, show only the poster. Past about 10 s, show an estimate and Cancel. The 1 s and 10 s thresholds are **[Provisional]**.
- **Failure states:** retry, WebGL fallback, context-loss retry, cancel back to the portal.
- **Announcements:** a polite live region, updated in steps.
- **Procedural scenes:** these have no asset bytes, so only the code chunk counts.

### 7.2 Entry

- The observatory has an entry step. Atlas content is never gated.
- **M6:** one silent **Enter observatory** control (click or Enter key; no hold-to-enter).
- **M7:** **Enter** (primary, silent) and **Enter with sound** (secondary).
- **Before entry [Decided VIS-C2, 14 December 2026]:** no 3D asset (model, texture or other scene asset) is loaded before the visitor explicitly enters the experience. There is no canvas, no WebGL context, no audio bytes and no `AudioContext`. Only the viewer's code chunk may be prefetched as the portal nears the viewport, and only where measurement shows a clear benefit, never under Save-Data (performance doc §4.2). Approaching the viewport never loads an asset.

---

## 8. Sound (M7) [Decided VIS-D13, VIS-D15; mechanism Proposed]

- **Default:** off on every new visit. "Sound on" is kept **in memory only** for the current page session. Nothing is written to storage, so a reload or a new visit is silent.
- **Where sound can play:** the observatory. Whether any sound plays on the homepage or in site navigation is open (Q-C); until that is decided, no sound is specified outside the observatory.
  - *(Decided 28 December 2026, VIS-C17, §2.7: Q-C.)* Sound may play on every page, and may ship before M7. It stays off until the visitor turns it on.
- **Consent:** explicit, through "Enter with sound" or the sound toggle. Before consent there are no audio requests and no `AudioContext`.
- **Toggle:** persistent and visible on every surface where sound can play, for as long as it can play there (today, the observatory). It states its current setting in words, and it is a real button with keyboard operation and a visible focus ring. It also meets WCAG 1.4.2: any sound that plays for more than 3 seconds can be stopped.
- **Ambience and cues** (the only sounds that may play without a separate action once sound is on):
  - an ambient space atmosphere that is premium and not repetitive;
  - subtle cues for important actions only (entering, leaving, selecting).

  There is no generic music loop.
- **Recordings and sonifications presented as content** (for example a Mars microphone recording):
  - They play only when the visitor presses their own play control, even when sound is already on. They never autoplay.
  - They have visible play, pause and stop controls, operable by keyboard.
  - They have a text alternative that conveys the same information (WCAG 1.2.1): what is heard and how it was captured; for a sonification, also which data is mapped to which sound.
  - Their credit names the kind and source (§11.3).
- **Lifetime:** sound fades out and stops when the page becomes hidden and when the visitor leaves the experience. On return it resumes only if it was on and the visitor is still in the same session.
- **Meaning:** sound never carries information that is not also shown.
- **Reduced motion:** sounds tied to automatic motion do not occur when that motion is off. "Pause motion" and the sound toggle are separate controls.
- **Honesty [Decided O5, see §11.3]:** composed ambience is labelled as sound design. It is never presented as a recording from space; sound does not travel through the near-vacuum of space. A real recording (for example from a microphone on Mars) or a sonification of data is labelled as such, with its source.
- **Assets:** no audio in Git (VIS-D19). Every file is credited and licensed (§11.3).

---

## 9. Visual language

- **Tokens and type:** the Visual Guide §3 and Breakdown §2 set only. Ice is the only interaction accent. **[Existing]**
- **Instrument register:**
  - 1 px hairlines;
  - leader lines that end in a dot;
  - IBM Plex Mono annotations at 11–12 px, uppercase, tracking +0.08em;
  - square-cornered hairline frames.

  **[Existing]**
- **Bracketed monospace region labels:** never imitating data. **[Proposed]**
- **Observatory look:**
  - near-black space;
  - one cold key light and one limb glow;
  - matte bodies;
  - unresolved worlds as featureless shaded spheres;
  - minimal chrome: an information panel, controls, the key legend, the sound toggle (M7) and the persistent chrome of §4.6 (the site navigation, the visual-class mark with its label and the sources control; VIS-C3).

  **[Proposed]**
- **Rejected:**
  - neon overlays with decorative telemetry;
  - glossy product-hero rendering;
  - rainbow gradients;
  - glowing outlines;
  - backdrop blur outside the navigation bar.

---

## 10. Scientific honesty in the universe

1. **Classification from the backend (VIS-D14, K2, O1 to O5).** Every plate, poster and scene shows the class supplied by the API, as its mark **and** its written label:

   | Mark | Label |
   | --- | --- |
   | ● | OBSERVED |
   | ◐ | VISUALIZATION |
   | ◎ | ILLUSTRATIVE |
   | ○ | ARTIST'S IMPRESSION |

   - "Hypothetical" is added as a qualifier where it applies, never in place of the class.
   - **No dashed outline [Decided Q-H, 12 December 2026; scope clarified by Q-M, 14 December 2026]:** a visual-class mark, and the classification treatment around it (tag, frame, caption mark), never uses a dashed outline. An artist's impression is shown by ○ and its written label only.
     - The restriction covers visual-class marks, not every dashed style in the product.
     - The Model prediction chip (Visual Guide §14.5), the AI-generated chip (§14.6) and the Speculative evidence label's dashed-circle icon (§14.1) keep their dashed styling.
     - The AI-generated chip's meaning comes from its text and spark icon, never from the outline alone, and it stays distinct from the Model prediction chip.
   - **Three concepts stay separate [Decided Q-M]:**
     - the visual class says what kind of picture it is;
     - the model-prediction status says a model produced the result;
     - the evidence label says how strong a claim is.

     A model-produced image shows its class and the Model prediction chip. Neither replaces or implies the other, and neither changes the evidence label (§11.4, item 6 below).
   - The frontend never decides or infers a class. If one is missing, that is an error state, limited to the portal and observatory **[Proposed]**: the mark reads "Classification unavailable", the scene is not shown, and the Atlas page stays fully readable. The deployment order in §11.5 keeps every existing published experience out of this state.
   - *(Temporary exception, 28 December 2026, VIS-C13, §2.7.)* Until the M6 migration, the class of the Planet Viewer, of the astronaut and of the homepage's opening drawing is written in the frontend.
2. **Unresolved worlds:**
   - no surface textures, colours, oceans, clouds, atmospheres or day/night rotation unless established and sourced;
   - no assumed tidal locking;
   - orbital period is never presented as rotation (Visitor Plan H1, H5, T5).
   - *(Exception, 28 December 2026, VIS-C12, §2.7.)* The synthetic mockup planet may have an invented surface and rotation. These rules are unchanged for every real object.
3. **Positions and orbits** come only from stored values with source, epoch and uncertainty. Simplifications are stated on screen. A body with no data is not drawn.
4. **No decorative numbers.** Every number shown is a stored value with a unit, a source, its uncertainty and a value kind. There are no cursor readouts or fake telemetry.
5. **Credits for all media**, including textures, models, starfields and audio.
6. **Four marks stay separate:** evidence label, research status, classification and value kind. **[Existing]**

---

## 11. Classification and media data model (K2, U10, K6; approved O1 to O5 and O7 to O9)

**Status:** [Decided] as a model. **The final schema and migration plan must be reviewed before any migration is written** (O1 condition 7). Nothing in this section has been implemented.

### 11.1 What the current schema can and cannot represent (checked 12 December 2026)

| Question | Finding (V1 migration, DTOs, seeds) |
| --- | --- |
| Can the media class column (`media_asset.image_class` in V1) represent the four classes? | **No.** It is `ENUM('OBSERVATION','SCIENTIFIC_VISUALIZATION','ARTIST_IMPRESSION')`, with no illustrative value. |
| Can video or 3D models carry a class? | **No.** `ck_media_image_class` requires a class on `IMAGE` rows and forbids it on `VIDEO` and `MODEL_3D`. |
| Can audio be stored? | **No.** `media_type` is `ENUM('IMAGE','VIDEO','MODEL_3D')`. |
| Can a procedural scene carry a class? | **No.** `experience` has no class column, and a procedural scene has no media row. |
| Does the API expose any of it? | **No.** `ExperienceDetailDto` has slug, title, type, evidence label and description only. `MediaDto` is an empty placeholder. |
| Source link and retrieval date for media? | Not yet. Blueprint v0.3 §18 adds `provider_id`, `external_id`, `source_url` and `retrieved_at` to `media_asset` in **M5**. |
| Is there a poster role? | **No.** `experience_media.role` is free text (`VARCHAR(60)`, nullable), with no `POSTER` value and no limit of one. |
| Can the experience bundle loader classify an existing experience? | **No.** It never updates a row: an experience whose slug already exists must match the bundle exactly, or the run aborts and nothing is written. Existing records therefore need the separate process in §11.5. |
| Existing data a migration could break? | None in version control: `backend/seed/experiences/experiences.json` is deliberately absent, and no seed contains media. This does **not** prove any database is empty (O1 condition 5). |

### 11.2 Classification [Decided O1, O3, O4]

**Vocabulary,** ordered by how directly the visual is grounded in observation and scientific data, **not by visual quality**:

| # | Value | Mark and label | Meaning |
| --- | --- | --- | --- |
| 1 | `OBSERVATION` | ● OBSERVED | Light or signal actually recorded by an instrument |
| 2 | `SCIENTIFIC_VISUALIZATION` | ◐ VISUALIZATION | Genuinely derived from stated scientific data, models and parameters |
| 3 | `ILLUSTRATIVE_VISUALIZATION` | ◎ ILLUSTRATIVE | An explanatory or illustrative rendering that makes no claim about the actual surface or appearance |
| 4 | `ARTIST_IMPRESSION` | ○ ARTIST'S IMPRESSION | An artistic depiction of an inferred or imagined appearance |

**Two places it is recorded:**
- **Visual class:** `media_asset.visual_class` (V1's `image_class`, renamed by O7), describing a visual file (`IMAGE`, `VIDEO`, `MODEL_3D`).
- **Scene class:** `experience.scene_class`, with `experience.scene_caption` (the disclaimer text), describing what the visitor sees in a procedurally generated or composed scene.

**Rules:**
- **R-1:** a published experience has a scene class and a scene caption.
- **R-2:** a composite cannot claim a class more observational than its least observational visual component, whether a file or a procedural element (O3). It may be classed less observational, never more.
- **R-3 (O8):** every experience presented through the portal interaction has **exactly one** valid poster: an `experience_media` link with role `POSTER` to an `IMAGE` row that was rendered from the scene, whose visual class equals the scene class, and which has alt text, a credit and a licence. In M6 every published 3D experience is presented through the portal (K4), so each one needs a poster before the portal ships.
- **R-4:** "Hypothetical" is a separate qualifier, shown beside the class mark and label and never replacing them. A hypothetical scene still has one of the four classes (O3). How the qualifier is stored is part of the migration plan.
- **R-5:** the mark is always accompanied by its written label. The symbol is never the only signal (O2). No visual-class mark or its classification treatment uses a dashed outline (Q-H, scope clarified by Q-M; §10).
- **R-6: who checks what (O1 condition 3).**
  - **Automated validation**, by the bundle validator and by the §11.5 process, before anything is written:
    - R-1: the scene class and caption are present and the class is one of the four values;
    - R-3 in full: exactly one poster, role, media type, class equality, alt text, credit and licence;
    - every visual media row has a valid visual class and no `audio_kind`, and every audio row the reverse;
    - the machine-checkable part of R-2 only: the scene class is not more observational than the class of any media file linked to the experience.
  - **Human review**, recorded with the bundle's approval:
    - R-2 for procedural and composed components (geometry, shading, starfield, lighting, effects), which no validator can inspect;
    - whether the class and caption are truthful, and whether "Hypothetical" applies (R-4).

    The validator never reports R-2 as checked for procedural components.
  - **The schema** enforces what a single table can: R-1 as a check constraint once §11.5 permits, the media type and class rules as a check constraint, and **[Proposed]** at most one poster per experience as a functional unique index. R-3's class equality spans two tables, so it is enforced by the validator and by the API (R-7), not by a constraint.
- **R-7: poster mismatch at read time [Proposed].** The API serves a poster only if it satisfies R-3 when read. Otherwise it returns no poster for that experience and logs a warning naming the experience. It never substitutes another image and never changes a class. The frontend treats a missing poster on a portal experience as an error state: a text-only portal (title, class mark and label, scene caption, Enter) with no substitute image.

**Editorial classes (O4):**
- **F3.6 neutral procedural sphere:** `ILLUSTRATIVE_VISUALIZATION`.
- **M6 black-hole visualization:** **no class yet**. Its construction, inputs, assumptions and scientific basis are documented first. It is `SCIENTIFIC_VISUALIZATION` only if genuinely derived from stated models and parameters; otherwise `ILLUSTRATIVE_VISUALIZATION`.

**Migration outline [Decided in principle; the final plan is reviewed first]:**
1. **Audit every target database first:** local, any staging and any production (O1 condition 5). Count:
   - `media_asset` rows by type and class;
   - `experience` rows by publication status;
   - `experience_media` rows by role.
2. **M6 schema-only Flyway migration**, at the next free version. V1 is never edited (O7). In order:
   - drop `ck_media_image_class` (MySQL refuses to rename a column that a check constraint uses);
   - rename `image_class` to `visual_class` and add `ILLUSTRATIVE_VISUALIZATION` to its values, in one column change. Every existing value is kept as it is;
   - add nullable `scene_class` (the same four values) and `scene_caption` to `experience`;
   - add the replacement media check (step 3);
   - **[Proposed]** add a functional unique index allowing at most one `POSTER` link per experience.

   The `AUDIO` type, `audio_kind` and `duration_ms` (§11.3) come in a separate M7 migration, after the audio migration plan is reviewed (Blueprint v0.4 §9.2).
3. **Constraint timing.** The column is never left unconstrained:
   - **Media check:** if the audit finds no `VIDEO` or `MODEL_3D` row, the final check is added: every visual row has a visual class. Otherwise an interim check is added: `IMAGE` rows must have a class and `VIDEO` and `MODEL_3D` rows may have none. A later migration replaces it with the final check, after §11.5 has classified those rows.
   - **Experience check** ("a published experience has `scene_class` and `scene_caption`"): added in the same migration only if the audit finds no published experience. Otherwise a later migration adds it, after §11.5.
4. **Data:** Flyway never writes classification data (O1 condition 4). Classes arrive only through:
   - the reviewed experience bundle, format version 2, for new experiences;
   - the reviewed media path, for new media;
   - the §11.5 process, for records that already exist.
5. **Existing published records** are never overwritten, deleted or silently reclassified (O1 condition 6, O9). See §11.5.
6. **Tests:** the tests that assert the V1 column name and check (`MigrationSchemaTest`, `ReferenceDataConstraintsTest`) are updated in the same commit as the migration. New tests cover the rename, the kept values, the interim and final checks, and the poster index.

**Experience bundle format version 2 [Proposed; reviewed with the migration plan]:**
- `bundleVersion: 2` adds:
  - `sceneClass` and `sceneCaption`, required and never defaulted;
  - a poster for every portal experience (R-3). How the bundle identifies or creates the poster's media row is open (Q-K).
- The loader accepts version 2 only once the M6 migration is applied. Once R-1 is enforced it rejects version 1, which cannot carry a scene class. Unknown versions are rejected, as today.
- The exact-match rule for an existing slug extends to `sceneClass`, `sceneCaption` and the poster. An existing experience that is still unclassified therefore does not match a version 2 bundle, and the run aborts. It is classified through §11.5 first, after which the bundle matches.

**API (additive):**
- `ExperienceDetailDto` and the topic's experience summary gain `sceneClass`, `sceneCaption` and `poster` (URL, alt text, class, credit, licence, source).
- The fields are nullable in the API only so that existing records survive the deployment order in §11.5. A published experience reaches visitors with all of them once that order is complete. A poster that fails R-3 is withheld (R-7).
- The frontend constant is removed in M6, in the frontend release that comes last in §11.5.

**M5 imports before M6:**
- M5 card F5.6 plans image imports, which carry a class under V1.
- Any `VIDEO` or `MODEL_3D` row created before the M6 migration (by M5 ingestion or by hand) has no class, because V1 forbids one. It is classified through §11.5 before the final media check is added.
- Whether M5 should defer video and 3D model imports until M6 is open (Q-I).

### 11.3 Video, 3D model and audio media [Decided O5]

**Visual media:**
- `IMAGE`, `VIDEO` and `MODEL_3D` rows must carry a valid visual class and no `audio_kind`. This resolves Visitor Plan U10 for video.

**Audio:**
- `AUDIO` is a new media type (M7 migration). It must carry a valid `audio_kind` and no visual class:

  | `audio_kind` | Meaning |
  | --- | --- |
  | `RECORDING` | Sound actually recorded by an instrument, for example a microphone on Mars |
  | `SONIFICATION` | Scientific data mapped to sound, with the dataset cited |
  | `COMPOSED` | Designed or composed sound (ambient atmosphere, interface cues). It makes no scientific claim and is credited as **sound design**. It is never presented as a recording from space, because sound does not travel through the near-vacuum of space |

- **Metadata:**
  - `duration_ms` (positive, nullable);
  - file size in `file_size_bytes`;
  - the credit in `creator` and the licence in `license`. `caption` is the visitor-facing description, not the credit;
  - a short text description in `alt_text`;
  - source and retrieval in M5's `source_url` and `retrieved_at`.

  Credits, attribution, licensing and source provenance stay available for every row (O5 condition 4).
- **Credit metadata.** The visible credit is built from `audio_kind`, `creator`, the licence and the source. It is never hand-written into `caption`:

  | `audio_kind` | Credit must name | Example form |
  | --- | --- | --- |
  | `RECORDING` | instrument, mission, source and licence | "Recording · instrument, mission · source · licence" |
  | `SONIFICATION` | the cited dataset, who made the sonification, and the licence | "Sonification of dataset · creator · licence" |
  | `COMPOSED` | the sound designer and the licence | "Sound design · creator · licence" |

  - The schema has no column for instrument, mission or dataset. The longer text alternative that content audio needs (§8, WCAG 1.2.1) has none either. Where these are stored is decided in the M7 audio migration plan (Q-J).
  - A recording or sonification is not published without them.
- **Constraint (M7):**
  - `IMAGE`, `VIDEO` and `MODEL_3D`: `visual_class` is required and `audio_kind` is NULL;
  - `AUDIO`: `visual_class` is NULL and `audio_kind` is required.
- **Behaviour:**
  - no audio request and no `AudioContext` before explicit consent;
  - off on every new visit (O5 conditions 6 and 7; FR-33);
  - recordings and sonifications presented as content play only from their own play control, with a text alternative (§8).
- **Hosting:**
  - no audio or substantial media in Git;
  - M8 S3/CloudFront is the default unless an earlier hosting plan is approved (O5 conditions 5 and 9);
  - M7 builds and tests sound with mocked audio and local, git-ignored files.
- **Formats [Proposed; verify browser support at M7]:**
  - AAC in an MP4 container (`.m4a`) as the baseline;
  - Opus only if measurement shows a worthwhile saving;
  - consistent, quiet loudness, with the master volume starting low.
- **Where audio is referenced [Open, Q-C, M7 planning]:**
  - per-scene ambience could use `experience_media` with role `AMBIENT`;
  - any sound outside the observatory would need a reviewed list, if Q-C allows it.
- **Tests (M7):**
  - zero audio requests and no `AudioContext` before consent;
  - toggle state and its accessible name;
  - recordings and sonifications never autoplay, and each has its play control and text alternative;
  - stop on hidden and on exit;
  - silent after reload;
  - keyboard and screen-reader behaviour;
  - manual listening on real devices.

### 11.4 Compatibility with Release 2 ML artifacts (O5 condition 8)

Blueprint v0.4 §3.3 stores ML files through `media_asset` (`ml_prediction_artifact` kinds `FOLDED_GLOBAL`, `FOLDED_LOCAL`, `SOURCE_IMAGE`, `MASK`, `OVERLAY`, `TELEMETRY_SERIES`).

| Artifact | Effect of the new constraint | Who decides |
| --- | --- | --- |
| `SOURCE_IMAGE` (for example a rover photograph) | An `IMAGE` with a class, normally `OBSERVATION`. No conflict. | M12, M15 |
| `FOLDED_GLOBAL`, `FOLDED_LOCAL`, `MASK`, `OVERLAY` | Images, so they must carry a visual class. The class describes the picture; the separate "Model prediction" label (Visual Guide §14.5) describes that a model produced it. The two are never merged. Which class a mask or overlay takes is not decided here. | M12 data model |
| `TELEMETRY_SERIES` | A data file, not a picture or sound. It fits **none** of `IMAGE`, `VIDEO`, `MODEL_3D` or `AUDIO`, today or after this change. M12 must add its own non-visual media type, and its forward migration extends the check constraint. | M12 data model |

**Result:** the approved constraints do not block Release 2. They make two M12 decisions explicit; nothing from Release 2 moves earlier.

**Other gaps noted, not decided here:**
- Breakdown §3 asks for a file checksum for licensed assets, but `media_asset` has no checksum column. Decide with M5's provider columns.

### 11.5 Classifying existing records and deployment order (O9)

**Status:** [Decided in principle]. The tool and file format are reviewed with the M6 migration plan (O1 condition 7).

**What it covers:** records that existed before the M6 migration and need a value the bundle loader cannot add:
- published experiences without `scene_class`, `scene_caption` or a poster;
- `VIDEO` and `MODEL_3D` rows without a `visual_class`.

It is separate from Flyway (O1 condition 4) and from the bundle loader, which never updates a row.

**Input:** a reviewed, version-controlled classification file. For each record it gives:
- the record's identifier (experience slug, or media `storage_key`);
- the proposed values;
- the reviewer's reasoning, including the R-2 component review for scenes;
- one approval reference for the whole file.

It is small text, never media.

**Rules:**
1. **Dry run by default.** The run prints every intended change and every conflict, and writes nothing. Only `--apply` writes, as with the existing seed loaders.
2. **Fill-only.** A value is written only where the column is NULL. The same value already present is skipped. A *different* non-null value aborts the whole run with nothing written.
3. **Narrow.** It writes only `scene_class`, `scene_caption` and `visual_class`, and adds `POSTER` links. It never changes a title, description, evidence label, publication status or any other media field. It never deletes and never revives a retired record.
4. **Validated.** The automated checks of R-6 run before anything is written. Every record in the file must exist.
5. **All or nothing.** One transaction per run. The report of what was written is kept with the review record.
6. **Complete before tightening.** The run reports every record the audit found that is still unclassified. A constraint migration is not applied while any remain.
7. **No reclassification.** Changing a class that is already set is outside this process and needs its own owner decision.

**Deployment order, per environment:**
1. Audit (§11.2 step 1).
2. Apply the M6 schema migration, with interim checks where the audit requires them. Deploy the backend that returns the new, nullable DTO fields. The current frontend ignores them, so nothing visible changes.
3. Run this process: dry run, owner review, apply. Posters for existing portal experiences are added here.
4. Re-audit. The result must show no published experience without a class, caption or poster, and no visual media row without a class.
5. Apply the constraint migration that adds the final checks.
6. Only then deploy the M6 frontend: portal, removal of the constant, and the missing-class error state (§10).

Where the audit in step 1 finds nothing to classify, steps 3 to 5 are unnecessary and the final checks go into the first migration.

---

## 12. Performance and measurement (VIS-D19, VIS-D20)

**Rules [Existing or Decided]:**
- No WebGL or Three.js on the homepage's initial load. Current figures: main JS 372 KB (117 KB gzip); scene chunk 941 KB (248 KB gzip), loaded only on Enter.
- Render on demand when idle. Pause when hidden or off-screen. Cap the device pixel ratio.
- `WebGLRenderer` (WebGL2) through M6. WebGPU is never assumed. No WebGL means the static fallback.
- Draco, Meshopt or KTX2 only when measured asset sizes justify their decoder cost.
- Large assets stay out of Git. Rich assets wait for an approved hosting decision, otherwise M8. M6 scenes should be procedural where possible, so they need no hosted assets.
- *(Decided 28 December 2026, VIS-C19, §2.7.)* The frontend ships at most 400 KB of images, 450 KB of main script and 1,000 KB of 3D scene, uncompressed. The figures in the first item were measured in December 2026, before the visual implementation.

**Provisional targets, to be measured [Provisional]:**

| Measure | Target to test |
| --- | --- |
| Homepage initial weight and LCP | LCP ≤ 2.5 s on a mid-range phone; hero layers ≤ about 450 KB desktop, 200 KB mobile (Breakdown §3) |
| Bytes before observatory entry | Close to zero beyond the page and its poster |
| First observatory scene download | About 3–5 MB desktop, lower tier on mobile |
| Scene loading time | Recorded per device and connection |
| Rendering | Frame time on low-, mid- and high-tier devices; no universal frame rate promised |
| Idle behaviour | No frames rendered while idle |
| Memory | JS heap and GPU memory after entry, exit and repeated entries (no growth) |
| Mobile | Device matrix (performance doc §4.2) |
| Context loss | Fallback and successful retry |

Headless, software-rendered measurements (including the December 2026 reference study) are not benchmarks.

---

## 13. Decisions taken and questions still open

O1 to O6 were decided on 12 December 2026 (section 2.3), and O7 to O9 in the final review pass the same day.

**Decided since the review pass:**

| ID | Question | Decision |
| --- | --- | --- |
| Q-H | **Dashed outline.** The Homepage Breakdown §3 drew artist's impressions with a dashed outline, while Visual Guide §14.5 reserved dashed outlines for computed results. | **Decided 12 December 2026** (also Visual Guide VG-Q10): dashed outlines are reserved exclusively for computed or model-predicted results, including the Model prediction chip. Artist's impressions use ○ and the written label, never a dashed outline. Applied to §10, R-5, Visual Guide §14.3 and §14.5, and Breakdown §3. Scope clarified by Q-M. |
| Q-M | **Other dashed treatments.** Whether Q-H covers the AI-generated chip (Visual Guide §14.6) and the Speculative evidence label's dashed-circle icon (§14.1). | **Decided 14 December 2026** (also Visual Guide VG-Q11): the AI-generated chip keeps its dashed outline, distinct from the Model prediction chip, with its wording and icon carrying its meaning. The Speculative dashed circle is kept as an icon shape, not a dashed-outline treatment. Q-H applies to visual-class marks and their surrounding classification treatment, not to every dashed style. Visual class, model-prediction status and evidence label stay separate. Applied to §10, R-5 and Visual Guide §14.1, §14.3, §14.5, §14.6. |
| Q-O | **The astronaut inside the observatory** (added 14 December 2026; §19, P19). May the guide appear in L3 at all, and if so, as an HTML or image overlay outside the scene canvas or as a figure rendered inside the scene? Inside the scene the guide is an imagined component, so under R-2 the figure caps the scene class, and a scene that would otherwise be `SCIENTIFIC_VISUALIZATION` could not keep that class. A live 3D astronaut also reverses the deferral of Breakdown §3 option C. Related to Q-A. | **Decided 14 December 2026 (VIS-C5, §2.5):** the astronaut is a recurring travel companion and is allowed inside the observatory as a restrained companion: at the edge of the view, receding when the visitor interacts, never obstructing scientific objects, measurements, labels, annotations, navigation or controls. Presentation is chosen per experience. The composite-rule question that remains is Q-T. |
| Q-P | **Branching timeline concept** (added 14 December 2026; §19.4). Approve or reject the concept as a later What If experience, its scope (which kinds of branch), its scientific framing, its interaction model and its placement. No milestone is proposed. | **Decided 14 December 2026 (VIS-C7, §2.5):** approved as a later What If experience with a main timeline, hypothetical branches, premises, assumptions, comparison and "Return to main path", never presented as observed timelines. It stays in Later. |
| Q-Q | **Branching timeline content model** (added 14 December 2026). The concept needs scenario, branch, assumption and source records that no current table holds. It needs an SRS amendment and a Blueprint amendment before any schema, API or migration work. | **Decided 14 December 2026 (VIS-C8, §2.5):** scientific topic records (Multiverse & Theoretical Physics) and the hypothetical experience record (What If) stay separate. The concrete records still need SRS and Blueprint amendments when the experience is scheduled. |
| Q-R | **Scroll-linked openings beyond the homepage** (added 14 December 2026; §19, P20). Breakdown §8 allows only reveals and hover on Explore and topic pages. Should collection and topic openings carry the hero's two-layer, native-scroll choreography with the astronaut? | **Decided 14 December 2026 (VIS-C6, §2.5):** selected spatial transitions beyond the homepage, with native scrolling, the pull-back kept, and every transition interruptible, reduced-motion aware, Back/Forward safe, keyboard and touch operable and never trapping the visitor. Breakdown §8 amended. The mechanism stays proposed (P20). |
| Q-T | **The companion and the composite rule** (added 14 December 2026; VIS-C5). Does a companion drawn as a separate, separately labelled layer outside the scene canvas leave the scene's class unchanged? | **Decided 15 December 2026 (VIS-C9, §2.6):** yes. A companion outside the scientific visualization does not change its class and carries its own ○ label. Drawn inside the canvas, R-2 applies. The poster never contains it. |

**Still open (none blocks the documentation; each must be settled before the work that needs it):**

| ID | Question | Needed by |
| --- | --- | --- |
| Q-A | **Decorative elements under the composite rule.** Does a generic, decorative starfield or haze count as a visual component under O3? If it does, any scene containing one is at most `ILLUSTRATIVE_VISUALIZATION`. If it does not, the exemption and its limits must be defined. | M6, before classing the black-hole scene |
| Q-B | How the "Hypothetical" qualifier is stored: a flag on experiences and media, or derived from the evidence label. Deriving it would tie the qualifier to the evidence label, two axes the honesty rules keep separate (a claim versus a picture). | M6 migration plan |
| Q-C | **Sound scope.** *(Decided 28 December 2026, VIS-C17, §2.7: every page, off until the visitor turns it on. Kept here as asked.)* Does sound play only inside the observatory, or also on the homepage or as site-wide navigation cues? If beyond the observatory, how those sounds are referenced, and where the toggle appears there (§8, §11.3). | M7 planning |
| Q-D | Which visual class a decorative video takes when it makes no claim about a real object, for example Visitor Plan H6 (a starfield with a dim red star). | When the asset is reviewed |
| Q-E | M12: the class of ML masks and overlays, and a non-visual media type for telemetry series (§11.4). | M12 |
| Q-F | Asset hosting before M8 (Visitor Plan U9). The default remains M8 S3/CloudFront. Posters are required from M6 (O8), so the question also covers where poster images are served before M8. | Before the M6 portal ships, and before substantial assets |
| Q-G | D17 orbital-data research (section 15). | Before any L4 work |
| Q-I | Should M5 defer video and 3D model imports until the M6 migration, or import them classless and classify them through §11.5? | M5 planning |
| Q-J | Where the instrument and mission of a recording, the dataset of a sonification, and the full text alternative for content audio are stored (§11.3). | M7 audio migration plan |
| Q-K | How bundle format version 2 identifies the poster's media row: a reference to an existing `media_asset` row by `storage_key`, or the poster's own media fields for the loader to insert. | M6 migration plan |
| Q-L | Featured Worlds on the homepage has three plates, "one per visual class", written when there were three classes, but there are now four visual classes (Breakdown HB-Q5). Which classes the plates show, or whether the rule is dropped. (This predates this specification.) | With Breakdown HB-Q2, before the M7 homepage build |
| Q-N | **Wormhole prototype placement** (added 14 December 2026). SRS FR-07 lists "a wormhole journey may be a clearly labelled illustrative prototype" under Release 1. Blueprint v0.3 §3 places the "wormhole illustrative prototype" in Release 2, and v0.3 §11 lists "the wormhole and multiverse experiences" as future enhancements with no milestone. No milestone in SRS §12, Blueprint v0.4 §7.1 or §9.2 includes it. **Recommendation:** treat it as a later expansion experience, and correct FR-07 and the v0.3 §3 row through a dated SRS note and a Blueprint v0.4 status entry, because M6 already carries an enlarged estimate (O6) and the Release 2 milestones are fixed to the accounts, providers, ML and AI scope. Alternative: an explicitly optional M6 stretch with its own exit check. Not decided here. **Interim (owner, 14 December 2026):** the wormhole is presented as a Later concept for now; Q-N stays open until the scope, scientific framing and roadmap placement are formally reconciled, and no document's placement text changes. **Decided 19 December 2026** (owner decision B-J4, option A; SRS C22, Blueprint v0.4 D28): Release 2 scope; milestone M18 approved 20 December 2026; its experience type is not approved. | Decided |
| Q-S | **Scope of VIS-C1 outside the observatory** (added 14 December 2026). Breakdown §5.6 shows a "⌘K" search hint, which implies a document-level key listener on the homepage. Is VIS-C1 site-wide (then the shortcut is dropped or scoped to a focused element) or limited to the observatory, as §5.7 states today? | M7 planning, before the index section is built |
| Q-U | **Scheduling the companion and the spatial transitions** (added 14 December 2026; VIS-C5, VIS-C6). Release 1 schedules one astronaut asset, the M7 hero (Breakdown V1; Blueprint v0.3 M7), and spatial choreography on the homepage only. Which further companion appearances and which transitions are built in Release 1, and with what art and implementation budget, are not decided. Any of them added to M6 or M7 lies outside the O6 estimates. | M6 and M7 planning |

**Proposed items (index added 14 December 2026).** The items tagged **[Proposed]** in this document, numbered in the order their tags appear. This matches the owner's review of 14 December 2026, which approved P3, P5, P6 and P9 (VIS-C3). The decisions VIS-C5 to VIS-C8 settle parts of P19, P20 and P25, as the table states. Every other item keeps its status until the owner decides it.

| ID | Item | Section | Status |
| --- | --- | --- | --- |
| P1 | One sky | §4.2 | Proposed |
| P2 | One lighting language | §4.3 | Proposed |
| P3 | Persistent chrome | §4.6 | **Decided VIS-C3** |
| P4 | Space follows meaning | §4.7 | Proposed |
| P5 | HTML twins | §5.3 | **Decided VIS-C3** |
| P6 | Key legend | §6.2 | **Decided VIS-C3** |
| P7 | Camera transitions | §6.4 | Proposed; timings Provisional |
| P8 | Visual effects | §6.5 | Proposed |
| P9 | Honest progress mechanism | §7.1 | **Decided VIS-C3**; timings Provisional |
| P10 | Sound mechanism | §8 | Proposed |
| P11 | Bracketed monospace region labels | §9 | Proposed |
| P12 | Observatory look | §9 | Proposed |
| P13 | Missing-class error state | §10 | Proposed |
| P14 | At most one poster per experience, as a functional unique index | §11.2, R-6 | Proposed |
| P15 | Poster mismatch at read time | §11.2, R-7 | Proposed |
| P16 | The unique poster index in the M6 migration | §11.2, migration step 2 | Proposed |
| P17 | Experience bundle format version 2 | §11.2 | Proposed |
| P18 | Audio formats | §11.3 | Proposed |
| P19 | Astronaut guide | §19.3 | Proposed. The companion role, the surfaces and the observatory behaviour are decided by VIS-C5; the single-rig and art details stay proposed |
| P20 | Scroll-linked destination openings | §19.3 | Proposed. The principle is decided by VIS-C6; the mechanism stays proposed |
| P21 | Selection by pointer, touch and keyboard | §19.3 | Proposed |
| P22 | Motion only from data | §19.3 | Proposed |
| P23 | One observatory shell with scene modules | §19.3 | Proposed |
| P24 | Treatments for extreme and theoretical subjects | §19.3 | Proposed |
| P25 | Branching timeline | §19.3, §19.4 | Proposed. The concept, contents, placement and record separation are decided by VIS-C7 and VIS-C8; the remaining details stay proposed |
| P26 | Layer map | §19.3 | Proposed |

P14 and P16 describe the same index from two places, the rule and the migration step.

**Checks recorded for later (not decisions):**
- **◎ rendering (O2):** check in the chosen fonts and at mobile sizes once they are installed. The frontend currently uses the default system monospace stack; the planned self-hosted families (Inter, Instrument Serif, IBM Plex Mono) are not installed yet. The written label means a missing glyph never removes the meaning.
- **VIS-D16 spike:** results to be documented.

**Known, deliberate difference between current code and these documents (section 18):** the completed F3.6 viewer still labels its sphere "◐ Scientific visualization" from a frontend constant and runs inline. The approved class is `ILLUSTRATIVE_VISUALIZATION`, supplied by the backend, behind a portal. Both are M6 work. F3.6 is not changed now.

---

## 14. Milestone plan and estimates

Estimates are rough guesses for one developer working part-time, as in the SRS §12. They are not commitments. Milestone boundaries are unchanged.

| Milestone | Scope | Estimate |
| --- | --- | --- |
| **VIS-D16 spike** | Development-only route or flag; synthetic scene; no production route, dependency or data. Measures drift feel and cost, honest byte-based loading, and idle rendering, on real GPUs. A short results document. Throwaway. | 3–5 days |
| **M4, M5** | No immersive work. M5 adds the media provenance columns. | Unchanged |
| **M6** | Everything below. | **About 5–7 weeks** (was 3–4; accepted O6, not a commitment) |
| **M7** | Everything below. | **About 4–6 weeks** (was 2–3; accepted O6, not a commitment) |
| **M8** | S3/CloudFront for media, models and audio; real-device and field measurement. | Unchanged |
| **Release 2** | M10 orbital data. **L4 only after the K7 sequence.** | — |

**M6 scope:**
- classification migration (including the `visual_class` rename), DTOs and seed bundle version 2, after the final schema and migration plan are reviewed (O1 condition 7);
- classification of existing records and posters for existing portal experiences, through §11.5, in its deployment order;
- removal of the frontend constant;
- portal with scene-derived poster and silent Enter;
- full-bleed observatory with URL state, Back, refresh and focus return;
- persistent chrome;
- honest loader;
- render on demand, pause and quality tiers;
- cursor drift;
- key legend;
- annotations, leader lines and index;
- black-hole visualization;
- device matrix and §12 measurements.

**M7 scope:**
- homepage plate with two-layer parallax;
- native-scroll choreography and the pull-back;
- astronaut hero and GSAP intro;
- Pause motion;
- View Transitions;
- **sound:** audio data model (after O5), consent flow, Web Audio, toggle, visibility handling, credits, the tests in §11.3, and licensing review of each sound;
- About/Sources with media and audio credits;
- accessibility and performance pass.

The M6 increase comes from the portal and full-bleed shell, the classification migration and the annotation index. The M7 increase is mainly audio implementation and testing (about 1.5–2 weeks), plus the original estimate's underestimate of the full choreography and pull-back.

---

## 15. Orbital-element data (VIS-D17, K7) [Open]

No source is chosen. Known from the documents:
- **Solar System bodies:** JPL Horizons, optionally the JPL Small-Body Database, in M10 (Release 2, Blueprint v0.3 §20 and v0.4 §7.1). M10 is "only when a feature needs orbits".
- **Exoplanets:** the M5 NASA Exoplanet Archive provides orbital columns (for example period and semi-major axis), verified at paper level as in the TRAPPIST-1e documents.

The research proposal must cover, for each candidate source:
- its authority;
- the orbital parameters available;
- epoch and time standard (time scale and reference frame);
- update frequency;
- licence and terms;
- provenance and uncertainty;
- staging, review and append-only storage with epoch;
- disclosure of simplifications.

**K7 sequence:** Release 1 complete → orbital-data integration (Release 2) → approved data model → provenance, epoch, time and uncertainty handling → Blueprint amendment for L4 → approval → implementation.

---

## 16. Reference study summary (12 December 2026)

Headless Chrome with a software GPU; figures are relative only.

| Reference | Adopted (interaction pattern or inspiration) | Rejected |
| --- | --- | --- |
| bricelab.dev | HTML index as the real navigation; leader line from a 3D object to an HTML label; bracketed monospace region labels | Hold-only entry; continuous idle rendering; decorative cursor readout and clock |
| Codevember 2026 #12 | A visible key for every action; Pause; a precise, drawn visualization register | — |
| Cyber Ocean | Silent-or-sound entry choice; nothing renders before entry; on-screen media credits | Decorative telemetry; WebGPU-first scene that showed nothing here |
| Continuance | Content panels in 3D space (inspiration only) | About 16 MB payload; decorative loading text; document-wide input capture |
| ETH Zurich Space | Cinematic pre-rendered imagery without WebGL (supports V1/V4) | Scroll-replacing library |
| Mango Media | Portal card with one Enter button; 3D loaded only on request | Always-on WebGL; layout growth after load; rainbow gradients |
| Cyera | Not studied: browser reported unsupported | — |
| Solar Journey, Overworld Audio | Not seen: media not attached | — |

---

## 17. Document amendments (written 12 to 15 December 2026, committed 20 December 2026; owner review pending)

*(Note, 20 December 2026.)* The amendments below were committed on 20 December 2026, reconciled with the decisions recorded after they were written (16 to 20 December 2026). The Blueprint's Q18 and Q19 named here are its Q19 and Q20. In `CLAUDE.md`, the source-of-truth entry and the fourth class are applied; the audio kind is not yet in its scientific honesty list.

No document was renumbered or renamed. Every amendment is dated in place.

| Document | v0.2 round (K1 to K7) | v0.3 round (O1 to O6) |
| --- | --- | --- |
| SRS v2.0 | FR-07 clarification (L4); FR-33 Sound; NFR audio and pause; §12 M6 and M7 content | FR-08 and the section 6 data model made normative (four classes, scene class, audio); the honesty-axes bullet extended; decision C21; traceability updated |
| Technical Blueprint v0.4 | §1 status rows; new §9 Amendment A1; Q18, Q19; consistency rows | §9.3 made normative with the O1 and O5 conditions; v0.3 §19 checklist and card F5.6 image-kind wording superseded; M6 black-hole label wording superseded; Q18, Q19 marked decided; D27; §1 and §8.6 rows |
| Visual Guide v2.0 | §5, §6, §7, §10, §15, §16; pending note §14.3 | §14.3 normative (four marks, qualifier); new §14.8 audio kind; §14 intro; §14.7 rows; §9 image-label list; §16 VG-Q8, VG-Q9 decided |
| Homepage Breakdown v0.2 | §2, §5.1, §5.5, §6, §8, §10; pending note §3 | §3 class table and rules normative, including the exoplanet rule (O4); §5.5 poster tag follows the scene class; §5.7 closing band four columns; §8 scene tag; §10 Blueprint-impact bullet |
| UI_UX_REFERENCE.md | Portal (K4) | — |
| TRAPPIST-1e Visitor Plan | U10 investigated | U10 decided |
| Performance doc | §4.2 additions; §12 rows | — |
| CLAUDE.md | — | This specification added to the source-of-truth list; the precedence rules for the two Blueprints kept; the scientific honesty list includes the fourth class and the audio kind |

**Final review pass (12 December 2026, O7 to O9):**

| Document | Corrections |
| --- | --- |
| This specification | O7 to O9 recorded (§2.3). The starfield note is neutral (§4). Sound scope, the toggle on every surface where sound can play, and rules for recordings and sonifications (§8). The missing-class error state and its scope (§10). §11.1 gains the poster role and loader findings. The `visual_class` rename, R-2 worded as a ceiling, the required poster (R-3), R-6 split into automated validation and human review, and poster mismatch handling (R-7). The migration order, bundle version 2, the nullable API fields and M5 import timing (§11.2). Audio credit metadata and the M7 constraint (§11.3). New §11.5: classifying existing records, and the deployment order. Q-A, Q-B and Q-D reworded neutrally; Q-C widened; Q-H to Q-L added (§13). Then Q-H decided (§10, R-5, §13) and Q-M added; Q-M decided on 14 December 2026 (§10, R-5, §13). The development-demo path removed (§18) |
| SRS v2.0 | Amendment summary; FR-08 (visual class, required poster, reviewed classification of existing records); FR-33 (sound scope, toggle wherever sound plays, content audio, credits); FR-08 note; MediaAsset and Experience rows; §6.1 honesty axes; NFR accessibility (WCAG 1.2.1); C21 |
| Technical Blueprint v0.4 | §1 change-log paragraph and v0.3 status rows 2, 4, 6 and 8; D27; Q18 and Q19; §8.6 rows; §9.1 GSAP and sound; §9.2 M6 row; §9.3 rewritten for O7 to O9; new §9.6 recording four superseded v0.3 passages (G3, Draco/Meshopt, the ER `image_kind`, GSAP scope). Blueprint v0.3 is unchanged |
| Visual Guide v2.0 | Amendment note; §7 sound; §14.3 renamed "Visual class", composite ceiling, required poster, error states; §14.7; §14.8 credits and content audio; §15 sound check; VG-Q8 wording; VG-Q10 added, then decided (Q-H: §14.3, §14.5); VG-Q11 added, then decided (Q-M: §14.1, §14.3, §14.5, §14.6) |
| Homepage Breakdown v0.2 | Amendment note; §3 definition, composite rule, poster, `visual_class`, no dashed outline for artist's impressions (Q-H); §5.5 poster; §5.7; §9 homepage sound; HB-Q5 added; §10 Blueprint impact |
| TRAPPIST-1e Visitor Plan, UI_UX_REFERENCE.md, CLAUDE.md | `visual_class` and "visual class" wording where they describe the future model; four classes on `MediaDto` |

**Review decisions and proposed direction (14 December 2026, VIS-C1 to VIS-C4):**

| Document | Changes |
| --- | --- |
| This specification | Status line and version row; §2 decision-ID note; new §2.4 (VIS-C1 to VIS-C4, with Q-H and Q-M recorded); §4.6 P3, §5.3 P5, §6.2 P6 and §7.1 P9 marked decided; §5.7 listener wording (VIS-C1); §7.2 no asset before Enter (VIS-C2); §13 new open questions Q-N to Q-S and the index of proposed items; new §19 (proposed, not approved) |
| SRS v2.0 | Amendment note; open-question note under FR-07 (no requirement changed); C21 records Q-H, Q-M and VIS-C1 to VIS-C4 |
| Technical Blueprint v0.4 | §1 update note; D27 records Q-H, Q-M and VIS-C1 to VIS-C4; §8.6 rows for the wormhole placement (open) and the review decisions; §9.1 listener wording, loading before Enter, persistent chrome, HTML twins, key legend and honest loading. Blueprint v0.3 is unchanged |
| Performance doc | §4.2: the asset-loading bullet no longer allows loading as the viewer approaches the viewport (VIS-C2); additions for VIS-C1 and VIS-C2 |
| Visual Guide v2.0 | Amendment note; §6 observatory chrome, twins, legend and progress (VIS-C3); §7 loading clarification (VIS-C2); §15 acceptance check |
| TRAPPIST-1e Visitor Plan | §6 loading sentence aligned with VIS-C2 |

Homepage Breakdown, UI_UX_REFERENCE.md and CLAUDE.md are unchanged in this round.

**Owner decisions on the cosmic direction (14 December 2026, VIS-C5 to VIS-C8):**

| Document | Changes |
| --- | --- |
| This specification | Status line, version row and decision-ID note; new §2.5 (VIS-C5 to VIS-C8); §6.3 transitions beyond the homepage; §13 Q-O, Q-P, Q-Q and Q-R moved to the decided table, Q-N interim note, new Q-T and Q-U, proposed-items index split per item; §19 status, P19, P20, P23, P25, P26, §19.4, §19.5 and §19.6 aligned with the decisions |
| SRS v2.0 | Amendment note; C21 records VIS-C5 to VIS-C8. No requirement, ID or release changed |
| Technical Blueprint v0.4 | §1 update note; D27 records VIS-C5 to VIS-C8; §8.6 rows; §9.1 companion and spatial-transition notes. No milestone changed. Blueprint v0.3 is unchanged |
| Visual Guide v2.0 | Amendment note; §5 companion and spatial transitions on Explore and topic pages; §6 companion in the observatory; §7 spatial transitions |
| Homepage Breakdown v0.2 | Amendment note; §8 motion row (selected spatial transitions) and the companion rule |
| Performance doc | §4.2 additions: companion assets and spatial transitions under VIS-C2 |

UI_UX_REFERENCE.md, the TRAPPIST-1e Visitor Plan and CLAUDE.md are unchanged in this round. The Visitor Plan's image-prompt rule (no astronaut in generated imagery unless a separate asset is approved) is consistent: the companion is its own asset.

**Owner decisions VIS-C9 to VIS-C11 and review corrections (15 December 2026):**

| Document | Changes |
| --- | --- |
| This specification | Status line and version row; new §2.6; §13 Q-T moved to the decided table; §9 P12 chrome wording (VIS-C3) |
| SRS v2.0 | Amendment note; C21 records VIS-C9 to VIS-C11. No requirement, ID or release changed |
| Technical Blueprint v0.4 | §1 update note; D27; §8.6 rows; §9.6 rows for v0.3's "image kind" and "image-kind label" |
| Visual Guide v2.0 | Amendment note; §6 companion class (Q-T), black-hole direction and persistent-chrome wording; V5 note |
| Homepage Breakdown v0.2 | Amendment note (M4 skeleton, M7 cinematic homepage); §8 Experiences row chrome wording |
| TRAPPIST-1e Visitor Plan | Dated note on C1; "image class" wording where it describes the visual-class model; §6 classification wording |
| `EXOVERSE_STATUS_AND_DECISIONS.md` | New: the single project status and consolidated open-decision log |

Blueprint v0.3, UI_UX_REFERENCE.md and CLAUDE.md are unchanged in this round.

## 18. Current F3.6 functionality versus future M6 and M7 work

| Area | Today (F3.6, merged) | Future |
| --- | --- | --- |
| Placement | Inline "Launch" viewer inside the topic page, in a 16:9 frame | M6: portal (poster, title, class, Enter observatory) opening a full-bleed observatory with URL state |
| Classification | Frontend constant "◐ Scientific visualization" plus a disclaimer caption | M6: `ILLUSTRATIVE_VISUALIZATION` and the caption, both from the backend (`scene_class`, `scene_caption`) |
| Camera | Orbit controls: drag, zoom, reset, keyboard | M6: plus cursor drift, key legend, render on demand |
| Loading | Lazy chunk on Launch; static fallback; context-loss retry | M6: honest byte-based progress; quality tiers |
| Sound | None | M7: opt-in sound (FR-33) |
| Data model | V1 schema (`image_class`, three-value enum, class only on images) | M6: the reviewed classification migration with the `visual_class` rename, and the §11.5 process for existing records. M7: the audio migration (§11) |

Development-only demos and spikes are not part of this specification and are unchanged by it.

---

## 19. Cosmic exploration direction [Proposed, 14 December 2026]

**Status:** every item in this section is **[Proposed]** or **[Open]**, except what the owner decided on 14 December 2026 (VIS-C5 to VIS-C8, §2.5). Where a passage below conflicts with those decisions, §2.5 governs.
- **Unchanged:** decided rules (two animated layers, native scrolling, lazy loading, reduced motion, no always-running canvas, the honesty rules), milestone boundaries and release scope.
- **Not authorized:** no requirement, schema, API, dependency or milestone changes until the owner approves an item. The decisions VIS-C5 to VIS-C8 do not authorize them either.
- **Illustration:** the concept canvas "Exoverse concept mockup" shows this direction. It is a visual concept, not an approved design.

**Intent.** Exoverse should feel like travelling through one connected universe with a recurring astronaut guide. The visitor discovers established knowledge and can also explore clearly labelled theoretical and speculative ideas. The direction extends §1 and §4. It does not replace them.

### 19.1 The universe Exoverse covers [Existing scope]

The seven main collections are those of SRS §4. Each is a destination with its own imagery inside the one token system (Visual Guide §3).

| Collection | Covers (examples) | Release 1 interactive experience | Later concepts (SRS §12 Expansion) |
| --- | --- | --- | --- |
| Exoplanets & Search for Life | Exoplanets, potentially habitable worlds, planetary systems, atmospheric research, the search for life | Planet viewer (M6) | — |
| Black Holes & Extreme Objects | Stellar-mass and supermassive black holes, event horizons, accretion disks, neutron stars, pulsars | Black-hole visualization (M6) | — |
| Stars & Galaxies | Stellar evolution, binary systems, galaxies and their structure, nebulae, supernovae | None | — |
| Cosmic Mysteries | Dark matter, dark energy, the Fermi paradox, unexplained observations, open questions in cosmology | None | — |
| Multiverse & Theoretical Physics | Multiverse models, parallel-universe ideas, spacetime, wormholes, branching (§19.4) | None. The wormhole prototype's placement was open (Q-N) until 19 December 2026; it is Release 2, milestone M18 | Multiverse visualizations; What If, including the branching timeline (proposed, §19.4) |
| Future Spacecraft & Space Travel | Spacecraft, propulsion concepts, interstellar travel | None | Spacecraft Vault, Asterion concept, propulsion lab |
| Universe & Origins | Observable universe, Big Bang cosmology, expansion, large-scale structure, the early universe | None | — |

Nebulae, supernovae and neutron stars are placed provisionally; their taxonomy is SRS Q10. Topics in every collection exist in Release 1 as atlas pages (L0) through the content track. Only the planet viewer and the black-hole visualization are Release 1 experiences.

### 19.2 Requirements already covered, and the gaps

| Requirement | Already covered by | Gap | Proposal |
| --- | --- | --- | --- |
| 1. Astronaut as a recurring guide | V1 (layered offline hero); Visual Guide §1; Breakdown §3, §5.1; VIS-C5 (14 December 2026) | Role and surfaces decided by VIS-C5; art and scheduling not (Q-T, Q-U) | P19 |
| 2. First-person exploration | K4 portal growth (§4.1); camera drift (§6.1); camera transitions (P7); L4 gated by K7 | None beyond P19 and P20. No continuous travel between destinations in Release 1 (K7) | — |
| 3. Scroll-driven spatial movement | VIS-D12, VIS-D18; V4 pull-back; Breakdown §5.1, §5.4, §6 | Selected spatial transitions beyond the homepage decided by VIS-C6 (Breakdown §8 amended); the mechanism is not | P20 |
| 4. Pointer and touch response | K3 drift; §5.4 scroll ownership; §6.6 behaviour matrix; P5, P6 | How selection looks; hover must not relight a scene | P21 |
| 5. Living planets and objects | §10.2 and §10.3; Visitor Plan H1, H5, T5; §6.5 | Where illustrative motion is allowed | P22 |
| 6. Shared 3D scene and camera architecture | Blueprint v0.3 §8 (`ExperienceCanvas`, pure scenes); v0.4 §9.1; §12 | How later scenes share one shell without a second viewer | P23 |
| 7. Black-hole, wormhole and multiverse treatments | O4; Visual Guide §6 (state theoretical or hypothetical), §10; SRS §2.2 | One table of treatments, classes and labels | P24 |
| 8. Parallel-universe exploration | SRS §4 collections; the shared Topic model; FR-04 labels | None beyond P24: they are topics with honest labels | P24 |
| 9. Branching timeline | VIS-C7, VIS-C8 (14 December 2026) | The content model and the proposed details | P25 |
| 10. Relationship to the five layers | §3 | Where each new element sits | P26 |

### 19.3 Proposals

**P19. One astronaut guide across the layers [Proposed; role, surfaces and observatory behaviour Decided VIS-C5, 14 December 2026].**
- **One character.** One licensed rig and suit, one material and lighting set-up (P2), one animation style, rendered offline as in V1. Each appearance is a separate render from the same master scene, posed for its destination. The same image is never repeated from page to page.
- **Roles by destination:**
  - the guide introduces the universe (homepage hero, as decided);
  - travels toward the next destination (scroll transition plates);
  - observes the selected world (topic opening plate, back or three-quarter view);
  - gives scale and distance (black-hole plate: small and far off, captioned "not to scale");
  - leads the transition (wormhole and timeline concept plates).
- **Where:** L1 plates and L2 portal transition frames, and inside L3 as a restrained companion (VIS-C5): at the edge of the view, receding when the visitor interacts. Never a reason to show a scene before Enter. L0 pages never depend on the guide.
- **Animation budget:** the guide is one of the two animated layers (VIS-D12). When it moves, at most one other layer moves.
- **Never in the way:** a safe zone keeps the guide clear of navigation, controls, labels, leader lines and body text. The headline overlap rule of Breakdown §5.1 is kept. Where a viewport cannot keep it clear, it is hidden or reduced.
- **Honesty:**
  - a plate that contains the guide is a composite with an imagined element, so its class is at most ○ ARTIST'S IMPRESSION (R-2; Breakdown §3);
  - the plate's tag stays visible, and the guide's decorative instances are hidden from screen readers.
- **Presentation (VIS-C5):** chosen per experience. Outside L3, pre-rendered images only (VIS-C2). Inside L3, an image layer, skeletal animation or reusable 3D animation, loaded after Enter. A continuously animated 3D astronaut is not required, and Breakdown §3 option C stays deferred for the hero. A figure rendered inside the scene canvas caps the scene class under R-2 (Q-T).
- **Assets:** masters and renders stay out of Git (VIS-D19), with licences recorded as in Breakdown §3. **Effect on scope:** extra art production outside the O6 estimate; which appearances are built, and when, is Q-U.

**P20. Scroll-linked destination openings [Proposed mechanism; principle Decided VIS-C6, 14 December 2026].**
- Collection and topic openings may use the hero's mechanism: native scroll, at most two animated layers (the astronaut and one body group), and no pin.
- The pull-back stays the only pinned, scrubbed sequence (Breakdown §5.4, V4).
- On the homepage, "travel" is pre-rendered. There is no continuous 3D travel between destinations (K7).
- Reduced motion and Pause motion give static layers. Keyboard scrolling, Back, Forward and URL state are unaffected because scrolling stays native.

**P21. Selection by pointer, touch and keyboard [Proposed].**
- **Hover or focus:** the leader line and label appear, and the HTML index entry is highlighted.
- **Select** (click, Enter or tap):
  - sets the URL state (§5.1);
  - shows the selected state in the scene and in the index;
  - may start a camera transition (P7).
- **No hover-driven relighting** of a scene. The highlight is drawn in HTML, which keeps P2 and §6.5.
- **Touch:** tap equals select, and nothing is hover-only. Drag acts on the scene only after Enter, and atlas pages keep their scroll (§5.4).
- **Every meaningful interactive object has:**
  - an HTML twin (P5);
  - keyboard operation;
  - a visible selected state;
  - a readable explanation;
  - source or evidence information where it applies.

**P22. Motion only from data [Proposed].**
- **Self-rotation:** only from a stored rotation period with its source and uncertainty, with the time scaling stated on screen. Unresolved worlds do not spin (§10.2); the visitor may orbit the camera.
- **Orbital motion:** only from stored elements with their epoch (§10.3, VIS-D17). Otherwise a still diagram.
- **Atmosphere, clouds and aurorae:** only where established and sourced (§6.5).
- **Illustrative motion** (accretion-disk flow, a wormhole passage, pulses along a timeline): only in a scene classed ◎ or ○ whose caption says the motion is illustrative.
- **Light:** one gentle exposure change on entry (§6.5).

**P23. One observatory shell with scene modules [Proposed].**
- **One shell.** A single lazy-loaded shell grows out of the F3.6 `ExperienceCanvas` in M6. It is not a second viewer. It holds:
  - the canvas and camera rig, with transitions (P7);
  - render on demand, and the visibility pause (VIS-C1);
  - quality tiers;
  - the honest loader (P9);
  - persistent chrome (P3), the HTML twin index (P5) and the key legend (P6);
  - in M7, sound.
- **Scene modules.** Each scene is a module with one contract:
  - configuration from the API (§5.6);
  - the list of selectable objects for the HTML index;
  - an opening camera position, from which its poster is rendered (§4.4);
  - its own lazy chunk and asset list.
- **Which modules, when:** planet and black-hole modules in M6. Any later module only with its own approval.
- **One canvas at a time,** and only in L3. There is no canvas on L0 or L1 pages, no canvas shared across routes and no always-running loop.
- **The companion** (VIS-C5) is drawn as a layer outside the canvas unless Q-T is decided otherwise. Whether the shell carries a companion layer in Release 1 is Q-U; nothing is scheduled.
- **Confirmation:** in the M6 plan, against Blueprint v0.3 §8 and v0.4 §9.1. No new dependency.

**P24. Treatments for extreme and theoretical subjects [Proposed].** Classes come from the backend and evidence labels from editorial review. The values below are expectations, not assignments.

| Subject | Treatment | Expected scene or image class | Expected evidence label |
| --- | --- | --- | --- |
| Black hole | An accretion disk and a lensing approximation: a stylized visualization (Blueprint v0.3 §2). A measurement appears only if stored with source and uncertainty. Scale is shown only from stored values; the guide appears only in plates captioned "not to scale" | Assigned only after its basis is documented (O4) | From the topic |
| Wormhole | An illustrative passage or tunnel. Pages explain that wormholes appear as solutions of general relativity, that none has been observed, and that travel through one is speculative. Never an operational simulation (SRS §2.2) | ◎ or ○, with "Hypothetical" | Theoretical for the idea; Speculative for travel |
| Multiverse and parallel universes | Diagrams of the ideas, never images of "other universes". Each page states what is known, what is unknown and what is under investigation | ◎, with "Hypothetical" | Typically Theoretical or Speculative; never Observed or Established |
| Branching timeline | §19.4 | ◎, with "Hypothetical" | Speculative for the experience; per branch from review |

**P25. Branching timeline [concept, contents, placement and record separation Decided VIS-C7 and VIS-C8, 14 December 2026; remaining details Proposed].** A later What If experience, detailed in §19.4.

**P26. Layer map [Proposed].**

| Element | L0 Atlas | L1 Plate | L2 Portal | L3 Observatory | L4 Journey |
| --- | --- | --- | --- | --- | --- |
| Seven collections and their topics | Pages, search, index | Collection and topic openings (P20) | — | — | — |
| Astronaut companion | Not required | Yes (VIS-C5) | Beside the poster and in transition frames, never inside the poster | Restrained companion at the edge of the view (VIS-C5; Q-T) | — |
| Planet viewer, black hole (M6) | Topic pages | Opening plates | Poster and Enter | Scene modules (P23) | — |
| Wormhole (Release 2, M18, decided 19 and 20 December 2026; Q-N closed), multiverse visualizations, branching timeline (Later, VIS-C7) | Topic pages when written | Plates | Only once scheduled | Later scene modules | — |
| Continuous travel between destinations | — | — | — | — | Only after the K7 sequence |

### 19.4 Branching timeline: the five questions [answers 1, 2 and 5 Decided VIS-C7 and VIS-C8; details Proposed]

1. **Where it belongs: both collections, in two forms.**
   - The science (quantum branching as in the many-worlds interpretation, and multiverse models) is a set of topics in **Multiverse & Theoretical Physics**.
   - The interactive scenario explorer is a **What If** experience (SRS §4, "What If scenarios"; SRS §12, Expansion).
   - The experience links to those topics as related topics.
2. **Topic, experience or both: both, as separate records.**
   - The topics carry the claims, sources and labels.
   - The experience never states a claim that its topics do not support.
   - It keeps two kinds of branch apart:
     - **interpretation branches,** from a physical theory or interpretation;
     - **counterfactual scenarios,** "what if" thought experiments built on stated assumptions.
   - Neither is presented as an observed alternate history or as literal travel between universes.
3. **Evidence and visual class:**
   - **Scene class:** ◎ `ILLUSTRATIVE_VISUALIZATION` with "Hypothetical", because it is a diagram of ideas. Under R-2, a node that shows an imagined world drops the scene to ○.
   - **Evidence label:** the experience is expected to be Speculative. Each branch carries its own label from review: stages of the observed cosmic history may be Established, interpretation branches are typically Theoretical, and counterfactual outcomes are Speculative.
   - **Numbers:** none on a branch unless stored with a value kind and source. There are no branch "measurements".
4. **Interaction model:**
   - **The structure:** a main path through space, with branching nodes that are HTML twins (P5).
   - **Selecting a branch:** the camera eases along it (P7), and a panel shows its premise, assumptions, basis, sources and labels.
   - **Comparing:** two branches side by side in HTML.
   - **Returning:** "Return to main path", Back (URL state) and Esc to close.
   - **The guide:** the companion marks the selected point (VIS-C5).
   - **Layers:** it is one L3 scene for one destination. Moving between nodes is camera movement inside that scene, not L4 Journey, so K7 does not apply. Reduced motion gives cuts or crossfades (§6.4).
5. **Milestone placement:** later expansion (What If and multiverse visualizations), with no milestone. It is not in Release 1 or Release 2. No new milestone or date is proposed.

**Decided on 14 December 2026:**
- Q-P (VIS-C7): the concept, its contents, its framing and its Later placement.
- Q-Q (VIS-C8): scientific topic records and the hypothetical experience record stay separate.

**Still needed before any build:** the concrete content model, through an SRS amendment and a Blueprint amendment, before any schema, API or migration work; and the proposed details above (kinds of branch, per-branch labels, camera behaviour).

### 19.5 Milestone alignment

| Release | Experiences and work | Notes |
| --- | --- | --- |
| Release 1 (M0 to M8) | Atlas with the seven collections; search; topic pages; reviewed NASA data (M5); planet viewer and black-hole visualization in the portal and observatory shell (M6); homepage choreography, astronaut hero, pull-back and opt-in sound (M7); launch (M8) | VIS-C5 and VIS-C6 schedule nothing. Any further companion appearance or transition added to M6 or M7 adds art and choreography work without moving a boundary (Q-U) |
| Release 2 (M9 to M18) | Accounts, extended providers (M10, whose JPL integration does not authorize L4), the assistant and the three Labs: Exoplanet Finder (M12, v2 in M14), Mars Terrain Lab (M15), Mission Control (M16) | No multiverse or branching experience. *(Amended 20 December 2026: the wormhole illustrative prototype is Release 2, milestone M18, decided 19 and 20 December 2026; when written, this row had no wormhole experience.)* A full multiverse simulator and an operational wormhole simulation remain later concept experiences (SRS §11) |
| Later expansion | Spacecraft Vault, Asterion concept, propulsion lab, What If (including the branching timeline, VIS-C7), multiverse visualizations, the full multiverse simulator; L4 Journey after the K7 sequence | The wormhole was presented here for now, at the owner's direction, while its formal placement was open (Q-N); it is now Release 2, milestone M18 (19 and 20 December 2026) |

### 19.6 What needs the owner's decision

- P19 to P26 (this section), except the parts settled by VIS-C5 to VIS-C8.
- Decided on 14 December 2026: Q-O (VIS-C5), Q-R (VIS-C6), Q-P (VIS-C7) and Q-Q (VIS-C8).
- Still open: Q-N (wormhole placement), Q-S (scope of VIS-C1), Q-T (the companion and the composite rule) and Q-U (scheduling). *(Note, 20 December 2026: Q-T was decided on 15 December 2026, VIS-C9, and Q-N on 19 December 2026, owner decision B-J4 and milestone M18.)*
- The open items listed in §13, which this section does not change.
