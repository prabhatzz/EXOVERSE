# Visitor Experience Content Audit: M4 Content Batch 1

**Status:** review report, 2026-12-15. It is documentation only and changes no code, schema, seed data or frontend.
**Scope:** the visitor text (Part A) of the nine batch dossiers in this folder, and the content approach behind it.
**Question:** can someone with no science background use this content, and what would the website need to do the rest of the job?

---

## 1. Verdict

**The text is suitable for zero-knowledge visitors. The website is not yet ready to deliver it.**

- **The text works.** Every page opens with a hook. Each one explains its key terms the first time they appear, uses everyday comparisons, and keeps known and unknown apart. No page reads like a paper.
- **The website can't yet deliver it.** Three gaps can't be closed by writing:
  1. The six-section structure has nowhere to live in the database.
  2. With nine topics, the "Explore further" paths are short.
  3. The page has no component for definitions, certainty or fiction.

  Sections 5 and 6 list these gaps. None is fixed here.

---

## 2. Method

1. **Read the requirements.** I read every Part A against the SRS v2.0 content rules (FR-03 known/unknown, FR-04 labels, FR-08 image class) and the UI/UX "Visitor-First Topic Pages" principle ("Simple by default. Scientific depth on demand.").
2. **Applied the ten quality questions.** The scorecard is in section 4.
3. **Checked every claim.** Each sentence in Part A is traced in its dossier's Part B §3 "Visitor-text claim check", using these types:

   | Type | Meaning |
   |---|---|
   | S | sourced |
   | C | candidate-only |
   | D | derived |
   | A | analogy |
   | T | term definition |
   | G | general background |
   | E | editorial framing |
   | F | fiction |

4. **Measured readability** with a small script (section 3). The numbers are a rough guide, not a target.

---

## 3. Readability measurements

The script works on Part A text, with headings and links stripped. Its syllable counter is approximate, so treat the numbers as a guide. "Before" is the Part A that existed before this pass.

| Topic | Words (before → after) | Average sentence length | Flesch–Kincaid grade | Words of 3+ syllables |
|---|---|---|---|---|
| TRAPPIST-1 | 211 → 297 | 10.6 → 10.6 | 3.5 → 3.9 | 1.9% → 4.7% |
| TRAPPIST-1e | 255 → 343 | 9.4 → 9.0 | 4.0 → 4.0 | 4.7% → 6.7% |
| Proxima Centauri b | 297 → 319 | 9.6 → 8.9 | 4.3 → 4.1 | 6.4% → 6.6% |
| K2-18 b | 370 → 395 | 10.3 → 10.1 | 4.6 → 4.9 | 7.3% → 7.8% |
| Dark matter | 345 → 371 | 9.9 → 9.8 | 5.5 → 5.2 | 11.6% → 11.1% |
| Fermi paradox | 308 → 314 | 10.6 → 9.8 | 5.7 → 5.4 | 10.4% → 10.2% |
| M87\* | 317 → 351 | 11.3 → 12.1 | 5.1 → 5.5 | 7.9% → 8.5% |
| Wormholes | 516 → 515 | 10.5 → 10.7 | 6.0 → 6.3 | 9.7% → 10.3% |
| Big Bang | 347 → 335 | 10.5 → 10.8 | 6.5 → 6.7 | 12.4% → 12.2% |

**What this shows:**
- **The earlier text was already plain.** This pass did not make sentences shorter. It made the pages *clearer*: it defined terms, added hooks and analogies, separated the star's story from the planet's, and brought the TRAPPIST-1e atmosphere result up to date. That is why the two TRAPPIST pages grew.
- **The reading level is about right.** A grade of about 4 to 7 suits a general audience.
- **The Big Bang and Wormholes pages measure hardest,** because their subject words are long ("inflation", "entanglement", "spacetime"). Each of those words is defined where it first appears.
- **The pages are short.** No page is above about 520 words; at an ordinary reading pace, each takes about two minutes to read.

---

## 4. Scorecard: the ten quality questions

Key:
- ✔ = passes;
- ◐ = passes with a note (the note is in section 5);
- ✘ = fails.

| # | Question | T-1 | T-1e | Prox b | K2-18 b | DM | Fermi | M87\* | Worm | BB |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Understandable with zero astronomy knowledge? | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ◐ | ◐ |
| 2 | Does the introduction explain the concept immediately? | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| 3 | Creates curiosity? | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| 4 | Natural, easy language? | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| 5 | Scientific terms explained? | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ◐ |
| 6 | Concise paragraphs? | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ◐ | ✔ |
| 7 | No unnecessary repetition? | ✔ | ✔ | ◐ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| 8 | Science and speculation clearly separated? | ✔ | ✔ | ✔ | ✔ | ✔ | ◐ | ✔ | ✔ | ✔ |
| 9 | Every factual claim supported? | ◐ | ◐ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| 10 | Encourages exploring another topic? | ✔ | ✔ | ✔ | ✔ | ◐ | ◐ | ✔ | ◐ | ◐ |

Column key:

| Column | Topic |
|---|---|
| T-1 | TRAPPIST-1 |
| T-1e | TRAPPIST-1e |
| Prox b | Proxima Centauri b |
| DM | Dark matter |
| Worm | Wormholes |
| BB | Big Bang |

**Fixed during this audit:** the M87\* page gave the mass "6.5 billion Suns" three times: in the hook, in "Why is it fascinating?" and in "What do we know?". The middle one was removed, so the number now appears in the hook and the facts list only. Its claim-check row is unchanged.

---

## 5. Findings

### 5.1 Text-level notes (the ◐ marks)

| # | Topic | Note | Recommendation |
|---|---|---|---|
| T1 | TRAPPIST-1, TRAPPIST-1e | **Question 9.** The atmosphere and star-flicker statements rest on candidate sources C1 to C3 (abstract level, **not approved**). The claim checks mark them as C. | Publish these sentences only after C1 to C3 are approved. Otherwise fall back to the pre-Webb wording, which is kept in each dossier's Part B. |
| T2 | Big Bang | **Question 5.** "Dark energy" appears in "What don't we know?" but is never explained. | Add a short sourced definition, or drop the words "and dark energy" until a Dark energy topic exists. **Owner choice. Not changed here.** |
| T3 | Big Bang | **Question 1.** "Inflation" and "primordial gravitational waves" are a lot for one paragraph. | Acceptable, because both terms are explained. Lead with them in the collapsed "Explore the Science" section rather than adding more text. |
| T4 | Wormholes | **Questions 1 and 6.** "How does it work?" has five sub-parts: spacetime, paper fold, exotic matter, entanglement, quantum computer. It is the longest page. | Keep the first three on the page and move entanglement and the 2022 simulation into "Explore the Science". This is the cheapest cut that keeps the honesty notes. **Owner choice.** |
| T5 | Proxima b | **Question 7.** "More than four years" appears in two sections. | Kept: the second mention reframes the distance as a travel problem. Revisit if it reads as repetition on screen. |
| T6 | Fermi paradox | **Question 8.** The page uses the word **speculation** in bold, and Exoverse also has an evidence label called *Speculative*. A visitor may read them as the same thing. | Unbold it, or say "guesses". Decide together with the topic's evidence label (README owner decision). |
| T7 | Dark matter, Fermi, Wormholes, Big Bang | **Question 10.** Each has only one "Explore further" link, because links may only point to topics that exist. | The fix is more topics and approved relationships, not more text. See 5.2, G2. |

### 5.2 Gaps the text cannot close

| # | Gap | Why it matters to a zero-knowledge visitor | Where it is tracked |
|---|---|---|---|
| G1 | **There is no storage for the six sections.** `topic` has only `short_description` (500 characters) and `long_description` (one text field). Nowhere stores "What we know" and "What we don't know" separately. | FR-03 requires known and unknown to be shown apart. Squashed into one block of text, the most useful part for a beginner, what is certain and what is not, loses its shape. | Blueprint open question Q17 and the README owner decisions. **Needs an owner decision. No schema change is proposed here.** |
| G2 | **The graph is thin.** Nine topics and six proposed relationships. | Visitors are meant to start from a simple question and keep going. With one outgoing link, several pages are dead ends. | README relationships table. Future topics are proposals only (README "Future exploration vision"). |
| G3 | **Terms are defined again on every page.** "Exoplanet" is explained three times, "red dwarf" twice and the light "fingerprint" twice. | This is right for standalone pages (visitors arrive from search), but tiring when reading in sequence. | It needs a site-level answer (6.1). The text stays as is. |
| G4 | **Certainty depends on words alone.** Phrases like "no evidence either way" and "not a real wormhole" do the work. | A beginner skims. Without a visual cue, the difference between *Established* and *Hypothesis* is easy to miss. | Visual Guide; SRS FR-04 (label on every view). |
| G5 | **The fiction box is only a Markdown quote.** | The boundary between fiction and science is the product's central honesty rule. It needs a component that can't be mistaken for body text. | Wormholes Part A; README branching-timelines section. |
| G6 | **TRAPPIST-1 shows no distance.** The value is withheld pending source approval (README blocking findings). | "How far is it?" is a beginner's first question. | Owner decision on the distance source. |

---

## 6. Future website improvements (proposals only, not implemented)

These are ideas for the M7 frontend pass and later. Each needs normal milestone planning and approval. None changes Release 1 scope by being listed here.

### 6.1 Understanding

1. **A tap-to-define glossary.** Defined terms (exoplanet, light-year, red dwarf, spacetime, transit) would open a short definition on tap or focus, never on hover alone, so it works on touch screens and with the keyboard. The first mention on a page keeps its inline definition, so the page still works without the feature. *(Fixes G3.)*
2. **A certainty strip.** A small, consistent marker next to each "What we know" and "What we don't know" list. It would show the evidence label (FR-04), kept visually separate from the research status ("Under investigation"), and never merged into one score. *(Fixes G4.)*
3. **A fiction panel component.** A distinct, labelled panel ("In fiction") with its own styling, used only for fiction references (Loki, glowing portals). It must not reuse the styling of evidence labels. *(Fixes G5.)*
4. **"Explore the Science" as a real disclosure.** A collapsed section holding the exact values, uncertainties, units and sources that already sit in Part B. The beginner sees "about 1,800 times dimmer"; the curious visitor opens it and sees L = 0.000553 ± 0.000019 L☉, with its source.

### 6.2 Navigation and curiosity

5. **Question-led entry points.** Use the product-direction questions as doors into the graph: "Are we alone?" → Fermi paradox → K2-18 b; "Could a wormhole take me somewhere else?" → Wormholes → M87\*. These are only routes through existing topics; they don't create new content.
6. **"Next question" links.** Keep the current pattern, where each "Explore further" item is phrased as a question. It works well against question 10 and needs no new feature.
7. **Comparisons.** Proxima b, TRAPPIST-1e and K2-18 b are naturally compared (size, year length, starlight). A simple side-by-side card would teach more than three separate pages. Every number in it would come from the stored, sourced values.

### 6.3 Immersion (long-term, already flagged in the README)

8. **The TRAPPIST-1e planet viewer stays the M6 vertical slice** (`PLANET_VIEWER`). Its overlay should repeat the uncertainty: "bare rock *or* nitrogen-rich air". It must not render a confident surface.
9. **Journey experiences** ("Journey to the stars"; the futuristic-spacecraft themes; the wormhole visualisation). Each needs:
   - an approved experience type;
   - a respected one-experience-per-topic rule;
   - a visible visual class (the observation / visualisation / artist's impression distinction);
   - the SRS §2 rule that nothing operational is modelled for wormholes, warp drives or travel between universes.

   **The release of the wormhole experience is still an open conflict** (SRS R1 "may" against Blueprint v0.3 R2 "should").
10. **Sound off by default** (SRS FR-33), and reduced-motion fallbacks for every cinematic element.

### 6.4 Measurement

11. **Check comprehension with real visitors once pages exist.** For example, ask three questions after reading a page: "Has Webb found air on TRAPPIST-1e?", "Are wormholes real?", "Has K2-18 b got life?". All three correct answers are "no" or "not known". That is the honesty test that matters most, and readability scores can't measure it.

---

## 7. What this audit did not do

- **No frontend, backend, schema, seed or migration changes.** Nothing was published, and no new topics or relationships were added.
- **No new facts.** The only text change was deleting one repeated sentence on the M87\* page (section 4).
- **No sources approved.** C1 to C3 remain candidates.
