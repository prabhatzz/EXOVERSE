# Content Audit: Future Exploration (PROPOSED)

**Status:** review report. First audit 2026-12-16; second audit after the decision review; **final audit 2026-12-16, after the final owner review; verdicts 1, 6, 9 and 10 revised by the hub content-model review (§3a), and updated after the owner's review was consolidated (§3b); refinement review 2026-12-16 (§3c).** It is documentation only and changes no code, schema, seed, collection, roadmap or frontend. **It does not claim that anything is ready to publish.**

**Note, 19 December 2026:** the owner clarified H3. Branching Timelines & Alternate Realities is a theoretical concept, not an ordinary SPECULATIVE topic, and Many-Worlds and the Cosmological Multiverse are separate dedicated topics. The findings below about the SPECULATIVE A1 and the hub are dated audit results for the 16 December drafts, not the current decision. See [branching-timelines.md Part B §1a](branching-timelines.md#1a-h3-as-clarified-on-19-december-2026-structure-and-label-assessment).

**Scope:**
- [branching-timelines.md](branching-timelines.md): hub plus two child pages;
- [futuristic-spacecraft.md](futuristic-spacecraft.md): the entry-topic draft (A0, added 2026-12-16) plus eleven concept cards;
- both experience proposals;
- [SOURCE-REGISTER.md](SOURCE-REGISTER.md).

**Method:**
- every visitor sentence re-checked against its source's saved full text or page (not against earlier notes);
- every proposal checked against the authoritative documents and the owner's recorded decisions, including the Visual and Interaction Specification held in `stash@{0}`;
- the M4 batch-1 readability script.

**Verdicts:**

| Verdict | Meaning |
|---|---|
| **READY FOR OWNER APPROVAL** | Fit for the owner to decide on now |
| **NEEDS REVISION** | Work remains before approval makes sense |
| **BLOCKED BY RESEARCH** | A missing check prevents approval of that part |

---

## 1. Verdicts by area

| Area | Branching timelines | Futuristic spacecraft | Why |
|---|---|---|---|
| **1. Scientific accuracy** | READY FOR OWNER APPROVAL | READY FOR OWNER APPROVAL (**revised 2026-12-16:** entry-topic draft A0 written; Card 3 status corrected) | The sentences stand: nine corrections (§4); no claim overstates its source; every number has a source and a unit, or is marked Derived.<br>**Branching:** with the time sections removed from the visitor text, SPECULATIVE is now true of everything the entry topic asserts (§3b).<br>**Branching (2026-12-16):** A1 now covers only the speculative idea; the Many-Worlds and Cosmological Multiverse summaries are out (§3c).<br>**Spacecraft (2026-12-16):** draft A0 states only the measured gap, the three craft, a year in space and the physical limits, so ESTABLISHED is true of it. The labels of three engineering topics are pending (§3c) |
| **2. Source traceability** | **BLOCKED BY RESEARCH** (fiction panel only) | READY FOR OWNER APPROVAL | 32 of 42 sources VERIFIED in Claude's review (SC-28 added for attributed statements only; no status raised). The *Loki* premise (F-01) is unchecked. Everything else is traced claim by claim |
| **3. Beginner friendliness** | READY FOR OWNER APPROVAL | READY FOR OWNER APPROVAL | Every term defined on first use; analogies (river, boiling water, moving walkway); no prior physics assumed |
| **4. Readability** | READY FOR OWNER APPROVAL | READY FOR OWNER APPROVAL | US grade 5.0 to 7.1; average sentences 7.8 to 10.9 words (§2) |
| **5. Storytelling** | READY FOR OWNER APPROVAL | READY FOR OWNER APPROVAL | Hooks on every page; the journey runs from familiar (*Loki*, Voyager) to strange to honest |
| **6. Topic hierarchy** | READY FOR OWNER APPROVAL | **NEEDS REVISION** | The hierarchy is consolidated: collection pages as hubs; 9 new topics, 1 reused, 1 deferred (DECISION-REVIEW §5a). Spacecraft: **none of the five technology and physics pages is drafted yet**. The entry topic's text is now drafted (A0) |
| **7. Visual consistency** | READY FOR OWNER APPROVAL | READY FOR OWNER APPROVAL | Now aligned with the owner's four-class model, lighting, rejected looks and the companion rules. Depends on documents still held in `stash@{0}` |
| **8. Experience quality** | READY FOR OWNER APPROVAL | READY FOR OWNER APPROVAL | The Timeline Explorer is restructured to VIS-C7. Beyond the Stars gains the energy ladder. Both now invite exploration rather than only presenting (§3) |
| **9. Architectural compatibility** | READY FOR OWNER APPROVAL | READY FOR OWNER APPROVAL | Re-checked against the code (§3a). Two earlier claims were wrong and are corrected: related-topic links show no label, and the overview cannot hold links or badges. The recommended model needs **no schema or API change**. Types stay conceptual; experience labels chosen; scene classes and posters planned; assets outside Git; no Expansion work pulled forward |
| **10. Remaining gaps** | **BLOCKED BY RESEARCH** (*Loki*) | NEEDS REVISION (the five topic pages) | §5 |

---

## 2. Readability (final)

The script uses an approximate syllable counter, so treat the numbers as a guide.

| Text | Words | Average sentence length | Flesch–Kincaid grade | Words of 3+ syllables |
|---|---|---|---|---|
| Timelines entry topic (A1), rescoped 2026-12-16 | 358 (was 491; 631 before the time sections moved out) | 10.8 | 7.1 | 15.1% |
| Many-Worlds (A2) | 296 | 9.9 | 7.1 | 14.9% |
| Cosmological Multiverse (A3) | 309 | 10.0 | 5.9 | 13.3% |
| Spacecraft entry topic, draft A0 (2026-12-16) | 657 | 10.9 | 5.3 | 8.4% |
| Spacecraft hub (superseded; kept in futuristic-spacecraft.md §9) | 591 | 9.1 | 5.0 | 9.1% |
| Spacecraft cards (11, total; before the Card 3 corrections) | 1,658 | 7.8 | 5.0 | 10.7% |
| Card 3 (light sails), corrected 2026-12-16 | 259 | 10.8 | 5.8 | 8.5% |

The small increases since the last audit come from precision corrections (for example the Tegmark condition), not from padding. No text was cut or added to hit a word count.

---

## 3. Critical review: what was weak, and what changed

| Question the owner asked | Finding | Action |
|---|---|---|
| Is the branching hub interesting enough to be a flagship topic? | Yes. The hook ("What if every choice split the world in two?") and the honest twist ("none of them gives us a way to visit the other side") work. Its real job is to send visitors on to the science | Kept; the reason for the hub is now stated (the atlas invariant, search entry) |
| Does it need prior physics knowledge? | No. "Quantum physics", "interpretation", "cosmology" and "inflation" are explained where they first appear | — |
| Is fiction against science unmistakable? | On the pages, yes. In the earlier experience, fiction was one of the branches, which blurred it | Fiction is now an entry card only (decision 6.2) |
| Are the child topics needed? | Yes: different kinds of claim, different labels, different literature | — |
| Is anything repeated unnecessarily? | Light repetition only: each page states "no other world has been observed", because each page must stand alone | Kept on purpose |
| Are the labels appropriate? | Mostly. Cosmological Multiverse (HYPOTHESIS) and generation ships are close calls | Raised as owner decisions 2.3 and 2.6 |
| Does the journey build curiosity? | The pages do. The **earlier experience mostly presented information** (a guided sort ending in a quiz) | Restructured around VIS-C7: open, compare, try to cross, return. The twin journey is the one branch that really rejoins |
| Does the spacecraft area match the vision? | Partly. **Three of the eight proposed child topics were real missions**, turning it towards a catalogue | Five technology-focused children; the record-breakers stay as the measuring stick |
| Is any mathematical concept presented as a design? | No. But the Speculative badge's definition did not match the tier rules | Badge corrected; rule 6 added ("a mathematical solution is never a vehicle design") |

---

## 3a. Hub content-model review (16 December 2026)

The full review is in [DECISION-REVIEW.md](DECISION-REVIEW.md) §1a, with decisions H1 to H18 in §2.0.

| Finding | Evidence | Consequence |
|---|---|---|
| A topic has exactly one required label, and nothing labels a section or a sentence | V1 `ck_topic_evidence_required`; checklist §2 | A hub that mixes evidence levels cannot carry an honest single label |
| The collection page already works as a label-free navigation page | V1 `category`; `GET /api/v1/topics?category=`; `CollectionFilter.tsx` | No label-free hub topic and no schema change is needed |
| The overview is plain text | `TopicPage.tsx` | The drafts' "(Theoretical)" markers and "Explore further" lists would show as plain words |
| Related-topic links and graph nodes carry no label | `RelatedTopicDto`; `GraphNodeDto` | An earlier claim in futuristic-spacecraft.md was wrong; now corrected |
| Branching hub: SPECULATIVE is true of its core but not of its time section | Visitor text A1 | Rescope it: the time section moves out (H3, H4) |
| Spacecraft hub: its own text is mostly Observed or Established | Visitor hub text | Recommended: ESTABLISHED, with a name that matches (H5) |
| The tier badge "Speculative" is the same word as an evidence label | Part B §1 | Distinct tier wording is recommended (H15) |

**Recommendation:** option D. The collection page is the navigation hub, and each entry topic is rescoped so that its one label is true of everything it asserts. The visitor text is **not** rewritten yet: it is rewritten only after the owner decides H3 and H5.

## 3b. Consolidation of the owner's review (16 December 2026)

**Direction:** *Collections organise exploration. Topics explain scientific subjects. Evidence labels describe the topic, not the collection.* It is recorded as recommendations in DECISION-REVIEW §2.0. Every approval cell is still ☐.

| Check | Result |
|---|---|
| Every topic has one appropriate label | Yes. Ten topics in the hierarchy, each with one label true of its own subject. Cosmological Multiverse, generation ships and light-sail probes are marked "pending" |
| Collection pages are the navigation hubs | Yes. No label-free topic and no container topic |
| Topic count | 0 existing (version-controlled seeds) · 9 new · 1 reused (Wormholes, itself a batch-1 proposal) · 1 deferred · 10 distinct (11 with the deferred one) (DECISION-REVIEW §5a). The earlier "9" counted the new topics only |
| Time content | Removed from the branching visitor text (H4) and preserved word for word in branching-timelines.md, Part B §4a |
| Visitor text against the product | The overview is plain paragraphs: no Markdown, links or badges. The changes needed are listed, not yet applied (branching-timelines.md §8; futuristic-spacecraft.md §8) |
| Relationship sources | 16 edges checked against the sources' saved full texts: 10 directly supported, 2 partly, 4 with no direct source (DECISION-REVIEW §2.0a). **No source status was changed** |
| Experiences | Both remain Expansion: Later (H18) |

## 3c. Refinement review (16 December 2026)

| Check | Result |
|---|---|
| Branching A1 mixes no other topic's content | **Yes, after the rescope.** The Many-Worlds and Cosmological Multiverse summaries, their inline labels and the testability debate are out (kept word for word in branching-timelines.md §4b). A1 names the two pages once, in plain text. Time material stays in §4a. No Time Travel topic was created |
| Every A1 claim is traced | Yes (branching-timelines.md §3; rows for moved text marked *Moved*) |
| Light-sail label | **Reviewed:** demonstrated technology, proposed engineering and theory separated (futuristic-spacecraft.md §2b). THEORETICAL is not justified for an engineering proposal; SPECULATIVE is recommended. **Owner decision (P4)** |
| Consistency of other labels | The same test gives SPECULATIVE for antimatter propulsion and generation ships, and leaves warp drive THEORETICAL. **Owner decisions (P3, P10)** |
| Starshot status | Not overstated. Card 3 and A0 never imply the mission is operational. Both secondary accounts (SC-25; SC-28, new) are reported, attributed, with their disagreement kept. No official statement was found |
| Interstellar Gap wording | Draft A0 states only measured, observed or established claims, plus established limits; the ideas are named in plain text only |
| Preprints | SC-13 and SC-16 stay preprints. SC-16's arXiv copy is in JBIS layout, but its citation is unconfirmed (inconsistent volume, no page numbers) |
| Relationship edges | Reassessed: 11 direct (branching ↔ Cosmological Multiverse moved from partial to direct, for a narrow, attributed explanation; owner's decision); 1 partial (interstellar gap ↔ wormholes, recommended excluded); 4 unsupported (still excluded). The warp ↔ interstellar-gap note was corrected: SC-08 does name "hyper-fast interstellar travel" as a possibility not ruled out |
| Source statuses | No existing status was raised; one source added (SC-28) |
| Owner decisions | All pending; set out one by one in DECISION-REVIEW §2.0c (P1 to P10) |

## 4. Corrections made

### 4.1 In the final review

| # | Where | Before | After | Why |
|---|---|---|---|---|
| F1 | Cosmological Multiverse; hub summary | "if space goes on forever" | "…and is filled with matter much as it is near us" | Tegmark's Level I needs both conditions (BT-05) |
| F2 | Cosmological Multiverse | "In some versions, this ballooning never stops" | "In many versions" | Guth: inflation is "generically eternal" (BT-06) |
| F3 | Timelines hub | GPS "has to correct for it" | "…for relativity's effects on its clocks" | GPS corrects for speed and gravity effects together (X-02) |
| F4 | Spacecraft Card 3 | "its leaders said" | "its executive director said" | One person said it, by e-mail (SC-25) |
| F5 | Spacecraft Card 3 | lasers on "for a few minutes" | "for about ten minutes" | SC-06: 9 minutes; SC-05: about 10 minutes |
| F6 | Spacecraft hub badge | "Speculative: it depends on physics nobody knows to be possible" | "…or technology far beyond any real design" | The old badge contradicted the placement of the near-light ship and intergalactic travel |
| F7 | Spacecraft hub | "There are only three ways" | "Broadly, there are three ways" | An absolute that no source states |
| F8 | Spacecraft Card 7 | "the only way… to reach other stars within a human lifetime" | "For people, the only way… to reach even the nearest stars within a lifetime" | The uncrewed light-sail probe also reaches them within a lifetime |
| F9 | Spacecraft Card 11 | "multiplied by about a million" | "about 600,000 times greater" | Derived: 2.5 million ÷ 4.22 ≈ 592,000 |
| F10 | Spacecraft Card 5 | "from about 150 people to about 14,000" | "Earlier studies, which it cites, had suggested very different numbers" | The figures were only cited by SC-16, never reviewed at their source |
| F11 | Beyond the Stars, success criteria | "light-sail probes are the most concrete plan" | "have a detailed published plan" | The same unsupported superlative as W3 |
| F12 | Both topic files; both experiences | Image classes as three values; "hypothetical" treated as a missing class | The four-class model, with "Hypothetical" as a qualifier and V1 fallbacks | Visual Guide §14.3; the owner's O1 to O7 |
| F13 | Beyond the Stars, asset delivery | "Served as static assets with the frontend" | No models or textures in Git; hosting before integration | VIS-D19 |
| F14 | Beyond the Stars, lighting | "a soft ice-blue rim light" | One cold key light, a dark fill, one glow | Ice is the UI accent only; spec §4.3 and §9 |
| F15 | Timeline Explorer | A seven-scene sorting lesson; fiction as a branch | Main path, three branches, premise and assumptions, comparison, "Return to main path"; fiction as an entry card | VIS-C7, VIS-C8 |
| F16 | Timeline Explorer, main path | A "Stars and galaxies" node | Removed; only nodes the Big Bang page sources | The node had no source |

### 4.2 From the earlier reviews (still applied)

| # | Change |
|---|---|
| C1 to C3 | Wordings W1 to W3 (DECISION-REVIEW §4) |
| C4 | Starshot's on-hold status added |
| C5, C6 | "Real spacecraft" badge; Card 2 is "Human research (not a vehicle)" |
| C7 | The spread of crew estimates (now reworded by F10) |
| C8 | The unread SC-20 claim removed |
| C9 | "One search", with no claim about later searches |
| C10 | A generic *Loki* premise until it is checked |
| C11 | The spacecraft hub label: SPECULATIVE recommended |

---

## 5. Remaining gaps

| Gap | Blocks | Next step |
|---|---|---|
| ***Loki* premise** (F-01) | The fiction panel and the experience's entry card | **An owner or manual check** against an official synopsis. Alternative: replace the name with a generic "stories" panel |
| **Five spacecraft child pages** | Those topics | Draft them after decision 3.1 |
| **Plain-text conversion of the visitor text** | Every entry topic and child page | Apply the change lists (branching-timelines.md §8; futuristic-spacecraft.md §8) after approval, following the batch-1 decision on storing the six sections (batch-1 README, item 8) |
| **Spacecraft entry text** (ESTABLISHED, working title) | That entry topic | **Drafted 2026-12-16 (A0).** Awaits H5 and the title decision |
| **Edges without a direct source** | Antimatter ↔ interstellar gap (needs Frisbee 2003); interstellar gap ↔ Proxima Centauri b; branching ↔ wormholes; interstellar gap ↔ Fermi paradox; and the partial interstellar gap ↔ wormholes (needs Morris & Thorne 1988) | Excluded. Find direct sources, or do not propose the edges (DECISION-REVIEW §2.0a) |
| **Three engineering-topic labels** | Light-sail probes, antimatter propulsion, generation ships | Owner decisions P3, P4, P10 |
| **JBIS citations of SC-13 and SC-16** (optional) | Nothing; both stay preprints | A person checks the JBIS archive |
| **Owner decisions** (DECISION-REVIEW §2) | Every topic and experience | The owner's sign-off |
| **Uncommitted specification** | Nothing directly, but the visual and architecture alignment cites it | The owner decides when to restore and commit `stash@{0}`'s documents |
| **Source approval** | Every page | The owner reads and marks VERIFIED (curation checklist §4) |
| Earlier crew estimates (optional) | Nothing now | Review Moore and Smith to restore the figures |
| Morris & Thorne (batch 1 only) | Batch-1 Wormholes | Not this folder: BT-09 and SC-08 now carry these claims here |

---

## 6. Recommendations (not applied)

1. **A shared glossary** for the terms these pages share with batch 1: light-year, wormhole, exotic matter, spacetime, quantum, interpretation.
2. **Comprehension checks with visitors**, once prototypes exist:
   - "Is the *Loki* timeline real?" (no)
   - "Can you visit another Many-Worlds branch?" (no known way)
   - "Can a warp drive be built?" (not known; it needs physics never found)
   - "Is time dilation real?" (yes)
3. **Test Option A against Option B** for the Timeline Explorer, and 2D against 3D for Branch B, before committing to WebGL.
4. **A textbook source** for the light-speed limit, to replace the old NASA Q&A (SC-24) over time.
5. **Feed the batch-1 Wormholes review:** BT-09 and SC-08 could carry its exotic-matter sentence too. This folder does not modify batch 1.
