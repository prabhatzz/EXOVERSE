# Exoverse UI/UX Standards and Reference Library

## Purpose

This document records the UI/UX principles and external component resources to consult when designing and implementing the Exoverse frontend. These resources are references, not mandatory dependencies. Do not install a library merely because it appears in this list.

## Project skills

Use the skill that matches the work being performed:

- `.claude/skills/ux-motion/SKILL.md` — animation, transitions, hover/press feedback, menus, modals, toasts, drag interactions and other moving interfaces.
- `.claude/skills/ui-principles/SKILL.md` — layout stability, loading states, forms, validation, drag and drop, menus, modals, progress, carousels, scrolling and feedback.

For a screen involving both layout/interaction and motion, consult both skills. Apply only the principles relevant to the particular screen; do not animate for decoration alone.

## Visitor-First Topic Pages

**Status:** UX direction recorded for review. Documentation only: no component, API, DTO or schema is implemented by this section. It is a pending amendment to Visual Guide v2.0 section 5 and does not replace any requirement in SRS v2.0, Blueprint v0.4 or Visual Guide v2.0 (see "Authority and cross-references" below).

**Principle: Simple by default. Scientific depth on demand.**

Exoverse should feel like an interactive universe-exploration experience, not a scientific data catalogue. A visitor should be able to imagine a world, compare it with Earth and see how sure we are, without opening a measurement table. Exact values, uncertainty and references stay one deliberate step away.

All example sentences in this section are **illustrative wording, not approved scientific values**. They must never be copied into content without a backing, reviewed measurement.

### Topic-page hierarchy

| Order | Section | Notes |
| --- | --- | --- |
| 1 | Hero | Name, category, evidence label, research status chip, short hook |
| 2 | Imagine This World | Curated fact cards (planets and exoplanets); other categories use their own card set |
| 3 | Interactive Comparisons | Only comparisons the data supports |
| 4 | Primary visual / 3D experience | Existing cinematic experience with static fallback. From M6 (amended 12 December 2026, K4), a 3D experience appears here as a **portal**: a scene-derived poster, destination title, backend-supplied class mark and "Enter observatory", opening a full-bleed observatory whose state is in the URL |
| 5 | What we know / What remains unknown | Existing sections |
| 6 | Explore the Science | Collapsed by default; detailed measurements and provenance |
| 7 | Discovery and history | Existing section |
| 8 | Related topics | Existing section |
| 9 | Sources | Existing section |

```mermaid
flowchart TD
    A[Hero] --> B[Imagine This World]
    B --> C[Interactive Comparisons]
    C --> D[Primary visual / 3D experience]
    D --> E[What we know / What remains unknown]
    E --> F[Explore the Science - collapsed by default]
    F --> G[Discovery and history]
    G --> H[Related topics]
    H --> I[Sources]
```

The primary visual / 3D experience is retained, with its static fallback, between the visitor-friendly cards and comparisons and the "What we know" sections. It is not moved into Explore the Science. From M6 it is a portal rather than a live embedded viewer. Closing the observatory returns the visitor here with keyboard focus on "Enter observatory" (`Exoverse — Visual and Interaction Specification.md`, sections 4 and 5).

The reusable, category-aware topic template is unchanged. Sections are shown only when the topic has content for them. The basic visitor-facing page (hero, fact cards, what we know/unknown, sources) belongs to the topic-page work itself and is not deferred to M6 or M7.

### Imagine This World: fact-card rules

Applies primarily to planets and exoplanets. Aim for 3 to 6 strong cards by default; 4 to 8 is a flexible upper range, not a target. Fewer, well-supported cards are better than a full grid.

Possible fact categories (none is mandatory): distance from Earth and light-travel time; size compared with Earth, Neptune or Jupiter; planet type; length of its year; rotation and day/night; temperature; gravity; atmosphere; surface conditions; weather; interesting discoveries or unusual properties.

Each card contains, in this order:

1. A simple, engaging sentence (illustrative style: "A year here lasts just 6 Earth days." "You would experience less gravity than on Earth.").
2. A familiar comparison where it helps and is scientifically fair.
3. The exact value in smaller supporting text, with unit and, where it exists, uncertainty.
4. A simple **certainty indicator** (illustrative wording: Measured, Estimated, Model-based or Possible), derived from the existing `value_kind` and `evidence_label` classifications. It is not a stored field and not an approved classification.

Rules:

- **Publish only what is backed.** A card appears only when it rests on published, reviewed information. Never invent values and never fill an empty field with a guess.
- **Unknown versus missing.** "Not yet known" is shown only when a scientific source states that the property is unknown or unconstrained (illustrative: "Scientists have not yet confirmed whether this planet has a solid surface."). If the information is merely absent from our database, **omit the card**.
- **Concepts stay separate.** `value_kind` (measured, derived, estimated, theoretical, model-predicted) and the evidence label (Observed, Established, Theoretical, Hypothesis, Speculative) remain separate concepts, as do research status and image class. The certainty indicator is a visitor-friendly reading derived from the existing `value_kind` and `evidence_label` values. It is not a new independent confidence field or classification, none is approved, and it does not replace them. The mapping rules from existing fields to indicator wording are an open item (Blueprint Q17).
- **Honest words.** Do not say a planet "has" oceans, continents, forests, storms, a specific atmosphere or a surface unless a reviewed source supports it. Hypotheses and model results are worded as such ("may", "models suggest") and carry the Hypothesis label or the Model prediction mark (Visual Guide section 14).
- **Artist's impressions** are always labelled as such, never presented as photographs or as confirmed surface conditions.
- **No hover-only essentials.** The sentence, comparison and certainty indicator are visible without hover and work on touch and with a keyboard.

### Interactive comparison concepts

These are UX concepts only; none is implemented here.

| Concept | Behaviour | Scientific rules |
| --- | --- | --- |
| Size comparison | Planet beside Earth, Neptune and Jupiter | State when circles are to scale. Any planet image is labelled as an artist's impression (or the relevant visual class). Radius, not apparent look, drives the circle |
| Weight calculator | Visitor enters an Earth weight and sees the equivalent at the planet's reference level | Show only when gravity at a scientifically meaningful, documented reference level is available. Explain that mass and weight are not the same (mass is the same everywhere; weight depends on local gravity). State the reference level, assumptions and units. Hide it when meaningful gravity data is unavailable; never compute a surface weight for a planet with no meaningful solid surface unless a reference altitude or pressure level is defined and shown |
| Year and rotation | Two separate comparisons: how long the planet takes to orbit its star, and how long it takes to rotate | Orbital period is never described as rotation period. Show rotation only when it is known; do not assume tidal locking |
| Temperature | A temperature with a plain statement of what it represents | An equilibrium temperature is a calculated value, not a measured surface temperature, and is labelled as such (for example "Equilibrium temperature: a calculated estimate, not a measured surface temperature"). State the assumptions **given by the source of that specific value** (typically the assumed albedo, heat redistribution, and the star and orbit inputs used). If the source does not state them, say so; do not substitute generic assumptions. If Exoverse derives the value itself, store and show its inputs and formula. Do not compare it with Earth's surface temperature or imply it describes weather or habitability. Measured or model-based temperatures (for example an observed dayside brightness temperature) are a different quantity and are labelled with their own kind and source |

**Derived facts** (for example light-travel time, size ratio, gravity ratio, year ratio) must be traceable to their input measurements, sources, calculation rule and assumptions. They carry the Derived value kind. Visitor-friendly text is reviewed and must not drift from the underlying data (see "Future dependencies").

### Explore the Science

A section collapsed by default, with a clear heading and keyboard- and screen-reader-accessible disclosure. It preserves the existing scientific measurement model (SRS FR-31) and contains the items below. The existing measurement presentation rules in Technical Blueprint v0.3 §23, "Scientific data versioning and provenance" (particularly "How the page shows it without confusing anyone" and "Display rules"), remain applicable. These rules are retained as the inherited baseline in Blueprint v0.4, subject to its documented extensions.

- primary measurement and exact value, with unit and uncertainty;
- value kind and evidence label, shown separately;
- references and provenance;
- measurement count and agreement;
- "Studies differ" and "Updated" indicators where they apply;
- scientific limitations and explanations.

Rules: never average conflicting measurements and never silently replace one study with another. The normal visitor does not need to open this section to understand the planet. The multi-source measurement comparison panel stays on its existing roadmap milestone and is not pulled forward by this direction.

### Normal visitor experience versus scientific depth

| | Normal visitor experience | Explore the Science |
| --- | --- | --- |
| Goal | Imagine and understand the world | Inspect, verify and cite |
| Language | Plain sentences and familiar comparisons | Exact terms, symbols and units |
| Numbers | Rounded or comparative, exact value as small supporting text | Full value, unit, uncertainty |
| Certainty | Simple indicator on each card | Value kind, evidence label, research status, separate |
| Provenance | Sources section | Per-measurement references, dataset, dates |
| Disagreement | Not required reading | "Studies differ", measurement count, agreement |
| Default state | Visible | Collapsed |

### Category awareness

"Imagine This World" is for planets and exoplanets. Other categories receive a suitable card set; they are not forced into planet-specific facts. These are concept-level suggestions, to be refined when each category's content exists.

| Category | Possible card concepts |
| --- | --- |
| Stars | Distance and light-travel time, size compared with the Sun, colour/temperature class, age or life stage where known, known planets |
| Black holes | Mass compared with the Sun, size of the event horizon, what is observed versus modelled, how it was detected |
| Missions and spacecraft | What it did or does, launch and key dates, destination, status (existing, concept, proposed, speculative), key results |
| Scientific theories and cosmic mysteries | The question in one sentence, what is observed, what is theoretical, what is unknown, why it matters |

### Future dependencies (not implemented)

Checked against the current code on this date: `TopicDetailDto` provides `hook`, `overview`, `keyProperties`, `discoveryTimeline`, `sources` and an empty `MediaDto` placeholder. It has no curated-fact content and no image class. A future implementation will need the following, each requiring its own approval, schema or API decision and milestone placement:

1. **Structured curated facts per topic**: fact type, visitor-friendly sentence, comparison reference and assumptions. Any confidence wording is derived from the backing measurement's existing `value_kind` and `evidence_label`; a new independent confidence field is not proposed or approved.
2. **Link to the backing measurement**: each fact references the stored scientific measurement (or measurements) it depends on.
3. **Visual classification on `MediaDto`**: observed, scientific visualization, illustrative visualization or artist's impression, when media is introduced (SRS FR-08 requires a visual class; stored as `visual_class` from M6. Amended 12 December 2026).
4. **Reviewed reference constants** for Earth, Neptune and Jupiter (radius, mass or gravity, with sources and units).
5. **Source-of-truth rule**: a curated sentence is generated from, or validated against, its backing measurement so it cannot drift if the measurement changes; a changed measurement flags the fact for re-review.
6. **Authoring model**: whether facts are written by hand and reviewed, or generated from controlled templates with human review (open; Blueprint Q17).
7. **Reviewed derivation rules** for calculated comparisons, with stated assumptions and units.

Do not add schema, endpoints or DTO fields for these until they are approved and assigned to a milestone. AI-generated text, if ever proposed for facts, must be marked and reviewed before publication (SRS section 6.1).

### Roadmap alignment

- **Topic-page implementation work:** the basic visitor-facing page: hero, fact cards, what we know/unknown, Explore the Science disclosure, sources. Not deferred to M6 or M7. It is blocked only by Blueprint Q17 (see Future dependencies).
- **M6 and M7:** see the "Roadmap alignment" section at the end of this document, which holds the single entry for each, including the advanced interactive comparisons.
- Milestone numbers, dependencies and exit checks are unchanged. No new milestone is introduced.

### Authority and cross-references

SRS v2.0, Blueprint v0.4 and Visual Guide v2.0 remain authoritative and unchanged in their normative text. They carry short pending-amendment notes pointing here: Visual Guide section 5 (key facts), SRS section 5.1 (FR-03, FR-31) and section 6, and Blueprint section 8.4 (Q17). Fold this direction into the controlled documents at their next version.

## External reference resources

### React Bits

- Website: https://reactbits.dev/
- Use for: animated React components, visual backgrounds, card treatments, galleries, text effects and selected interactive details.
- Exoverse fit: consider for occasional atmospheric or expressive elements on the exploration experience. Keep effects subordinate to scientific content and navigation.
- Adoption note: inspect each component's implementation, dependencies, accessibility and performance before copying it.

### Watermelon UI

- Website: https://ui.watermelon.sh/
- Use for: React UI components, page sections, blocks, templates and layout inspiration.
- Exoverse fit: useful as a source of layout patterns and reusable starting points for landing pages and dashboard-like areas.
- Adoption note: adapt components to Exoverse design tokens and accessibility requirements rather than importing a complete visual system unchanged.

### Kokonut UI

- Website: https://kokonutui.com/
- Use for: open-source React components for AI chat and agent interfaces, plus supporting inputs, cards, buttons, navigation and feedback.
- Exoverse fit: particularly relevant to the future Astronomy Research Assistant experience.
- Adoption note: the current library is built around React, Tailwind CSS, Motion and shadcn/ui. Check compatibility with the frontend stack before adopting components. Defer AI-specific UI until the relevant Exoverse roadmap milestone.

### Apache ECharts

- Website: https://echarts.apache.org/en/
- Use for: interactive scientific charts, time series, scatter plots, heatmaps, graph/network views, maps and other data visualisations.
- Exoverse fit: a strong candidate for scientific measurements and data exploration where users need to inspect values, ranges, comparisons or trends.
- Adoption note: choose the chart type to fit the data and the scientific question. Preserve axis labels, units, uncertainty, provenance and accessible descriptions. ECharts GL is a separate extension for WebGL-based 3D charting; do not treat it as a replacement for a dedicated planetary 3D renderer.

### Anime.js

- Website: https://animejs.com/
- Use for: specialised JavaScript animation sequences, SVG animation and effects that are not well served by the primary UI motion approach.
- Exoverse fit: optional tool for a distinct, technically justified effect.
- Adoption note: avoid introducing a second animation engine for ordinary interface transitions. Check bundle cost, lifecycle cleanup, reduced-motion behaviour and interaction interruption before use.

### Motion Primitives

- Website: https://motion-primitives.com/
- Use for: reusable animated React components and interaction patterns built with Motion.
- Exoverse fit: a possible source for polished transitions, text treatments, menus, cards and other interface components.
- Adoption note: components are built with Motion and Tailwind CSS. Review styling and dependency requirements before integrating them; copy only the components that fit the existing design system.

### Bklit UI

- Website: https://ui.bklit.com/
- Documentation: https://bklit.com/docs/components
- Use for: prebuilt React chart components such as line, area, scatter, radar, heatmap, gauge, sankey and related data displays.
- Exoverse fit: consider when a ready-made chart component is more useful than implementing the visualisation directly with ECharts.
- Adoption note: review the licence of the exact asset being reused. The chart component source is described as MIT-licensed, while Bklit Studio is proprietary; do not assume the Studio itself can be copied or redistributed.

## Frontend adoption policy

1. Keep the Exoverse component system and design tokens as the source of truth. External libraries provide selected components or implementation references; they do not define the entire product design.
2. Prefer one primary motion approach for everyday UI. Avoid overlapping animation libraries unless a specific requirement justifies the additional dependency.
3. Do not add any of these libraries during backend-only milestones just to prepare for possible future use.
4. Before adopting a component, check its licence, dependencies, bundle impact, responsive behaviour, keyboard support, screen-reader behaviour, reduced-motion support and maintenance status.
5. Scientific visualisations must prioritise correctness and legibility over spectacle. Never distort values, hide uncertainty, imply unsupported precision or make essential labels available only through hover.
6. Keep animation purposeful, interruptible where appropriate, and respectful of `prefers-reduced-motion`.
7. Prefer native browser scrolling and controls unless a custom interaction provides a clear user benefit.
8. Re-evaluate current library documentation and package compatibility at the time of implementation; this reference list is not a promise that a package version or API will remain unchanged.

## Roadmap alignment

- **M3–M5:** Backend and data-platform work. These UX references are documentation only; do not add frontend dependencies as part of these backend milestones.
- **M6:** Apply the relevant layout, interaction, visualisation and motion standards when building the experience layer, including the advanced interactive comparisons (size, year and rotation, weight calculator, temperature reference) from "Visitor-First Topic Pages", subject to data availability.
- **M7:** Review polish, accessibility (including the Explore the Science disclosure semantics), reduced motion, responsiveness, performance and interaction consistency, including the fact cards and comparisons.
- **Future AI Assistant milestones:** Evaluate Kokonut UI and other assistant-oriented components when the assistant interface is in scope.

## Source links

- React Bits: https://reactbits.dev/
- Watermelon UI: https://ui.watermelon.sh/
- Kokonut UI: https://kokonutui.com/
- Apache ECharts: https://echarts.apache.org/en/
- Anime.js: https://animejs.com/
- Motion Primitives: https://motion-primitives.com/
- Bklit UI: https://ui.bklit.com/
