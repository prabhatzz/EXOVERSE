# Decision Review: Future Exploration (PROPOSED)

**Status:** PROPOSED owner decision report. First version 2026-12-16; **rewritten 2026-12-16 after the final owner review**; **extended 2026-12-16 by the hub content-model review (§1a, decisions H1 to H18 in §2.0)**; **refined 2026-12-16 by the refinement review** (the branching entry topic rescoped, the light-sail label reviewed, the partial edges reassessed, and every pending decision set out in §2.0c). **Nothing here is decided until the owner signs off.** No code, schema, seed, dependency, collection, roadmap, stash or batch-1 file was changed.

**Documents reviewed in the final review:**
- CLAUDE.md;
- Technical Blueprint v0.3 and v0.4;
- SRS v2.0;
- Visual Requirements & Design Guide v2.0;
- Homepage Visual Breakdown v0.2;
- Scope Alignment v0.1;
- the performance document; `UI_UX_REFERENCE.md`;
- `M4_CONTENT_CURATION_CHECKLIST.md`;
- the seed READMEs for experiences and relationships;
- the V1 schema;
- `ExperienceBundleValidator`;
- every file in this folder;
- the cross-referenced batch-1 pages (Wormholes, Big Bang, Proxima Centauri b, Fermi paradox).

**Also read, without applying or changing it:** the owner's **Visual and Interaction Specification v0.3** and the status log. Both are held only in the preserved stash `stash@{0}`; see §1, finding 1.

**Decision states used below:**

| State | Meaning |
|---|---|
| **RECOMMENDED** | Claude recommends it. It follows from the docs or from an owner decision already taken, and carries little product risk. The owner can approve these as a group |
| **NEEDS OWNER APPROVAL** | A real product choice with credible alternatives. Claude gives a recommendation, but the owner must choose |
| **DEFERRED** | To be decided at the point named, not now |
| **NOT RECOMMENDED** | An option Claude advises against |

The **Owner approval** column is empty (☐) for every row. Nothing has been converted into an approved decision.

---

## 1. What the final review found

These findings change the earlier documents. Each is applied in the files and listed in the decision table.

1. **Owner decisions were missed.** The owner's Visual and Interaction Specification v0.3 records decisions that bear directly on this work:
   - **VIS-C7:** the branching timeline is a later What If experience, with a main timeline, branches, premise, assumptions, comparison and "Return to main path".
   - **VIS-C8:** science and scenario are separate records.
   - **VIS-C5:** the astronaut companion appears in the branching-timeline experience.
   - **VIS-D19:** no large assets in Git.
   - **O1 to O8:** four visual classes; "Hypothetical" is a qualifier; one poster per experience; the composite rule.
   - **Q-H and Q-M:** no dashed outline on class marks.
   - **K7 and the FR-07 clarification:** "Journey" (L4) is not in Release 1.

   The earlier Timeline Explorer did not follow VIS-C7, and the earlier asset plan conflicted with VIS-D19. **Both are now corrected.**

   **A documentation conflict to resolve:** that specification, and the SRS, Blueprint and Visual Guide amendments recording these decisions, exist **only in `stash@{0}`**. The committed CLAUDE.md and Visual Guide still describe three image classes. This review treats the owner's decisions as binding and leaves the stash untouched. **The owner should decide when those documents are restored and committed.**

   *Update, 16 December 2026: partly resolved.*
   - **Now in the tracked documents** (working-tree changes, not yet committed): O1 to O3, O7 and O8 (four visual classes, the `visual_class` name, the required poster), and VIS-C5 and VIS-C9 (the companion). They are in Visual Guide v2.0 §14.3 and §1.1, SRS FR-08 and C21, Blueprint v0.4 D27, and Homepage Breakdown §3.
   - **Still only in `stash@{0}`:** the other decisions this folder relies on: VIS-C7, VIS-C8, VIS-D19, Q-H and Q-M, K7, O4, O5 and the specification's §3 and §9.
   - **CLAUDE.md** still lists three image classes.

2. **The "image-class mismatch" flagged earlier was wrong.** Visual Guide §14.3 already says that a hypothetical simulation uses the visualisation mark with the word "Hypothetical". The approved model makes "Hypothetical" a qualifier, not a class. The earlier "mismatch" decision is **withdrawn**.

3. **Experiences carry their own evidence label.** `experience.evidence_label` is required, one per experience, and each experience may link to several topics. The earlier documents never chose a label for either experience. **SPECULATIVE is now recommended for both.**

4. **The spacecraft hierarchy drifted towards a mission catalogue.** Three of the eight proposed child topics were real spacecraft, which had no researched pages. **Five child topics are now recommended**, focused on the technologies.

5. **Scientific corrections.** Nine visitor-text corrections were made after re-reading the sources:
   - the Tegmark condition was missing;
   - "some" became "many" versions of eternal inflation;
   - the GPS wording;
   - "its leaders" became the executive director;
   - "a few minutes" became "about ten minutes";
   - the Speculative badge contradicted the tier rules;
   - the near-light card ignored the uncrewed probe;
   - "about a million" became about 600,000;
   - the citation-only crew figures were removed.

   The Journey's "the most concrete plan" was also fixed. Details are in [CONTENT-AUDIT.md](CONTENT-AUDIT.md) §4.

6. **Sources were re-verified against their texts.** 31 of 41 sources are VERIFIED in Claude's review (inspected; claims supported). **This is not the database VERIFIED mark**, which stays the owner's (curation checklist §4). Two gaps closed:
   - **IKAROS's end date:** the JAXA notice;
   - **the wormhole claims:** Visser and Alcubierre, read in full, replace the unread Morris & Thorne papers for this folder.

---

## 1a. Hub content-model review (16 December 2026)

**The question.** Both hubs were proposed as ordinary topics labelled SPECULATIVE. Each contains claims ranging from fiction to established physics. Is one label honest, and what is the simplest structure that keeps every label true?

### What the current system supports (checked in the code, not assumed from proposals)

| # | Question | Answer | Evidence |
|---|---|---|---|
| 1 | Does every topic require exactly one evidence label? | **Yes.** It is one column, holding one of five values, and it is never defaulted | V1 `topic.evidence_label` and `ck_topic_evidence_required`; curation checklist §2 (Auto: Reader, Schema) |
| 2 | Can a topic exist without one? | **No.** The database rejects it, the seed reader refuses the bundle, and the API and frontend types treat the label as always present | V1; `frontend/src/lib/scientificLabels.ts` |
| 3 | Is there a navigation-only hub or parent topic? | **No parent topic:** `topic` has no parent column.<br>**The only grouping is the category, which is the collection.** Every topic has exactly one (`category_id NOT NULL`). A category has a slug, a name and a display order only: **no evidence label and no description**.<br>**The collection page already works as a label-free navigation page.** Explore, filtered by a collection (`/explore?category=<slug>`), lists the published topics as cards, each card with its own label | V1 `category`; `GET /api/v1/categories`; `GET /api/v1/topics?category=`; `CollectionFilter.tsx`; `TopicCard.tsx` |
| 4 | Can one topic contain claims with different evidence levels? | **Only in two ways:**<br>(a) each **measurement** carries its own evidence label and value kind;<br>(b) **prose** is worded at each claim's own level ("may", "models suggest"; checklist §5).<br>No field labels a section or a sentence. Visual Guide §14.1 shows labels on "claims", but no claim record exists: the curated-fact model, Blueprint v0.4 Q17, is only a proposal | V1 `topic_measurement.evidence_label`; checklist §5 |
| 5 | How are labels shown to visitors? | **Shown:**<br>- the topic hero, the Explore cards and the search suggestions show the topic's one label, as text plus a shape;<br>- "Explore the Science" shows each measurement's own label;<br>- an experience shows its own label.<br>**Not shown:** related-topic links and graph nodes carry no label, because their DTOs have no label field | `TopicHero.tsx`, `TopicCard.tsx`, `TopicSearch.tsx`, `ExploreTheScience.tsx`, `ExperienceLauncher.tsx`; `RelatedTopicDto`, `GraphNodeDto` |
| 6 | Would navigation-only hubs need schema or API changes? | **As topics, yes:**<br>- relax `ck_topic_evidence_required`;<br>- make the DTO field nullable;<br>- change the reader, the validator, the frontend types and three display components;<br>- amend SRS FR-04, Blueprint D17 and checklist §2.<br>That weakens a required validation rule.<br>**As collection pages, no:** they exist today | — |
| 7 | Can the hierarchy be shown without misusing relationship types? | **Yes,** if the collection does the grouping and links are real, sourced relationships. Every edge needs both topics PUBLISHED, an explanation, and a VERIFIED source that supports the relation (checklist §7).<br>- A "belongs to this hub" type would need a source for an editorial grouping, which no source can honestly supply.<br>- Conceptual edges *can* be sourced. BT-05 (Tegmark) groups cosmological parallel universes (Levels I and II) and Many-Worlds (Level III) in one hierarchy. Checked in its saved full text.<br>- No relationship type is approved yet | V1 `topic_relationship`; `RelationshipBundleValidator`; checklist §7 |

**Two more facts, which correct earlier text in this folder:**
- **The overview is plain text.** `TopicPage` only splits it into paragraphs. An "Explore further" list or an inline "(Theoretical)" in the overview shows as plain words, never as a link or a badge. In Release 1, a visitor moves from one topic to another only through:
  - related topics (relationship edges);
  - the graph;
  - the collection page;
  - search.
- **Corrected:** futuristic-spacecraft.md said that "related-topic cards show each child's label". They do not (row 5).

### Is SPECULATIVE right for each hub as drafted?

**Branching Timelines & Alternate Realities: no, as drafted.**
- **The draft makes claims at four levels:**
  - fiction (*Loki*);
  - Established (time dilation, GPS);
  - Theoretical (loops in time);
  - Speculative (visiting other realities).

  It also summarises a Theoretical child and a Hypothesis child.
- **One SPECULATIVE badge would understate the time section.** The badge appears on the card, on the hero and in search, and the Visual Guide shows it on every view (§14.1).
- **The hub's core subject *is* speculative:** alternate realities that someone could experience, meet or visit. Move the time section out, and SPECULATIVE is true of everything the page itself asserts.

**Futuristic Spacecraft & Extraordinary Space Travel: no.**
- **Most of the draft's own text is Observed or Established:**
  - the distances;
  - Voyager 1, Parker Solar Probe and IKAROS;
  - the light-speed limit;
  - time dilation;
  - a year lived in space.

  Its "What do we know?" lists five such facts. SPECULATIVE would mislabel the page's anchor.
- **The speculative ideas already have their own pages:** warp drive is a child topic, and wormhole travel links to batch-1 Wormholes.
- **The "speculative vehicle" sections state established limits.** Faster than light, near-light crewed ships and intergalactic travel are each described by established limits on a speculative vehicle. That is the tier rule at work (futuristic-spacecraft.md Part B §1, rule 1): the tier describes the vehicle, and the label describes the claim.

### Options

| Option | Branching | Spacecraft | Verdict |
|---|---|---|---|
| **A.** An ordinary topic, SPECULATIVE, content as drafted | Understates the established and theoretical sections | Mislabels most of the page | **NOT RECOMMENDED** |
| **B.** A navigation topic with no label | Needs schema, API and frontend changes, and weakens a required rule (row 6) | Same | **NOT RECOMMENDED** |
| **C.** A new way to show mixed evidence (a "Mixed" label, a range, labels per section) | A sixth label breaks the five-label system (SRS FR-04; Blueprint D17). Labels per section need a claim model (Q17, unapproved) | Same | **NOT RECOMMENDED** now; labels per claim are **DEFERRED** to Q17 |
| **D.** The collection page is the navigation hub, and each entry topic is rescoped so that its one label is true | Keep the topic, SPECULATIVE; move the time section out | Keep an entry topic; label it ESTABLISHED and name it after its real subject | **RECOMMENDED** |

### Recommended content model (option D)

1. **The approved collection page is the navigation hub.** It already exists, carries no label, and shows every topic with its own label. No new collection and no schema change.
2. **No container topics.** Every topic is about one subject, and its one label is true of everything that topic itself asserts.

   *This is a new editorial convention, so it needs owner approval.* It is derived from three existing rules and precedents:
   - checklist §2: "the label is the right one for the topic's claims";
   - checklist §5: claims are worded at their own level;
   - the batch-1 Wormholes precedent: THEORETICAL for the idea, with travel worded as an open question.
3. **Content at another level is either kept short and worded at its own level, or moved to its own topic.** It never appears under a stronger label than it has.
4. **Entry topics stay ordinary topics.** They give visitors a searchable starting point and a home for an experience (each topic may hold one published experience).
5. **Links between topics are real, sourced relationships.** There is no navigation relationship type.

**How a visitor moves through it:**
- **Reach the hub:** navigation → Explore → the collection filter ("Multiverse & Theoretical Physics" or "Future Spacecraft & Space Travel"). This is the collection page, with every topic card showing its own label.
- **Open a child:** directly from its card, or from the entry topic's related topics, once sourced edges are published.
- **Arrive from search:** "parallel universes" or "interstellar travel" finds the entry topic through its aliases (H11).
- **Return to the wider exploration:** the Explore link and browser Back. The topic hero shows the collection name as plain text, not a link. Making it a link would be a small frontend change; it is not proposed here (H14).

### Effects on visuals and experiences (no approved visual decision changes)

| Area | Effect |
|---|---|
| Topic cards, hero, search | Unchanged: each shows its own topic's label. A collection page shows a mix of labels, which is honest |
| Explore filters | Unchanged: Explore filters by collection only, with no label filter |
| Related topics and graph | Links carry no label, so a link from an ESTABLISHED entry topic to the THEORETICAL warp-drive topic shows the label only on arrival. Adding `evidenceLabel` to `RelatedTopicDto` and `GraphNodeDto` would be an additive API change (H13, DEFERRED). It is not needed for honesty, because every destination shows its label |
| Overview text | The hub drafts use "(Theoretical)" and "Explore further" lists, which would show as plain words. Reword them as plain sentences, and link through related topics (H12) |
| Experience attachment | The rules are unchanged:<br>- the Branching Timeline Explorer attaches to the branching entry topic;<br>- Beyond the Stars attaches to the spacecraft entry topic. An ESTABLISHED topic may hold a SPECULATIVE experience, which shows its own label.<br>Both stay **Expansion: Later** |
| Spacecraft tier badges | The proposed tier badge "Speculative" is the same word as the evidence label. Shown on an ESTABLISHED page, it could be mistaken for one. Distinct tier wording, for example "Speculative vehicle", is recommended (H15; a proposal, not an approved visual decision) |
| Astronaut companion | Unchanged (Visual Guide §1.1) |
| Visual class and poster | Unchanged (Visual Guide §14.3): topic images keep their own class, and each portal experience keeps exactly one poster, with its scene's class |

---

## 2. Owner decision table

### N1a — Collection direction: Future Spacecraft & Space Travel

**Owner decision: APPROVED — MODIFIED** (16 December 2026). The owner adopted §6 of the N1a review for the direction portion of [proposal N1](conceptual-spacecraft-proposal.md#10-owner-decisions).

> **Future Spacecraft & Space Travel is a concept-first collection exploring extraordinary journeys and the spacecraft, propulsion systems and scientific ideas that might make them possible.**
>
> Conceptual spacecraft and extraordinary journeys are the primary attractions. Visitors discover their intended destinations, scientific foundations, engineering requirements, physical limitations and unresolved challenges.
>
> Real spacecraft, observed achievements and established physics provide supporting evidence, comparisons and scientific context. They are not the collection's primary focus.
>
> Where no credible spacecraft design or known physical mechanism exists, Exoverse explores the scientific question and its limitations without inventing a functioning vehicle or implying that the journey is achievable.
>
> The collection prioritises scientific curiosity and cinematic exploration while maintaining a clear distinction between demonstrated science, theoretical models, hypothetical engineering and speculation.

**Scope:** Editorial direction only. N1b (how this applies to the entry topic, reviewed through H5a, H5b, H6 and H7) remains **PENDING**. N1a does not approve any individual topic, evidence label, experience, relationship, alias, source or implementation. No other decision changes.

### H5a — Scientific context topic

**Owner decision: APPROVED — MODIFIED** (16 December 2026). The owner adopted §8 of the H5a review exactly:

> Future Spacecraft & Space Travel shall include an ordinary scientific context topic explaining the physical challenge of travelling between stars, grounded in observed achievements, established scientific principles and responsibly derived comparisons.
>
> Its evidence label shall be **ESTABLISHED**, reflecting its subject and main claims.
>
> The topic shall provide scientific context for understanding extraordinary journeys and conceptual spacecraft. It shall not serve as a navigation hub, a mandatory introduction, a catalogue of existing spacecraft or the collection's primary attraction.
>
> Visitors shall be able to explore conceptual spacecraft and extraordinary journeys independently of this topic.
>
> Its content shall distinguish established physical limitations from present technological limitations, theoretical models and speculative engineering, in accordance with the approved H2 editorial convention.
>
> The topic's title, detailed content, individual spacecraft coverage and placement of specific journey concepts remain subject to separate owner decisions.

**Scope:** Under N1a, conceptual spacecraft and extraordinary journeys remain the primary attractions. Earlier references to the spacecraft “entry topic” mean this optional context topic. H5b (title), H6 (spacecraft coverage) and H7 (journey placement) remain **PENDING**. H5a does not approve the A0 draft, other topics, sources, aliases, relationships, experiences, implementation or publication.

### 2.0 Hub content model (added 16 December 2026; consolidated after the owner's review the same day)

**Direction from the owner's review:** *Collections organise exploration. Topics explain scientific subjects. Evidence labels describe the topic, not the collection.* The existing collection pages are the navigation hubs. There are no label-free container topics, and no new schema concepts.

How to read the table:
- **Existing rule** holds only rules that are approved or implemented today.
- **Recommendation** is new. Where the owner's review gave a direction, it is marked *owner-review direction*.
- Recommendations are not owner decisions. The N1a decision above does not change any approval cell in this table.
- **H3, amended 19 December 2026 (owner clarification):** “Branching Timelines & Alternate Realities is a theoretical concept, not an ordinary topic.” Row H3 below is the 16 December proposal, kept as history; it no longer describes the decision on the label or the kind of record. **Structure, 19 December 2026 (owner):** “Branching Timelines & Alternate Realities is a theoretical concept, not an ordinary SPECULATIVE topic.” The intended structure is three distinct subjects, not merged into one topic: Branching Timelines & Alternate Realities, its own dedicated page explaining the broader theoretical concept; the Many-Worlds Interpretation, a separate dedicated topic; and the Cosmological Multiverse, a separate dedicated topic. Each is an ordinary topic record with one label (H1); no parent topic or concept entity exists in the schema. Row 1.2's recommendation (two separate topics) now matches the owner's decision; rows H3 and 2.1 (SPECULATIVE) are superseded and kept as history. Scope and label assessment: [branching-timelines.md Part B §1a](branching-timelines.md#1a-h3-as-clarified-on-19-december-2026-structure-and-label-assessment). The owner's H1 to H4 decisions are recorded in [CONSOLIDATED-OWNER-REVIEW.md §2](CONSOLIDATED-OWNER-REVIEW.md#locked-record--no-response-fields).
- **H1 wording, H3-S and H3-L (owner decisions, recorded 20 December 2026):**
  - **H1:** the authoritative wording is the owner's original approval of 16 December 2026, quoted word for word in the locked record. The rules in row H1's "Existing rule" column are recorded there separately, not as part of H1, and label accuracy is governed by H2.
  - **H3-S (scope only):** Branching's scope is the rescoped subject in branching-timelines.md Part B §1a, so THEORETICAL is true of it. No copy, alias, relationship, source, Many-Worlds label (R2.2), Cosmological Multiverse label (P2), publication or implementation is approved by it.
  - **H3-L (conditional):** only if P2 is answered HYPOTHESIS may the THEORETICAL Branching page carry one short sentence about the Cosmological Multiverse, worded as a hypothesis. P2 is pending; until then the page names it in plain text only.
  - The approval cells in the table below are not changed by these records.

| # | Decision | Existing rule | Options | Recommendation | Reason | Owner approval |
|---|---|---|---|---|---|---|
| H1 | Content model for both areas | One label per topic (V1); one collection per topic; no parent topic; collection pages carry no label | A, B, C, D (§1a) | **RECOMMENDED** (owner-review direction): D. The existing collection pages are the navigation hubs | D alone keeps every label true, with no schema change and no weaker rule | ☐ |
| H2 | Convention: no container topics. Every topic is an actual subject, and its one label is true of everything it asserts. Claims at another level are kept short and worded at their own level, or moved to their own topic | Checklist §2 ("the label is the right one for the topic's claims") and §5; batch-1 Wormholes precedent | Adopt it; or keep hubs with in-text labels | **RECOMMENDED** (owner-review direction; a new convention) | In-text labels show only as plain words (§1a). One badge on a mixed page misleads | ☐ |
| H3 | Branching entry topic: keep **"Branching Timelines & Alternate Realities"**, an ordinary topic labelled **SPECULATIVE**. Subject (**revised 2026-12-16, owner direction**): branching timelines and alternate realities as speculative ideas, the fiction that popularised them, and the line between stories and science. Many-Worlds and the Cosmological Multiverse are **not summarised**; they are named once, in plain text, and explained only on their own pages | VIS-C8 (science in topics); one label per topic | (a) As drafted (option A); (b) no entry topic; (c) label it THEORETICAL | **RECOMMENDED** (owner-review direction). The time sections are out (H4), and the science summaries are out (2026-12-16; kept in branching-timelines.md §4b) | (a) understates the time claims. (b) loses the search entry and the experience's home. (c) overstates the speculative core | ☐ |
| H4 | Time content leaves the branching entry topic: time dilation goes to its own topic; travel into the past points to batch-1 Wormholes for now; a Time Travel topic stays deferred. The sourced material is kept in curator notes | One label per topic; batch-1 Wormholes already treats time machines as an open question | Keep it in the entry topic; create Time Travel now | **RECOMMENDED** (applied in branching-timelines.md, Part A; preserved in Part B §4a). Time Travel **DEFERRED** | It removes the Established and Theoretical claims from a SPECULATIVE page, without adding a topic to fill the collection | ☐ |
| H5a | [Optional scientific context topic](#h5a--scientific-context-topic): **ESTABLISHED** | H1, H2, N1a | Original H5 alternatives: (a) as drafted, SPECULATIVE; (b) SPECULATIVE without established content; (d) no topic | Retain the scientific subject as optional context | Explains the physical challenge of interstellar travel without becoming a gateway | **APPROVED — MODIFIED** |
| H5b | Working title: **"The Interstellar Gap: Humanity and the Limits of Space Travel"** | The label is read together with the name | Original H5 option (c): the original name with ESTABLISHED; other wording | Working title only | The title must describe the scientific subject, not imply future vehicles are established | ☐ PENDING |
| H6 | Voyager 1, Parker Solar Probe and IKAROS stay sections of the spacecraft entry topic | — | Separate mission topics | **RECOMMENDED** | No strong reason to separate them. They are the measuring stick, not a catalogue | ☐ |
| H7 | Near-light travel, faster than light and intergalactic travel stay sections of the entry topic, worded as established limits | Tier proposals (futuristic-spacecraft.md, Part B §1, rule 1) | Separate topics | **RECOMMENDED** | Their claims are limits, and there is no literature here for separate pages | ☐ |
| H8 | Spacecraft topic labels. **Revised recommendation (2026-12-16 refinement review):** `light-sail-probes` **SPECULATIVE** (was THEORETICAL); `antimatter-propulsion` **SPECULATIVE** (was THEORETICAL; raised for consistency); `generation-ships` **SPECULATIVE** (was THEORETICAL); `warp-drive` THEORETICAL as a physics concept, with any imagined vehicle speculative (tier); `time-dilation` ESTABLISHED | One label per topic; a mathematical solution is never a design (Part B §1, rule 6); SRS FR-04 defines SPECULATIVE as "hypothetical future technologies" and THEORETICAL as "supported by mathematical or physical models but not directly confirmed" | Keep THEORETICAL for the three engineering topics; add or remove topics | **NEEDS OWNER APPROVAL** (§2.0c, P3, P4, P10). Warp drive and time dilation stay RECOMMENDED | In the three engineering topics the physics is established; what is unconfirmed is a future technology, which FR-04 calls SPECULATIVE. The warp drive is a model in general relativity, so THEORETICAL fits it. Full review: futuristic-spacecraft.md §2b. No topic was added to fill a collection | ☐ |
| H9 | `time-dilation` sits in **Future Spacecraft & Space Travel** | One collection per topic | `multiverse-theory`; `universe-origins` | **RECOMMENDED** (owner-review direction) | Its visitor story is the traveller, and the branching page no longer covers time (H4) | ☐ |
| H10 | Topics are linked only by conceptual relationships, each backed by a VERIFIED source that **directly** supports it. **No parent–child or navigation type** | Checklist §7: both topics PUBLISHED; a VERIFIED source and an explanation per edge | `PART_OF` or `HUB_OF` types | **RECOMMENDED**; the relationship-type vocabulary is **DEFERRED** | A source that discusses two subjects does not by that prove a relation between their topics. The per-edge check is in §2.0a | ☐ |
| H11 | Search aliases (list in §2.0b) | Aliases are searchable; the owner approves them; collisions are rejected (checklist §1) | No aliases; other wordings | **NEEDS OWNER APPROVAL** | Search covers names, hooks and aliases only; collections are not searchable | ☐ |
| H12 | Overview text: no badge-like markers, no "Explore further" link lists, no Markdown | The overview is plain paragraphs (`TopicPage`) | Keep them as editorial text | **RECOMMENDED**. The exact changes are listed in branching-timelines.md §8 and futuristic-spacecraft.md §8, to be applied after approval | It matches what the product shows | ☐ |
| H13 | Add `evidenceLabel` to `RelatedTopicDto` and `GraphNodeDto` | Neither carries a label | Now; never | **DEFERRED** (an API change) | Useful, not required | ☐ |
| H14 | Make the hero's collection name a link | It is plain text | Now; never | **DEFERRED** (a frontend change) | Explore and Back already return the visitor | ☐ |
| H15 | Tier badge wording: **"Speculative vehicle"**, never plain "Speculative" | The tiers are named in Visual Guide §6; the badges are a proposal (4.2) | Keep "Speculative" | **RECOMMENDED** (owner-review direction) | "Speculative" alone collides with the evidence label | ☐ |
| H16 | A "Mixed" label, label ranges, or labels per claim | Five labels (SRS FR-04; Blueprint D17) | — | **NOT RECOMMENDED**; labels per claim **DEFERRED** to Q17 | No sixth label and no labels per claim | ☐ |
| H17 | Navigation topics with no label | `ck_topic_evidence_required` | — | **NOT RECOMMENDED** | Collection pages already do this | ☐ |
| H18 | Experiences: the Branching Timeline Explorer attaches to the branching entry topic, and Beyond the Stars to the spacecraft entry topic. Both are SPECULATIVE; both stay **Expansion: Later** | One required label per experience; at most one PUBLISHED experience per topic; only `PLANET_VIEWER` is approved | Attach them to the child topics | **RECOMMENDED** (owner-review direction) | Each entry topic covers its experience's subject. No scope changes | ☐ |

### 2.0a Relationship sources, checked edge by edge (16 December 2026)

**Rule (H10):** a source must state the relation itself. A source that discusses both subjects is not enough. Each quote below was re-read today in the source's saved full text.

**Status:** "Claude's review" is not the database VERIFIED mark. No source status was changed.

| Proposed edge | Source (register status) | What the source says | Direct support? |
|---|---|---|---|
| `many-worlds-interpretation` ↔ `cosmological-multiverse` | BT-05, Tegmark (VERIFIED in Claude's review) | Level III: "the universe keeps branching into parallel universes"; Fig. 5 compares Level I ("far away in space") with Level III ("even right here"). Both are kinds of parallel universe in one hierarchy | **Yes.** Two kinds of parallel universe, compared directly |
| `branching-timelines` ↔ `many-worlds-interpretation` | BT-05 | Level III: quantum events cause "classical reality to split and diverge into parallel storylines" | **Yes,** for "Many-Worlds is a scientific idea of reality branching into parallel worlds". It does not support anything about fictional timelines |
| `branching-timelines` ↔ `cosmological-multiverse` | BT-05 | **Re-read 2026-12-16.** The opening asks: "Is there another copy of you reading this article, deciding to put it aside without finishing this sentence while you are reading on?" It describes that person's life as identical to yours "until now, that is, when your decision to read on signals that your two lives are diverging", and calls this alter ego "simply a prediction of the so-called concordance model of cosmology" (Level I) | **Reassessed: direct, for a narrow explanation only.** The source itself links "another you whose life diverges from yours", the entry topic's core idea, to the cosmological (Level I) multiverse. **What it establishes:** one author's argument that, if space is infinite and rather uniformly filled with matter, a diverging copy of you exists far away. **What it does not establish:** anything about branching *timelines*, travel between realities, or fiction; and "uncontroversial" is Tegmark's view (BT-08 disputes such claims). Explanation must be attributed and conditional. **Owner's decision (P6)** |
| `branching-timelines` ↔ `wormholes` (travel into the past) | None found | — | **No.** BT-09 links wormholes to time travel, not to alternate realities. The branching page names Wormholes in plain text only |
| `time-dilation` ↔ `wormholes` | BT-09, Visser (VERIFIED in Claude's review) | "once one has effective faster-than-light travel, whether via wormholes or warpdrives, the twin pseudo-paradox of special relativity is converted into a true paradox" | **Yes.** It relates the twin effect to wormhole time travel. Wormholes is a batch-1 proposal; the edge is proposed here and changes no batch-1 file |
| `light-sail-probes` ↔ `interstellar-gap` | SC-06, Parkin (VERIFIED in Claude's review) | Starshot's objective: "Send 1 gram of scientific instrumentation to the Centauri System"; Forward proposed laser-pushed sails "to speeds that bridge interstellar distances" | **Yes** |
| `generation-ships` ↔ `interstellar-gap` | SC-16, Marin & Beluffi (VERIFIED in Claude's review, as a preprint) | "a multi-generational space journey towards Proxima Centauri b" | **Yes**, with the preprint caveat. It would also support an edge to batch-1 `proxima-centauri-b` |
| `warp-drive` ↔ `interstellar-gap` | SC-08, Alcubierre (VERIFIED in Claude's review) | A round trip "to a distant star" cannot take less than 2D/c for someone at home without exceeding light locally; the warp metric allows "such a round trip in an arbitrarily short time"; and the need for exotic matter "doesn't necessarily eliminate the possibility of using a spacetime distortion like the one described above for hyper-fast interstellar travel" | **Yes.** **Corrected 2026-12-16:** the earlier note said the paper does not relate the metric to reaching the stars; its final paragraph does, as a possibility not ruled out. The explanation must keep that hedge ("doesn't necessarily eliminate the possibility") |
| `time-dilation` ↔ `interstellar-gap` | SC-08 | "the time measured by the person making the round trip can be made arbitrarily small if his (or her) speed approaches that of light" | **Yes**, in the author's own words (a passing statement of special relativity) |
| `antimatter-propulsion` ↔ `interstellar-gap` | SC-13, Keane & Zhang (VERIFIED in Claude's review, as a preprint) | Interstellar missions appear only in its report of **Frisbee's** results | **No: citation only.** Needs Frisbee (2003), not reviewed |
| `warp-drive` ↔ `wormholes` (batch 1) | SC-08 | "just as it happens with wormholes, exotic matter will be needed" | **Yes** |
| `cosmological-multiverse` ↔ `big-bang` (batch 1) | BT-06, Guth (VERIFIED in Claude's review) | Abstract: "our universe is the product of inflation"; eternal inflation produces "the infinity of pocket universes" | **Yes**, for the inflation link. Batch-1 Big Bang labels inflation a Hypothesis |
| `generation-ships` ↔ `proxima-centauri-b` (batch 1) | SC-16 | The journey is "towards Proxima Centauri b" | **Yes** (preprint) |
| `interstellar-gap` ↔ `wormholes` (batch 1) | BT-09; SC-08 (re-read 2026-12-16) | BT-09: "once one has effective faster-than-light travel, whether via wormholes or warpdrives…". SC-08: a fast round trip to a distant star is possible "without the need to introduce non-trivial topologies (wormholes)" | **Still partial (reassessed).** **What they establish:** BT-09 states that wormholes would give effective faster-than-light travel; SC-08 implies, without saying so, that wormholes are another route to a fast round trip to a star. **What they do not establish:** a direct statement that wormholes could carry travellers across interstellar distances. Morris & Thorne (1988), "Wormholes in spacetime and their use for interstellar travel" (SC-21, record only), would be direct if read. **Recommended: exclude for now** (P6); the direct `warp-drive` ↔ `wormholes` and `time-dilation` ↔ `wormholes` edges already connect the collections |
| `interstellar-gap` ↔ `proxima-centauri-b` (batch 1) | None checked | — | **No direct source identified yet.** SC-06 names "the Centauri System", not Proxima b |
| `interstellar-gap` ↔ `fermi-paradox` (batch 1) | None | — | **No** |

**Result: 16 edges checked (reassessed 2026-12-16).**
- **11 are directly supported**, including branching ↔ cosmological multiverse, reassessed from partial to direct for a narrow, attributed explanation (owner's decision, P6).
- **1 is partly supported:** interstellar gap ↔ wormholes. Recommended to stay excluded until Morris & Thorne (1988) is read.
- **4 have no direct source:**
  - branching ↔ wormholes;
  - antimatter ↔ interstellar gap;
  - interstellar gap ↔ Proxima Centauri b;
  - interstellar gap ↔ Fermi paradox.

Edges to batch-1 topics are proposed here only; no batch-1 file changes.

**Every edge, direct or not, stays a proposal.** It needs the owner's approval of its relationship type, its inverse label, its explanation and its source, and both topics PUBLISHED (checklist §7; relationship seed README). No relationship was created, and no parent–child or navigation type is proposed. **The four unsupported edges stay excluded.**

### 2.0b Search aliases recommended for review (H11)

Every alias is an owner decision (checklist §1). The validator rejects collisions by case and accents when the bundle is built.

| Topic | Recommended aliases | Not recommended |
|---|---|---|
| Branching Timelines & Alternate Realities | alternate reality; alternate timeline (**revised 2026-12-16**) | *Loki* (the fiction source F-01 is unchecked, and a fiction title should not be a science page's alias); multiverse (the name "Cosmological Multiverse" already matches); **parallel universes (withdrawn 2026-12-16):** the rescoped page no longer covers the science, and BT-05 uses "parallel universes" for all four levels, so the alias would send people looking for the science to the speculative page |
| Many-Worlds Interpretation | many worlds; Everett interpretation | parallel worlds (ambiguous between pages) |
| Cosmological Multiverse | bubble universes | eternal inflation (a separate concept, and part of batch-1 Big Bang) |
| The Interstellar Gap (working title) | interstellar travel; travel to the stars; interstellar distances | Voyager 1, Parker Solar Probe, IKAROS (as aliases they would make the topic look like a mission catalogue) |
| Light-sail probes | Breakthrough Starshot; light sail | **solar sail (withdrawn 2026-12-16):** solar sails are demonstrated technology (IKAROS), covered by the ESTABLISHED entry topic; the alias would send people to a page about an unbuilt system |
| Antimatter propulsion | antimatter rocket | — |
| Generation ships | generation starship | — |
| Warp drive | Alcubierre drive; warp bubble | — |
| Time dilation | twin paradox | — |

**Earlier rows this review changes** (each is marked in its own table below): 1.1, 1.5, 2.1, 2.4, 2.6, 3.1, 5.1, 5.2, 11.1 and 11.2.

### 2.0c Pending owner decisions, set out one by one (refinement review, 16 December 2026)

**Nothing below is decided.** Each item gives Claude's recommendation, the reasoning and evidence, and the exact decision the owner needs to make. Every one stays pending until the owner answers.

| # | Decision | Recommendation | Reasoning | Evidence | Exact decision required from the owner |
|---|---|---|---|---|---|
| P1 | H1 to H18 (§2.0) | Approve the RECOMMENDED rows as a group; decide H8 and H11 separately (P3, P4, P5, P10); leave H13 and H14 DEFERRED and H16 and H17 rejected | The RECOMMENDED rows follow from the schema and earlier owner direction; the others are real product choices | §1a; §2.0 | For each of H1 to H18: approve, reject or amend |
| P2 | Cosmological Multiverse label | **HYPOTHESIS** | FR-04: HYPOTHESIS is "a scientific proposal still being investigated". The topic rests on inflation (labelled a hypothesis in batch-1 Big Bang) and on an infinite, uniform space (unknown). It has had an observational search (BT-07, a null result). A topic should not be labelled more certain than what it rests on | BT-05, BT-06, BT-07; batch-1 `big-bang.md`. **Caveat:** the only sourced search is from the WMAP era (2011); later searches were not reviewed, so "still being investigated" rests on old evidence | Approve HYPOTHESIS, or choose THEORETICAL ("supported by models, not directly confirmed"), which would fit if you see it as a model consequence rather than an active proposal |
| P3 | Generation ships label | **SPECULATIVE** (revised from THEORETICAL) | The subject is a hypothetical future vehicle. The only reviewed study is a population model under its own assumptions, not a physical theory | SC-16 (a preprint; a JBIS version is likely but unconfirmed); FR-04 | Choose SPECULATIVE or THEORETICAL |
| P4 | Light-sail probes label | **SPECULATIVE**, with the scope "laser-driven light-sail probes to the stars" (option A) | The physics is established and solar sails have flown; the subject, a laser-driven interstellar probe, is an unbuilt engineering proposal. THEORETICAL would call an engineering gap a physics gap | futuristic-spacecraft.md §2b; SC-04, SC-26 (demonstrated); SC-05, SC-06 (design); SC-25, SC-27, SC-28 (status, disputed framing) | Choose option A (SPECULATIVE), B (ESTABLISHED, broad scope), C (THEORETICAL) or D (split into two topics) |
| P5 | Branching aliases (H11) | "alternate reality" and "alternate timeline" only | "Parallel universes" now belongs to three pages' subjects; *Loki* is fiction and unchecked; "multiverse" collides with the Cosmological Multiverse name | §2.0b; checklist §1 | Approve, remove or add aliases for each topic in §2.0b |
| P6 | The two formerly partial edges | (a) **branching ↔ Cosmological Multiverse:** keep as a candidate edge with a narrow, attributed explanation, for example: "One cosmologist argues that if space is infinite and filled with matter as it is near us, a copy of you would exist far away, living a life that diverges from yours." (b) **interstellar gap ↔ wormholes:** exclude until Morris & Thorne (1988) is read | (a) BT-05 states the link itself (re-read 2026-12-16). (b) No reviewed source states it directly | §2.0a; BT-05 (opening passage); BT-09; SC-08; SC-21 (record only) | (a) Accept as a candidate, or exclude. (b) Exclude, or ask for Morris & Thorne to be read first |
| P7 | Relationship-type wording | One symmetric conceptual type for every edge here, reusing batch 1's placeholder: `RELEVANT_TO`, label "Related to", inverse label "Related to". The specific meaning of each edge goes in its sourced explanation | More specific types (for example "proposed approach to") would each be a further claim that the source must support. One vocabulary should serve both batches, so decide it with batch 1 | Relationship seed README (`code`, `label`, `inverseLabel`; inverse always explicit); batch-1 `wormholes.md` §11 (`RELEVANT_TO` placeholder); H10 | Approve one type with its label and inverse label, or ask for a specific vocabulary. Still no parent–child or navigation type |
| P8 | Content-section storage | Decide with batch 1 (README item 8; Blueprint v0.4 Q17). Claude's lean: batch-1 option (a), the hook in `short_description` and the six sections as plain text in `long_description`, because it needs no schema change before Q17 is settled | Every topic in both batches waits on the same answer. These drafts already use plain paragraphs | Batch-1 README item 8; Blueprint v0.4 Q17 (blocks topic-page frontend work until decided) | Choose batch-1 option (a) or (b), for all topics |
| P9 | CLAUDE.md image classes | Align CLAUDE.md with the Visual Guide in a **separate, explicitly approved** task. CLAUDE.md lists three image classes ("observed, visualization, artist's impression"); Visual Guide §14.3 now has four visual classes (OBSERVATION, SCIENTIFIC_VISUALIZATION, ILLUSTRATIVE_VISUALIZATION, ARTIST_IMPRESSION), with `visual_class` as the name | CLAUDE.md is the project's standing instruction file; a mismatch will mislead later work. This review may not modify it | CLAUDE.md, "Scientific honesty"; Visual Guide §14.3 (uncommitted tracked change from the stash-conflict task) | Approve a one-line CLAUDE.md update in a separate task, or keep CLAUDE.md as is and record why |
| P10 | Antimatter propulsion label (**raised in this review for consistency**) | **SPECULATIVE** (was THEORETICAL) | Same test as P4: annihilation is established (SC-15), but an antimatter engine is a hypothetical future technology; the engine studies are simulations in a preprint (SC-13) | futuristic-spacecraft.md §2b; FR-04 | Choose SPECULATIVE or THEORETICAL |

**Owner actions that are not decisions:**
- Read and mark sources (checklist §4). Nothing carries the database VERIFIED mark.
- Check the *Loki* premise (F-01) against an official synopsis. Automated access to marvel.com was refused, and a second search found only secondary reports.
- Optionally confirm the JBIS citations of SC-16 and SC-13 in the journal's own archive.

### 2.1 Branching timeline hub and child topics

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 1.1 | Create a hub topic, "Branching Timelines & Alternate Realities", in Multiverse & Theoretical Physics | **NEEDS OWNER APPROVAL** (revised by H3: keep it as a rescoped entry topic; the collection page is the navigation hub) | It is the ordinary-page (L0) home that the atlas invariant needs for the experience's fiction framing, its travel limit and its time content. It is the entry point for searches like "parallel universes" or *Loki*. Compatible with VIS-C8 (science in topics) | No hub: two topics plus the What If experience (**NOT RECOMMENDED**: fiction, speculation and time travel would have no L0 home) | ☐ |
| 1.2 | Two child topics: Many-Worlds Interpretation; Cosmological Multiverse | **RECOMMENDED** | They are different kinds of claim (an interpretation of quantum physics against a hypothesis from cosmology), with separate literature and separate labels | One combined "Multiverse" topic (mixes labels) | ☐ |
| 1.3 | A third child, "Branching Timelines and Alternate Realities" | **NOT RECOMMENDED** | It would repeat the hub's name, and its content is fiction plus speculation, which have no evidence base of their own | A thin Speculative child | ☐ |
| 1.4 | A `time-travel` child topic | **DEFERRED** (until the hub is approved) | It stays a hub section now. Time dilation is covered by the `time-dilation` topic | Create it now | ☐ |
| 1.5 | The fiction/science separation as drafted: a fiction panel, labelled sections, a speculation boundary | **RECOMMENDED**, revised by H4 and H12 (the time section moves out; plain sentences replace the in-text labels) | It meets the owner's four-way split. The overview shows plain text, so labels in the text are only words | — | ☐ |

### 2.2 Evidence labels

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 2.1 | Branching hub: SPECULATIVE | **NEEDS OWNER APPROVAL** (revised by H3: true only once the hub is rescoped and the time section is moved out, H4) | Its own subject (reachable alternate realities) is "imaginative or not currently testable" (Visual Guide §14.1) | THEORETICAL | ☐ |
| 2.2 | Many-Worlds: THEORETICAL | **RECOMMENDED** | "Follows from accepted theory, not yet tested" fits an interpretation of quantum mechanics | SPECULATIVE (it may never be testable) | ☐ |
| 2.3 | Cosmological Multiverse: HYPOTHESIS | **NEEDS OWNER APPROVAL** (reasoning and evidence: §2.0c, P2) | A testable proposal: one bubble-collision search was actually run (BT-07). But the infinite-space "copy of you" part is not testable | THEORETICAL; SPECULATIVE | ☐ |
| 2.4 | Spacecraft hub: SPECULATIVE | **NOT RECOMMENDED** (revised by H5: ESTABLISHED, with a name that matches its subject) | Its own subject, human travel to the stars, is speculative today. Inline text marks its Observed and Established sections | THEORETICAL | ☐ |
| 2.5 | Children: light-sail probes THEORETICAL; antimatter propulsion THEORETICAL; warp drive THEORETICAL (the idea); time dilation ESTABLISHED | **Revised 2026-12-16 (refinement review):** light-sail probes and antimatter propulsion now **SPECULATIVE recommended, NEEDS OWNER APPROVAL** (§2.0c, P4 and P10); warp drive THEORETICAL and time dilation ESTABLISHED stay **RECOMMENDED** | The engineering topics' physics is established; what is unconfirmed is a future technology (FR-04: SPECULATIVE). The warp drive is a model in general relativity. The warp vehicle stays tier 4 | THEORETICAL for all four; warp drive SPECULATIVE | ☐ |
| 2.6 | Generation ships: THEORETICAL or SPECULATIVE | **Revised 2026-12-16: SPECULATIVE recommended, NEEDS OWNER APPROVAL** (§2.0c, P3). Earlier: THEORETICAL (H8) | The population model is an engineering and social model of one part of the problem, not physical theory; the ship is a hypothetical future vehicle | THEORETICAL | ☐ |
| 2.7 | Both experiences: SPECULATIVE (one required label each) | **RECOMMENDED** | Each experience as a whole explores untestable or speculative ideas; nodes and craft show their own labels inside. Matches spec §19.4 | THEORETICAL | ☐ |

### 2.3 Futuristic spacecraft hierarchy

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 3.1 | Hub plus **five** child topics: `light-sail-probes`, `antimatter-propulsion`, `generation-ships`, `warp-drive`, `time-dilation` | **NEEDS OWNER APPROVAL** (changes the earlier eight; the hub becomes an ESTABLISHED entry topic, H5; the children are unchanged, H8) | It keeps the area about extraordinary journeys and technologies, not a mission catalogue. Each child has a distinct tier or label, and enough sourced material for its own page | The earlier eight (adds Voyager 1, Parker, IKAROS); or hub-and-cards only, with no children | ☐ |
| 3.2 | Voyager 1, Parker Solar Probe and IKAROS as child topics of this set | **NOT RECOMMENDED** | They are the measuring stick, not the subject; no six-section pages exist for them. They can become ordinary mission topics later through the content track | Make them topics now | ☐ |
| 3.3 | Name the Starshot topic by its concept: `light-sail-probes`, with Starshot as the reference design | **RECOMMENDED** | The programme is on hold; a concept-named topic stays true | `breakthrough-starshot` | ☐ |
| 3.4 | Wormhole travel: no new topic; link to batch-1 Wormholes | **RECOMMENDED** | Avoids duplication; spec P24 already splits "Theoretical for the idea; Speculative for travel" | A separate topic | ☐ |
| 3.5 | Draft the five child pages (six sections each) only after 3.1 is approved | **RECOMMENDED** | Only cards exist today | Draft now | ☐ |

### 2.4 Spacecraft classification tiers

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 4.1 | The four tier tests (futuristic-spacecraft.md Part B §1): a craft takes the first tier it passes | **RECOMMENDED** | The Visual Guide names the tiers but does not define them. The tests keep a mathematical solution out of the "design" tiers | Looser, descriptive tiers | ☐ |
| 4.2 | Visitor badge: "Speculative: it needs physics nobody knows to be possible, or technology far beyond any real design" | **RECOMMENDED** (applied) | The old badge ("depends on physics nobody knows") contradicted the placement of the near-light ship and intergalactic travel | The old wording, plus a separate fifth badge | ☐ |
| 4.3 | Read the Visual Guide's tier list as **categories, not a certainty ranking** | **NEEDS OWNER APPROVAL** | As a ranking, "proposed designs" would sit below "researched concepts", although a design has more engineering detail | A certainty ranking | ☐ |
| 4.4 | Placements: Voyager 1, Parker, IKAROS → Existing; light-sail probe → Proposed design (programme on hold); antimatter propulsion and generation ships → Researched concept; near-light crewed ship, faster than light, warp drive, wormhole travel, intergalactic travel → Speculative; time dilation and long-duration spaceflight → no tier | **RECOMMENDED** | Each passes the tests in 4.1 (reasons in Part B §2). No mathematical concept is in tiers 1 to 3 | Antimatter to tier 3 if a vehicle design (for example Frisbee 2003) is reviewed later | ☐ |
| 4.5 | Store the tier as data | **DEFERRED** (to the Vault or experience build) | There is no field for it; for now it is caption and asset-record text | A schema change now | ☐ |

### 2.5 Content that stays as hub sections

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 5.1 | Branching hub sections: the fiction panel (*Loki*); speculation (travel between realities); time travel | **RECOMMENDED** without time travel (revised by H4) | No evidence base for a page of their own (fiction, speculation), or deferred (time travel) | Child pages | ☐ |
| 5.2 | Spacecraft hub sections: today's record-breakers (Voyager 1, Parker, IKAROS); long-duration human spaceflight; near-light crewed ships; faster than light; intergalactic travel; the reality-check summary | **RECOMMENDED**, as sections of the ESTABLISHED entry topic (H5 to H7) | They frame the scale and the limits; they are not technologies with their own literature here | Child pages for near-light and long-duration spaceflight later | ☐ |

### 2.6 Experience concepts

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 6.1 | Restructure the Timeline Explorer around VIS-C7: a main path from the Big Bang page; three branches (A Many-Worlds, B bubble universes, C the twin journey); branch cards with premise and assumptions; comparison; "Return to main path" | **RECOMMENDED** (applied) | It implements a decision the owner already took. The earlier lesson-and-quiz design did not | The earlier seven-scene design (**NOT RECOMMENDED**: it conflicts with VIS-C7) | ☐ |
| 6.2 | Fiction appears only as the entry card, never as a branch | **NEEDS OWNER APPROVAL** | VIS-C7 distinguishes science and hypothetical scenarios; fiction as a branch would blur that. *Loki* stays the hook | Fiction as a fourth branch type, with its own style | ☐ |
| 6.3 | Branch C, the twin journey: the one branch you can leave and rejoin (established physics) | **NEEDS OWNER APPROVAL** | It gives "Return to main path" a true meaning, and turns the experience from "all unproven" into "here is what is real". It drives curiosity | Leave time dilation out of the experience | ☐ |
| 6.4 | Further "what if" counterfactual scenarios | **DEFERRED** (to scheduling) | Each needs its own researched premise and assumptions | Draft some now (scope growth) | ☐ |
| 6.5 | Timeline Explorer presentation: **Option A**, a flat diagram inside the shared observatory shell, entered through the portal; HTML twins; a static version | **NEEDS OWNER APPROVAL** | It is part of the "one coherent universe", while the diagram stays a diagram (branches are not places) | B: a pure 2D page (cheapest; outside the portal pattern). C: a 3D path through space (spec §19.4 proposal; most cinematic; risks presenting branches as places) | ☐ |
| 6.6 | Branch B's pull-back: 2D parallax first; 3D only if testing shows it teaches better | **RECOMMENDED** | The only point where depth may help | 3D from the start | ☐ |
| 6.7 | Beyond the Stars: five chapters (Hangar, Gap, Voyage, Inspection Bay, Race to Proxima); warp and wormhole inspection only; the new **energy ladder** in the Inspection Bay | **RECOMMENDED** | It meets SRS §2.2. The energy ladder shows *why* warp drives are not an engineering problem, using only published estimates | No Inspection Bay | ☐ |
| 6.8 | Rename the working title from "Journey Beyond the Stars" to "Beyond the Stars"; chapter 3 becomes "The Voyage" | **NEEDS OWNER APPROVAL** | "Journey" is the owner's name for L4 (continuous travel, not in Release 1). This experience is one L3 scene | Keep the name, with a note | ☐ |
| 6.9 | Companion: in the Timeline Explorer it marks the selected point, outside the diagram; in Beyond the Stars, only at the Hangar entrance, never aboard a craft | **NEEDS OWNER APPROVAL** | VIS-C5 allows it; placing it aboard a speculative vessel would imply the vessel carries people. Scheduling is Q-U | No companion in these experiences | ☐ |

**Would these experiences make visitors curious?**
- **The earlier Timeline Explorer mostly presented information:** a guided sort ending in a quiz.
- **The VIS-C7 structure invites exploration:** visitors open branches, compare them, try to cross and are stopped, then see the twin journey rejoin the path.
- **Beyond the Stars was already exploratory** in the Gap, the dual clock and Race to Proxima. Its weakest point, a static Inspection Bay, now has the energy ladder.
- **Both end with links to the topics**, never with a dead end.

### 2.7 Experience types

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 7.1 | Keep both types conceptual; add nothing to `APPROVED_TYPES` | **RECOMMENDED** | A type is added only together with an approved experience (`PLANET_VIEWER` only today) | — | ☐ |
| 7.2 | Conceptual type `WHAT_IF` for the Timeline Explorer (in place of `TIMELINE_EXPLORER`) | **NEEDS OWNER APPROVAL** | It matches the SRS wording ("What If scenarios") and VIS-C7; a later What If scenario could reuse it | `TIMELINE_EXPLORER` | ☐ |
| 7.3 | `SPACECRAFT_JOURNEY`, or one generic guided type for both | **DEFERRED** (to when one is approved) | Avoids naming in advance | — | ☐ |
| 7.4 | The scenario, branch and assumption records | **DEFERRED** (VIS-C8: an SRS amendment, a Blueprint amendment and the reviewed schema process) | Not designed | — | ☐ |
| 7.5 | Link each experience to its hub topic only (`experience_topic`) | **RECOMMENDED** | Each topic may have only one published experience; this keeps the children's slots free | Link the children too, so the experience appears on their pages | ☐ |

### 2.8 Visual direction

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 8.1 | Conceptual glass for speculative craft: translucent panels and thin `mist` edges over a construction grid; no glow, no ice; "Hypothetical" always shown | **RECOMMENDED** (the owner asked to keep it) | Fits spec §9 (no glowing outlines or neon) and keeps vehicles from looking real | A hologram style (**NOT RECOMMENDED**) | ☐ |
| 8.2 | Tier-coded rendering: existing craft matte and documentary (**no glossy product-hero look**); proposed designs with blueprint annotations; researched concepts as cutaways | **RECOMMENDED** | Spec §9 rejects glossy product-hero rendering; the tier shows in the rendering, not just the badge | — | ☐ |
| 8.3 | Lighting: one cold key light, a dark fill, one glow; no ice-coloured rim light | **RECOMMENDED** (applied) | Spec §4.3 (proposed) and §9; ice is the UI accent only | The earlier ice rim light | ☐ |
| 8.4 | Visual classes per the approved four-class model, with "Hypothetical" as a qualifier: multiverse and branch diagrams ◎; speculative vessels ○; real photographs ●. V1 fallbacks noted until the M6 migration | **RECOMMENDED** | Follows O1 to O7 and P24 | — | ☐ |
| 8.5 | Scene classes: Timeline Explorer ◎ + "Hypothetical"; Beyond the Stars ○ + "Hypothetical" (composite rule) | **RECOMMENDED** | R-1, R-2 | Beyond the Stars ◎, which the composite rule would forbid while speculative vessels are in the scene | ☐ |
| 8.6 | Fiction style: in-house storyboard art, no Marvel imagery, no dashed outline on class marks | **RECOMMENDED** | Copyright; Q-H and Q-M | — | ☐ |
| 8.7 | Starfield: a published catalogue subset where practical, otherwise captioned "Illustrative sky"; the catalogue choice is deferred | **RECOMMENDED** | Never random stars as the real sky; spec §4.2 | — | ☐ |
| 8.8 | Typography: IBM Plex Mono for annotations and Derived readouts, Inter for labels; labels as text, never colour alone; mobile bottom sheets; reduced motion opens the static version | **RECOMMENDED** | Spec §9; Visual Guide §7–§9 | — | ☐ |

### 2.9 Shared spacecraft asset strategy

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 9.1 | One canonical master per craft, linked through `topic_media` (`MODEL_3D`), with hero and mobile GLBs and one poster derived from it; reused by the Vault | **RECOMMENDED** | No private copies; labels travel with the asset. Hub-section craft link to the hub topic | Per-experience copies | ☐ |
| 9.2 | **No models, textures or masters in Git**; hosting resolved before integration; M8 S3/CloudFront by default | **RECOMMENDED** (corrected) | VIS-D19, O5. The earlier "static assets with the frontend" conflicted with it | An earlier hosting decision (Q-F) | ☐ |
| 9.3 | Visual class on `MODEL_3D` through the approved M6 migration; a tier field and dimension sources as data | **DEFERRED** (M6 migration plan; Vault build) | Approved in principle, not implemented | — | ☐ |

### 2.10 Source approval

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 10.1 | Approve 23 sources; approve 9 for listed claims only; hold 3; 5 not needed; 1 per batch 1 ([SOURCE-REGISTER.md](SOURCE-REGISTER.md) §5) | **NEEDS OWNER APPROVAL** | 31 are VERIFIED in Claude's review, but the database VERIFIED mark is the owner's, after reading | Approve source by source | ☐ |
| 10.2 | Keep Claude's review status separate from the database `VERIFIED` mark | **RECOMMENDED** | Your brief's definition of VERIFIED, and curation checklist §4, both hold | — | ☐ |
| 10.3 | Check the *Loki* premise by hand against an official synopsis | **NEEDS OWNER APPROVAL** (owner action) | marvel.com refuses automated access; **this blocks the fiction panel** | Drop the *Loki* name and keep a generic "stories" panel | ☐ |
| 10.4 | Visitor text no longer shows the 150 and 14,000 crew figures (citation-only) | **RECOMMENDED** (applied) | Never verified from another source's citation alone | Review the original studies and restore them | ☐ |
| 10.5 | Record SC-13 and SC-16 as PREPRINT; SC-10 as `DISPUTED` if it is ever seeded | **RECOMMENDED** | No journal version found; the dispute is in SC-11 | — | ☐ |

### 2.11 Relationship requirements

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 11.1 | Hub–child links stay as editorial "Explore further" text for now | **NOT RECOMMENDED** (revised by H10 and H12: the overview shows plain text, so these would never be links) | Every relationship edge needs both topics published and a VERIFIED source; an editorial grouping has no natural source | Relationship rows now | ☐ |
| 11.2 | A hub–child relationship type (for example `PART_OF`) and its source rule | **NOT RECOMMENDED** (revised by H10: use sourced conceptual edges; the relationship vocabulary stays DEFERRED) | It is new vocabulary and an architecture decision | Reuse `RELEVANT_TO` | ☐ |
| 11.3 | `RELEVANT_TO` edges to batch 1 (`futuristic-spacecraft` → `proxima-centauri-b`, `wormholes`, `fermi-paradox`; `branching-timelines` → `wormholes`; `cosmological-multiverse` → `big-bang`) | **DEFERRED**; revised by §2.0a (only edges with direct source support remain; `futuristic-spacecraft` is no longer a proposed slug) | `RELEVANT_TO` is itself only a batch-1 proposal; each edge needs a VERIFIED source and published topics | — | ☐ |
| 11.4 | Experience-to-topic links use `experience_topic`, never relationship edges | **RECOMMENDED** | That is how the model already works | — | ☐ |

### 2.12 Roadmap placement

| # | Decision | Claude recommendation | Reason | Alternatives | Owner approval |
|---|---|---|---|---|---|
| 12.1 | Both experiences stay in **Expansion: Later**, with no milestone | **RECOMMENDED** | SRS §12; VIS-C7; spec §19.5 | — | ☐ |
| 12.2 | The new topics (2 hubs plus 7 children) as ordinary atlas pages, in a **future content batch** after approval, not in M4 batch 1 | **NEEDS OWNER APPROVAL** | Spec §19.1 allows topics from every collection in Release 1 through the content track. They need no experience | Keep all topics for Expansion | ☐ |
| 12.3 | No milestone, date or roadmap change | **RECOMMENDED** | Not in scope | — | ☐ |

---

## 3. Already settled by documents or by owner decisions

| # | Settled point | Authority |
|---|---|---|
| D1 | Both areas use existing collections: Multiverse & Theoretical Physics (`multiverse-theory`); Future Spacecraft & Space Travel (`future-spacecraft`) | SRS §4; curation checklist §1 |
| D2 | Spacecraft Vault, propulsion lab, What If (including the branching timeline) and multiverse visualisations are **Later** | SRS §12; VIS-C7; spec §19.5 |
| D3 | No operational wormhole, warp drive or inter-universe vehicle; no full simulator or CAD tool | SRS §2.2 |
| D4 | Wormhole and multiverse scenes visibly hypothetical; four spacecraft tiers named; Asterion is fiction | Visual Guide §6 |
| D5 | The evidence label is on every view, never colour alone. Pictures carry one of four visual classes; "Hypothetical" is a qualifier, not a class | SRS FR-04; Visual Guide §14.1, §14.3 (four classes recorded there 16 December 2026; not yet committed) |
| D6 | Nothing 3D loads before Enter; reduced motion respected; rendering paused when hidden; no autoplay audio | Visual Guide §7–§10; VIS-C1, VIS-C2 |
| D7 | Stack: Three.js through React Three Fiber, plus GSAP; Anime.js optional only; no new dependency | SRS; Blueprint v0.3; owner, 2026-12-16 (Option A) |
| D8 | Experience rules: `PLANET_VIEWER` only; **one required evidence label per experience**; an experience may link to several topics; each topic has at most one PUBLISHED experience | `backend/seed/experiences/README.md`; V1 schema; `ExperienceBundleValidator` |
| D9 | Exactly one evidence label per topic | V1 `ck_topic_evidence_required` |
| D10 | Relationships: one stored direction; an inverse label; both topics PUBLISHED; a VERIFIED source and an explanation per edge | `backend/seed/relationships/README.md` |
| D11 | V1 `image_class` has three values, required on images and forbidden elsewhere. The approved model (O1 to O9) adds ILLUSTRATIVE, `visual_class` on video and models, `scene_class` and `scene_caption`, and one poster per portal experience, through a reviewed M6 migration | V1; spec §11 (in `stash@{0}`) |
| D12 | The owner marks a source VERIFIED after reading it; a DOI or archive entry is never enough | Curation checklist §4 |
| D13 | No Dragonfly or Titan; Asterion is later and fictional | Owner; Visual Guide §6 |
| D14 | The branching timeline: a later What If experience with a main timeline, branches, premise, assumptions, comparison and "Return to main path" | **VIS-C7** |
| D15 | Science in topic records; the scenario experience is a separate record | **VIS-C8** |
| D16 | The astronaut is a restrained companion. Outside the canvas it leaves the class unchanged; never on the poster | **VIS-C5, VIS-C9** |
| D17 | No large models, textures or audio in Git | **VIS-D19**, O5 |
| D18 | No dashed outline on visual-class marks | **Q-H, Q-M** |
| D19 | L4 "Journey" (continuous travel) is not in Release 1 | **K7**; FR-07 clarification |
| D20 | Rejected looks: neon, glossy product-hero rendering, rainbow gradients, glowing outlines | Spec §9 |

Points D14, D15 and D17 to D20 come from documents held only in `stash@{0}`. D11 (the approved model, apart from the video, 3D-model and audio parts from O5) and D16 are now also in the tracked Visual Guide §14.3 and §1.1, which are not yet committed (§1, finding 1).

---

## 4. Wording reviews (from the earlier review, still applied)

| # | Before | After | Meaning change |
|---|---|---|---|
| W1 | "The other streams cannot be visited or contacted" | "Nobody knows any way to visit another world, or even to send it a message. Testing whether the other worlds exist at all would need experiments far beyond anything we can foresee." | Slightly, towards the source (BT-01 §6 says "beyond foreseeable technology", not "impossible"). The visitor still learns that they can't visit |
| W2 | "scientists used particles of light to *imitate* how such a time loop might behave" | "…to *simulate* one theory of how such a time loop might behave. It was a model, not a time machine." | No change to the science; matches BT-10's own word and names it as one model |
| W3 | "It is the only approach with a published design that could reach another star within a human lifetime." | "Its designers published a detailed plan for reaching the nearest stars within a human lifetime, with a tiny probe, not with people." | Yes, deliberately: an unsupported uniqueness claim is removed (other probe designs exist, for example Project Daedalus, which was **not reviewed**) |
| W4 (new) | "In 2025 its leaders said the programme was on hold." | "In 2025 its executive director said the programme was on hold." | Narrower and accurate: one person said it, by e-mail (SC-25). The official page gives no status (SC-27) |

---

## 5. Proposed topic hierarchy (revised by the hub content-model review)

The **collection page** is the navigation hub. It is label-free and already exists. Every topic below is an ordinary topic, with one label that is true of everything that topic asserts (H1, H2).

*Amended 19 December 2026:* the owner clarified that Branching Timelines & Alternate Realities is a theoretical concept, not an ordinary topic (H3, see §2.0). Its line in the tree below is the 16 December proposal and is kept as history. Current direction: an ordinary topic labelled THEORETICAL, rescoped to the broader theoretical concept (scope approved 20 December 2026, H3-S, scope only; [branching-timelines.md Part B §1a](branching-timelines.md#1a-h3-as-clarified-on-19-december-2026-structure-and-label-assessment)). Many-Worlds and the Cosmological Multiverse stay separate topics (owner, 16 and 19 December 2026).

```
Multiverse & Theoretical Physics ........ collection page (navigation hub; no label; exists)
├── Branching Timelines & Alternate Realities ... NEW entry topic · SPECULATIVE (H3; time content out, H4; science summaries out, 2026-12-16)
│     sections: the idea · fiction panel · the line between stories and science · plain-text pointers to the science pages
│     Experience (Later): Branching Timeline Explorer · SPECULATIVE · scene ◎ + Hypothetical
├── Many-Worlds Interpretation .................. NEW topic · THEORETICAL
├── Cosmological Multiverse ..................... NEW topic · HYPOTHESIS recommended (pending owner decision, P2)
├── Wormholes ................................... REUSED from M4 batch 1 (proposed there) · THEORETICAL
└── Time Travel ................................. DEFERRED; material kept in branching-timelines.md Part B §4a

Future Spacecraft & Space Travel ........ collection page (navigation hub; no label; exists)
├── The Interstellar Gap: Humanity and the Limits of Space Travel (working title)
│     ........................................... NEW entry topic · ESTABLISHED (H5)
│     sections: achievements so far (incl. a year in space) · Voyager 1 · Parker Solar Probe · IKAROS ·
│               interstellar distances · the limits · near-light travel · faster than light ruled out ·
│               intergalactic distances
│     Experience (Later): Beyond the Stars · SPECULATIVE · scene ○ + Hypothetical
├── Light-sail probes (Starshot design) ..... NEW topic · SPECULATIVE recommended, was THEORETICAL (pending, P4) · tier: Proposed design (status disputed: on hold or paused)
├── Antimatter propulsion ................... NEW topic · SPECULATIVE recommended, was THEORETICAL (pending, P10) · tier: Researched concept
├── Generation ships ........................ NEW topic · SPECULATIVE recommended, was THEORETICAL (pending, P3) · tier: Researched concept
├── Warp drive .............................. NEW topic · THEORETICAL (physics concept) · tier: Speculative vehicle
└── Time dilation ........................... NEW topic · ESTABLISHED · no tier (physics) · this collection (H9)
```

- **Links** between topics are sourced conceptual relationships only (H10; §2.0a), never a navigation type. Wormhole travel is covered by the batch-1 **Wormholes** topic.

### 5a. Topic counts (exact; each topic counted once)

| Count | Number | Topics |
|---|---|---|
| **1. Existing topics** (published, or in a version-controlled seed, in these two collections) | **0** | `backend/seed/` holds only READMEs: no topic bundle exists for any collection. Databases were not inspected, so this is the version-controlled count |
| **2. Proposed new topics** (this folder) | **9** | Branching Timelines & Alternate Realities; Many-Worlds Interpretation; Cosmological Multiverse; The Interstellar Gap (working title); Light-sail probes; Antimatter propulsion; Generation ships; Warp drive; Time dilation |
| **3. Deferred topics** | **1** | Time Travel |
| **4. Reused from M4 batch 1** | **1** | Wormholes. It is itself a batch-1 **proposal**, not yet seeded or published |
| **5. Total distinct topics across both collections** | **10** in the proposed hierarchy (9 new plus 1 reused); **11** if the deferred Time Travel topic is counted | — |

**Unchanged by the refinement review (2026-12-16):** no topic was added, removed or deferred; only recommended labels changed.

**The earlier figure "9 topics" counted only the new topics.** It left out the reused Wormholes topic and the deferred Time Travel topic. **The published database count for these collections is 0.** Nothing here is created or published.

## 6. Unresolved scientific questions

| Area | Question |
|---|---|
| Quantum | Is Many-Worlds correct? How does probability work in it? |
| Cosmology | Did inflation happen? Is it eternal? Is space infinite? Can any multiverse idea be tested? |
| Time | Does physics forbid closed timelike curves? |
| Light sails | Can a gram-scale probe and sail survive laser launch and dust? Will Starshot's work continue elsewhere? |
| Antimatter | Can it be made and stored at useful scales? |
| Human spaceflight | What are the effects beyond about a year, and across generations? |
| Generation ships | What is a viable minimum crew? |
| Warp drives | Does macroscopic negative energy exist? Does the positive-energy claim (SC-10) survive SC-11? |
| Wormholes | Can one exist and stay open? |

---

## 7. Deferred until the Expansion roadmap

| Item | Why it waits |
|---|---|
| Building either experience | Later (D2) |
| Formalising `WHAT_IF` or `SPACECRAFT_JOURNEY` | Only with an approved experience (D8) |
| Scenario, branch and assumption records | VIS-C8: amendments and the reviewed schema process |
| A relationship-type vocabulary (no navigation type, H10) | An architecture decision; needed only when the first edges are proposed |
| `evidenceLabel` on related-topic and graph DTOs (H13); the hero's collection name as a link (H14); labels per claim (Q17, H16) | API and frontend changes; outside this documentation task |
| A `time-travel` topic; a long-duration spaceflight topic | After the hub decisions |
| Further counterfactual scenarios | Each needs research |
| Star catalogue and its licence; asset licences for NASA and JAXA models | Built with the experience |
| Tier and dimension-source fields; `visual_class` on models | M6 migration plan; Vault build |
| Hosting before M8 (Q-F) | M6 planning |
| Companion scheduling (Q-U) | M6 and M7 planning |
| Testing with visitors (Option A against B; 2D against 3D for Branch B) | Needs a prototype |
