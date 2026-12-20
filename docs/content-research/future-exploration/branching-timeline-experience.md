# Experience Proposal: Branching Timeline Explorer (PROPOSED)

**Status:** PROPOSED experience concept. Created 2026-12-16; **rewritten 2026-12-16 in the final owner review** so that it follows decisions the owner had already taken. **This is not permission to implement.** No code, dependency, experience type, schema, record or seed data is created.

**What the owner has already decided** (Visual and Interaction Specification v0.3, §2.5; that document's changes are held in the preserved stash `stash@{0}` and are not yet committed):
- **VIS-C7:** the branching timeline is a **later What If experience**. It contains:
  - a main timeline;
  - alternative hypothetical branches;
  - the premise of each branch;
  - the assumptions behind each scenario;
  - a comparison between branches;
  - a "Return to main path" interaction.

  Established science and hypothetical scenarios are clearly distinguished, and hypothetical branches are never presented as observed timelines. Placement: Later (SRS §12, Expansion).
- **VIS-C8:** **science and scenario are separate records.** The science lives in topic records in Multiverse & Theoretical Physics. The interactive experience is a What If record. The concrete scenario, branch and assumption records are not designed, and need an SRS amendment, a Blueprint amendment and the reviewed schema process when the experience is scheduled.
- **VIS-C5:** the astronaut companion may appear in the branching-timeline experience, as a restrained companion that never obstructs the science.

**What changed from the earlier draft.** The earlier draft was a seven-scene lesson that sorted four ideas, fiction among them. It did not follow VIS-C7: it had no main timeline, no per-branch premise or assumptions, no comparison and no "Return to main path". It also made fiction a branch. This version keeps the earlier draft's labelling, honesty and accessibility rules, and restructures the experience around the owner's model.

**Topics it draws on:** the hub, Branching Timelines & Alternate Realities, and its two children *(19 December 2026: three separate ordinary topics, not a hub and children, because the schema has no parent topic and the collection page is the hub; Branching is labelled THEORETICAL after its rescope. See [branching-timelines.md Part B §1a](branching-timelines.md#1a-h3-as-clarified-on-19-december-2026-structure-and-label-assessment). This experience's own label is a separate decision, H18b-T)*, Many-Worlds Interpretation and Cosmological Multiverse ([branching-timelines.md](branching-timelines.md)); the batch-1 Big Bang page for the main path; and the proposed `time-dilation` topic. **The experience never states a claim that these topics do not support** (spec §19.4).

---

## 1. Purpose

**Let a visitor follow the history of our universe, open the branches that real ideas propose, see what each branch assumes and how sure science is, and come back to the one history we know.**

### Success looks like

A visitor can answer four questions afterwards:

1. "Is the *Loki* kind of timeline real?" No: it is fiction. Science has different ideas.
2. "Which branching ideas come from real physics?" Many-Worlds, an interpretation that has not been tested, and bubble universes, a hypothesis searched for once with no clear sign.
3. "Could I travel to another branch?" No known way. No physics supports it.
4. "Is there any branch I could really come back from?" Yes: the twin journey. Two clocks split and meet again, and that is measured physics.

---

## 2. Constraints this proposal respects

| Source | Constraint | How the proposal meets it |
|---|---|---|
| VIS-C7 | Main timeline, branches, premise, assumptions, comparison, "Return to main path"; science and hypothesis clearly distinguished | §4 follows that structure exactly |
| VIS-C8 | Science and scenario are separate records | The experience only *uses* topic claims. Its branch content (premise, assumptions) is the scenario record VIS-C8 leaves undesigned |
| Spec §19.4 (proposed) | Two kinds of branch: interpretation branches and counterfactual scenarios. Scene class ◎ ILLUSTRATIVE with "Hypothetical"; experience label expected Speculative; no numbers on a branch unless stored with a value kind and source | Adopted (§4.2, §5) |
| Spec §3 (atlas invariant) | Every fact in an experience is also on an ordinary page | Every node and branch text comes from the hub, its children, Big Bang or `time-dilation` |
| Visual Guide §6, §10 | Multiverse scenes visibly hypothetical; parallel universes never presented as established | A persistent status line; a label on every branch |
| SRS §2.2 | No operational inter-universe vehicle | There is no "travel to another branch" action. The attempt is **blocked**, with the reason |
| SRS FR-04 | The evidence label is shown on every view | On every node, branch and fallback |
| Experience bundle rules | One evidence label per experience; `experienceType` from the approved vocabulary (`PLANET_VIEWER` only); each topic at most one PUBLISHED experience | A **conceptual** type name only (§7). The experience label is SPECULATIVE (§5) |
| Q-H, Q-M | No dashed outline on any visual-class mark or its classification treatment | Line styles carry the *kind of idea*, never the visual class; class marks are solid |
| VIS-C5, VIS-C9, VIS-D12 | Companion restrained; outside the canvas it leaves the class unchanged; at most two animated layers | §6.3 |

---

## 3. The structure

```
 Fiction framing card (not a branch)
        │
 MAIN PATH (our universe's history, from published topics)
 ──●───────────────●────────────────────●─────────────────────●──▶
   First instant?   Hot, dense, and      Afterglow released     Today: still expanding;
   (inflation:      expanding ever since (about 380,000 years)  the afterglow still
    Hypothesis)     (Established)        (Established)          reaches us (Observed)
   │                                                            │
   ├─ Branch B: bubble universes            Branch A: Many-Worlds split at any
   │  (hypothesis branch)                   quantum event (interpretation branch)
   │                                                            │
   │                                        Branch C: the twin journey leaves
   │                                        "Today" and REJOINS the main path
   │                                        (counterfactual scenario on
   │                                         established physics)
```

- **Main path:** four nodes, each a sourced claim from the batch-1 Big Bang page:
  - inflation as a possible first instant (Hypothesis, as that page labels it);
  - a hot, dense early universe that has been expanding ever since (Established);
  - the afterglow released at about 380,000 years;
  - today, with the afterglow's measured temperature.

  Nothing is added that the page does not source (for example, the first stars and galaxies are not on it).
- **Branches:** the three below. **No other branch is proposed** until its premise and assumptions are researched and sourced.
- **Fiction:** an entry card only, never a branch.

---

## 4. The visitor journey

The visitor moves with **Next**, by selecting a node, or by keyboard. There is no scroll hijacking.

### 4.1 Steps

| # | Step | What happens | Label shown |
|---|---|---|---|
| 0 | **Entry card (fiction framing)** | "Stories like *Loki* imagine timelines you can step between. Here is what science actually says." A small inked storyboard drawing. Sound is off. | **In fiction** (no evidence label) |
| 1 | **The main path** | The line of our universe's history draws itself from the first instant to today. Each node opens a short panel from its topic. | Per node: Hypothesis, Observed or Established |
| 2 | **Open a branch** | The visitor selects a branch point. The branch draws out, and its **branch card** opens: premise, assumptions, label, "How could we test it?", "Can you cross to it?", and the source topic. | The branch's own label |
| 3 | **Try to cross** (A and B only) | The visitor tries to move a marker onto the branch. It stops, with the reason: "Nobody knows any way to visit another world, or even to send it a message." | Speculative (the crossing) |
| 4 | **Compare** | Any two branches side by side, in HTML: premise, assumptions, label, test status, "Can you return?" | Both labels |
| 5 | **Return to main path** | One button (also Back and Esc) collapses the branch and returns focus to the main path. On Branch C, the traveller's line **visibly rejoins** the main path. | n/a |
| 6 | **Check yourself** (optional) | Four statements, each placed in Fiction, Interpretation, Hypothesis or Established. Feedback gives the reason and the source topic. | All |

After step 6: links to the hub, Many-Worlds, Cosmological Multiverse, Wormholes and Time dilation (only those that are published).

### 4.2 The three branch cards (draft)

| | **A. Many-Worlds split** | **B. Bubble universes** | **C. The twin journey** |
|---|---|---|---|
| **Kind of branch** (spec §19.4) | Interpretation branch | Hypothesis branch (from a cosmological model) | Counterfactual scenario on established physics |
| **Branch point** | Any quantum event (the "quantum coin", marked as an analogy) | The first instant, if inflation happened | "Today": a traveller leaves Earth |
| **Premise** | Every possible outcome happens, each in its own world | Inflation never stops everywhere; new bubbles keep forming; ours is one | A traveller makes a round trip at about 87% of light speed |
| **Assumptions** | Quantum theory applies to everything, with no collapse (BT-01) | Inflation happened, and it is eternal (BT-06); both are unproven | Constant speed; acceleration, turning and the ship itself are ignored (the ship is speculative) |
| **Label** | Theoretical | Hypothesis | Established physics, hypothetical trip |
| **How could we test it?** | An interference experiment on large objects, far beyond foreseeable technology (BT-01 §6) | Look for a collision "bruise" in the cosmic afterglow. **One search found no clear sign** (BT-07). The real afterglow map is shown here, as the experience's only observed image | Already tested: fast clocks really do tick slower (X-01) |
| **Can you cross to it?** | No known way | No known way; other bubbles cannot be observed directly (BT-06) | Yes: it is the same universe |
| **Can you return?** | Not applicable | Not applicable | **Yes.** The traveller rejoins the main path, younger: 1 year on board for 2 years on Earth (Derived, γ ≈ 2) |

**Why Branch C matters for curiosity.** It is the twist the visitor doesn't expect: the only "branch" you can really leave and rejoin is the one physics has measured. It turns the experience from "these are all unproven" into "here is what is real, and here is how far the rest is from it". It also gives "Return to main path" a true meaning.

**Counterfactual "what if" scenarios** beyond Branch C (for example "What if the Moon had never formed?") are part of the VIS-C7 concept, but **none is proposed here**. Each would need its own researched premise, assumptions and sources. Adding them is a content decision for when the experience is scheduled.

### 4.3 The "Check yourself" statements (draft)

| Statement | Answer | Source |
|---|---|---|
| "Every quantum outcome happens in its own world." | Interpretation (Theoretical) | BT-01 |
| "A fast-moving clock ticks more slowly." | Established | X-01 |
| "Our universe is one bubble among many." | Hypothesis | BT-06 |
| "An organisation prunes branching timelines." | Fiction | F-01 (premise to be checked) |

---

## 5. Labels and classification

| Item | Value | Basis |
|---|---|---|
| **Experience evidence label** (required, one per experience) | **SPECULATIVE** | The experience as a whole explores imaginative and untestable branches. Each node and branch shows its own label inside. Matches spec §19.4 ("expected to be Speculative") and the hub's label |
| **Scene class** (approved model; needs the M6 migration) | **◎ ILLUSTRATIVE_VISUALIZATION + "Hypothetical"** | A diagram of ideas (spec §19.4, P24). If a node ever shows an imagined world, the scene drops to ○ (R-2). The fiction card is a separate ○ image outside the diagram |
| **The afterglow map** | ● OBSERVATION media, shown in its own frame with its own mark | The only observed image |
| **Poster** (O8) | Rendered from the opening view of the main path; class ◎; **never contains the companion** | R-3, VIS-C5 condition 5 |

**Persistent status line, on every step:**

```
◎ ILLUSTRATIVE · Hypothetical · These branches are diagrams of ideas, not real universes.
```

**How each branch is marked** (never by colour alone):
1. A text tag on the line itself: "Many-Worlds · interpretation · untested", "Bubble universe · hypothesis", "Twin journey · measured physics".
2. A line style per kind of branch, as well as the text:
   - interpretation branch: a thin line behind "glass";
   - hypothesis branch: a translucent bubble outline;
   - counterfactual scenario: a thin line that leaves and rejoins the main path.

   These are **solid** lines. No dashed outline is used near a class mark (Q-H, Q-M).
3. Screenshots and the static version carry the same tags and the status line.

---

## 6. Visual and technical approach (proposal only)

### 6.1 Diagram first

**The content is a diagram, not a place.** Branching is a graph: a line that splits. Drawing branches as places in a 3D space would suggest they could be visited, which is the very misconception this experience exists to prevent.

The owner's "one coherent universe" direction (spec §4) and the portal pattern (K4) still apply. The options:

| Option | What it means | Trade-offs |
|---|---|---|
| **A. Recommended: a flat diagram inside the shared observatory shell** | Entered through the portal like other experiences. The timeline is drawn on one flat plane (SVG over the shell, or one plane in the canvas, chosen by measurement). The camera eases along the path with GSAP. Every node and branch is an HTML twin (P5, decided) | Feels part of the same universe; keeps the diagram honest; the HTML twins give keyboard and screen-reader access. Needs the M6 observatory shell first |
| B. A pure 2D page (no WebGL) | An ordinary L0 page with SVG and GSAP | The cheapest and fastest option, but it sits outside the portal and observatory pattern, so it feels like a different product |
| C. A 3D path through space (spec §19.4 item 4, proposed) | Branches as paths in a 3D scene | The most cinematic, but it risks presenting branches as places, and it needs the most work |

**Where depth helps:** only Branch B's pull-back ("our whole history sits inside one bubble, among many"). Build it as a 2D parallax first; use 3D only if testing with visitors shows that it teaches better.

### 6.2 Responsibilities

| Concern | Tool |
|---|---|
| Main path, branches, branch cards, comparison, quiz | SVG and HTML (React) |
| Drawing and collapsing branches, the camera ease, text reveals | **GSAP**: one timeline per step, created in a GSAP context and reverted on unmount |
| The Branch B pull-back, if 3D is chosen | **Three.js via React Three Fiber**, loaded only after Enter (VIS-C2) |
| Anime.js | **Not used** |

### 6.3 The astronaut companion (VIS-C5)

- **Role:** it marks the selected node or branch point, like a guide pointing at a map.
- **Where:** as a pre-rendered layer **outside the diagram**, so the diagram's class is unchanged (VIS-C9). It never stands on a branch, which would suggest someone travels along it.
- **Behaviour:** it steps aside while the visitor reads a branch card or compares branches, and it is never in front of text, labels or controls.
- **Budget:** it counts as one of the two animated layers (VIS-D12). Under reduced motion it holds a still pose.
- **Not on the poster** (VIS-C5 condition 5). Its ○ tag shows while it is visible.
- **Scheduling:** Q-U (open). Nothing is scheduled by this proposal.

### 6.4 Accessibility, performance and fallback

| Concern | Approach |
|---|---|
| **Reduced motion** | Steps cut or crossfade; branches appear fully drawn. GSAP `matchMedia` jumps timelines to their end state |
| **Keyboard and screen reader** | Every node and branch is an HTML twin, focusable and named (for example "Branch A, Many-Worlds: interpretation, untested"). Every drag has a button ("Try to cross to this branch"). "Return to main path" is a button, Back and Esc |
| **Static version** | The full main path, the three branch cards, the comparison table and the quiz, as one readable page. Used for reduced motion, no WebGL 2, or the visitor's choice. It is also the L0 twin the atlas invariant needs |
| **Performance** | Nothing loads before Enter (VIS-C2). No render loop when idle; rendering pauses when the page is hidden (VIS-C1) |
| **Numbers** | Only γ and the twin's ages, computed from the formula and badged Derived. No branch "measurements" (spec §19.4) |
| **Dependencies** | **None new.** GSAP arrives with M7 (Blueprint v0.3); Three.js and React Three Fiber are already installed |

---

## 7. Experience type and records

- **Working name:** "Branching Timeline Explorer". **Conceptual type:** `WHAT_IF` (recommended in place of the earlier `TIMELINE_EXPLORER`). It follows the SRS's own wording ("What If scenarios") and the owner's VIS-C7, and a later What If scenario could reuse it.
- **Not added to the approved vocabulary.** `ExperienceBundleValidator.APPROVED_TYPES` is `PLANET_VIEWER` only. A type is added only together with an approved experience.
- **Records:** the branch, premise and assumption content needs the scenario records that VIS-C8 leaves undesigned (an SRS amendment, a Blueprint amendment and the reviewed schema process). **Deferred.**
- **Topic link:** the hub topic only, for now. An experience may link to several topics, but each topic can have only one published experience, so linking the children too would use up their slots (for example for a future multiverse visualisation).

---

## 8. Scientific limitations, stated in the experience

1. Branches are **diagrams**. No real universe, branch or timeline is shown.
2. The "quantum coin" is an analogy, not a real experiment.
3. Bubble size, number and arrangement are invented, and are labelled so.
4. The collision search is one search, using WMAP data (BT-07). Later searches are not sourced and are not implied.
5. The twin journey uses special-relativity time dilation only. It ignores acceleration and turning, and the ship is speculative.
6. The main path is simplified to a few nodes, each from a published topic.

---

## 9. Decisions needed

These are collected in the decision table in [DECISION-REVIEW.md](DECISION-REVIEW.md) §2.

1. The restructure around VIS-C7 (main path, three branches, comparison, return).
2. Fiction as an entry card only, not a branch.
3. Branch C, the twin journey, as the one branch you can return from.
4. The experience label SPECULATIVE; the scene class ◎ with "Hypothetical".
5. Option A (a flat diagram in the observatory shell); 2D parallax before 3D for Branch B.
6. The conceptual type name `WHAT_IF`; it stays out of the vocabulary until approval.
7. The companion's role (marks the selected point; outside the diagram).
8. It stays in "Expansion: Later".
