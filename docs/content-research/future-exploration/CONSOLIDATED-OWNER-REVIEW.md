# Exoverse | Consolidated owner review

16 December 2026, counts and IDs revalidated 17 December 2026, independently audited 18 December 2026 ([§10](#10-independent-audit-18-december-2026)) · **PENDING OWNER RESPONSE** · Decision aid only. No instruction to build, publish, seed, amend requirements or change a milestone.

## Start here — owner response template

Use `ID — APPROVE / MODIFY / REJECT / DEFER`. Copy any number of lines into ChatGPT. Replace the placeholders; use **one action per ID**. The following is a template, not a response.

```text
Batch: <optional name>
<ID> — APPROVE
<ID> — MODIFY — <exact replacement or chosen alternative>
<ID> — REJECT
<ID> — DEFER — <optional prerequisite or revisit point>
<source ID> — <action> — <version, passage and permitted claims; for MODIFY specify the change>
```

**APPROVE** accepts the proposal in the question, not Cursor's suggested rewrite. **MODIFY** must state the change. **REJECT** declines only that proposal, without selecting another. **DEFER** explicitly postpones it. For open questions supply the chosen value or wording; never infer one. A blank means **PENDING**, not DEFER.

**Rows resolved by existing authority.** H16a, H16b, H17 and B-X10 ask questions that a locked decision or a tracked requirement already answers, so no response to them could change anything. They stay visible in their tables with Cursor's advice, but the last column reads “Resolved by …” instead of a box. They are not response fields and are not counted as pending. This is the only closure mechanism in this document; there is no fifth response. A reply naming one of them is flagged as out of scope, like a reply naming a locked decision. Changing the outcome would mean amending the named authority, which this ballot cannot do.

**For ChatGPT processing a batch:** use the first ID in each row, preserving spelling and case. Do not vote by section, range or recommendation code. Return an acknowledgement by ID, list conflicts and missing details, then count only explicit, unambiguous responses. Keep unanswered, unknown, conflicting or incomplete items pending. Never infer a dependent choice or turn a source response into database verification. Do not overwrite the six locked decisions in §2. If only this file is attached, linked local files are references, not evidence you have read.

| Cursor code | Review queue | What to check |
|---|---|---|
| A | Ready for owner decision | Is the proposal acceptable within the stated limits? |
| M | Requires modification | Compare the first option with the suggested change. |
| E | Requires further research | The missing evidence is named in the rationale. |
| R | Recommended rejection or withdrawal | Decline the proposed use, not the underlying research. |
| D | Recommended deferral | Timing, design or another decision is unresolved. |

After the colon, **H / M / L = high / medium / low confidence in Cursor's advice**, never an evidence label or owner response. Sources use **L** (limited use), **HOLD** (investigate) and **OUT** (exclude this use) before the colon. All source decisions are individual. **Every code is a recommendation, not an approval; no row records an owner decision.** H1, H2, H3, H4, N1a and H5a are locked (§2) and have no response field: flag a line naming them as out of scope, never apply it.

**Reading a row.** Each of the 574 rows (570 response fields and 4 resolved rows) carries the elements below. The rows are compact on purpose; nothing was removed to make them so.

| Element | Where it is shown |
|---|---|
| Unique decision ID | First ID in the ID column. An ID after `/` or `=` is a cross-reference, not a second field. |
| Exact question | Question column, read as “Should we adopt the first option?”. §4.3: include this alias on this target? §4.4: retain this pair for the stated explanation? §6.1: pursue this visual? §6.2 TP/TA: retain this candidate? §8: admit this version only for the named claim? |
| Current proposal | The first option in the question column. |
| Available options | Alternatives after “vs”. With none listed: omit, change or wait. Every row also takes APPROVE / MODIFY / REJECT / DEFER. |
| Advantages and disadvantages | Rationale column for the row-specific trade-off, plus the family's “Benefit and cost” row in [§4](#4-consolidated-owner-decision-table). Where a rationale states one side only, the family row supplies the other; no further per-row analysis has been written. |
| Scientific and architectural implications | Rationale column, the family's “Scientific dependency / architectural limit” in §4, and [§3](#3-evidence-and-architecture). |
| Dependencies and conflicts | IDs and source IDs named in the rationale; [conflict table and dependency map](#response-ids-and-conflicts). |
| Cursor's recommendation | Code before the colon (A, M, E, R, D; sources L, HOLD, OUT). |
| Confidence | H, M or L after the colon. |
| Owner response | The empty box in the last column (“Resolved by …” for the four resolved rows). Reply with the template above; do not edit the box. |

**Batch navigation:** [Subjects](#41-subjects-scope-and-scientific-wording) · [Rules](#42-classification-storage-and-vocabulary) · [Aliases](#43-each-search-term-is-a-decision) · [Relationships](#44-relationship-ballot) · [Identity](#45-topic-identity-and-inclusion) · [Experiences](#5-experiences-visuals-and-research) · [Assets](#51-presentation-and-assets) · [Calculations](#52-derived-facts-and-research-priorities) · [Batch 1](#6-batch-1-and-shared-scientific-readiness) · [Measurements](#62-measurement-review-queue) · [Platform](#7-other-named-platform-questions) · [Sources](#8-source-approval-register).

## 1. Executive summary

**570 pending response fields: 454 non-source choices and 116 source-use reviews,** in 574 table rows. Four further rows are resolved by existing authority and need no response (closure rule above). The 18 December audit added 25 fields ([§4.5](#45-topic-identity-and-inclusion)) for decisions the documents require but the ballot had missed; all 549 earlier rows remain. These are independent responses, not 570 new product features. The count includes suggested splits, conditional decisions, inherited alternatives recommended for withdrawal and wider planning prompts. The six locked decisions are excluded. No one needs to approve an implementation to answer this review. *(19 December 2026: three of these fields, B-J4, INC-MW and INC-CM, have since been answered by owner decisions and are left blank on purpose; they need no answer. The counts above are not changed.)*

| Ballot | Accept as scoped | Modify | Reject | Research first | Defer for timing | Pending total | Resolved, no response |
|---|---:|---:|---:|---:|---:|---:|---:|
| §4 Content, science, search, edges, identity (incl. batch aliases and edges) | 88 | 42 | 23 | 11 | 7 | 171 | 3 |
| §5 Experiences, assets and research priorities | 39 | 28 | 1 | 10 | 16 | 94 | 0 |
| §6 Batch, shared science and 26 measurement fields | 28 | 30 | 4 | 54 | 18 | 134 | 1 |
| §7 Wider platform and planning questions | 4 | 10 | 2 | 6 | 33 | 55 | 0 |
| **Non-source choices** | **159** | **110** | **30** | **81** | **74** | **454** | **4** |

**Source review:** 45 future-exploration source-use fields across 44 source identities, with SC-28 split into two separately reviewed uses; 54 further batch references after crosswalk; and 17 TRAPPIST references and leads. Of 116 fields, 69 are limited candidates for individual reading, 44 need more evidence and 3 are unsuitable for their proposed use. This is broader than the original register. None has received an owner verification mark here.

**Filter by recommendation:** search for `| A:`, `| M:`, `| R:`, `| E:` or `| D:`. Each measurement has its own row. Search `| L:`, `| HOLD:` and `| OUT:` in §8 for sources. Read the conditions before replying: accepting an editorial direction does not establish publication readiness.

### Review queues by ID

Navigation only. An ID's queue is Cursor's recommendation, not a response; answer each ID individually and never by queue. IDs are listed in document order, first ID only.

- **A — Ready for owner decision (159):** H6-I, N3b, R3.1-LS, R3.1-AM, R3.1-GS, R3.1-WD, R3.3b, N4a, N4b, N6a, N6b, H8-LS, H8-AM, H8-GS, H8-WD, H8-TD, H9, R2.2, W3, R10.4, R10.5-AM, R4.3, H15, R4.4-V, R4.4-P, R4.4-I, R4.4-LS, R4.4-AM, R4.4-GS, N3c, R4.4-TD, R4.4-H, H10a, H12a, H12b, H12c, P7b, P7c, P9, R11.4, R12.3, H11-BT1, H11-BT2, H11-M1, H11-M2, H11-C1, H11-G3, H11-L1, H11-A, H11-S, H11-W1, H11-W2, H11-T, B-A1, B-A2, B-A3, B-A6, B-A7, B-A8, B-A11, E06, E07, E09, E13, E17, B-E1, INC-MW, INC-CM, INC-BB, IDENT-TR, IDENT-TE, IDENT-PB, IDENT-K2, IDENT-DM, IDENT-FP, IDENT-M87, IDENT-WH, IDENT-BB, COLL-DM, COLL-FP, IDENT-BT, IDENT-MW, IDENT-CM, IDENT-GAP, IDENT-LS, IDENT-AM, IDENT-GS, IDENT-TD, H18a-T, H18b-T, H18b-S, H18c-T, H18c-S, R6.1-nav, R6.2, R6.5, N7a, R6.7-inspect, N9, N13a, J-P, J-A, J-W, R6.9-T, R6.9-S, R7.1, R7.2, R8.1, R8.2-E, R8.2-P, R8.3, R8.4-D, R8.4-V, R8.4-P, R8.5-S, POST-T, R8.6, R8.8-T, R8.8-R, R9.1a, R9.2a, N11a, N12a, N12b, N12c, N12d, N12g, B-Ts, B-Te, B-Tp, B-Tk, B-Td, B-Tm, B-Tw, B-Ls, B-Le, B-Lp, B-Lk, B-Lm, B-Lw, B-Lb, B-Us, B-Up, B-Uf, B-Um, B-Uw, B-NASA, B-G2, B-X11, B-JG, BV2, BV5, BV8, BV18, G7, Q7, Q8, Q10n, A10-T
- **M — Requires modification (110):** H5b, H6-V, H6-P, R5.2-H, H7-NL, N3-name, H7-FTL, H7-IG, R3.3a, N6c, N2, R3.5, COPY-A1, COPY-A2, COPY-A3, COPY-A0, W1, W2, W4, FIC, R10.2, R10.5-GS, R4.1, R4.2, P7a, P8, R12.2, H11-L2, B-A10, E01, E02, P6a, E05, E08, E11, E12, P6b, B-V1, B-V3, TITLE-WD, IDENT-WD, IDENT-NL, R6.1-main, R6.1-A, R6.1-B, R6.3, R6.6, N7b, R6.8b, R6.7-path, R6.7-race, N7-challenge, J-V, J-I, J-L, J-G, J-IG, R8.2-R, R8.5-T, POST-S, R8.7a, R8.8-M, V-L, V-A, V-G, V-N, V-scale, R9.1b, N10a, N10c, B-ORDER, B-Tf, B-Tb, B-Ld, B-Lf, B-Cs, B-Ce, B-Cp, B-Ck, B-Cd, B-Cf, B-Cm, B-Cw, B-Cb, B-G1, B-F, B-X4, B-X6, B-X8, B-F3, BV3, BV7, BV10, BV11, BV14, BV16, BV19, T-unit, B-D1, B-D9, Q6, Q10s, Q10b, Q10m, Q17-B, Q17-C, Q17-I, V3, HB-Q3, HB-tag
- **E — Requires further research (81):** N5a, P2, H11-G1, H11-G2, B-A4, B-A5, B-A13, E10, E15, B-E2, B-E5, J-N, LIC-N, LIC-J, N10b, N10-KE, N10-MR, N10-C, N10-G, N10-I, N10-S, B-Ue, B-Uk, B-Ud, B-Ub, B-F2, BV1, BV4, BV6, BV9, BV12, BV13, BV17, G1, G2, G3, G4, G5, G6, T-rho, T-axis, B-D2, B-D3, B-D4, B-D5, B-D6, B-D7, B-D8, B-D10, TP-R, TA-R1, TA-R2, TA-R3, TA-R4, TP-M, TA-M1, TA-M2, TP-P, TA-P1, TA-P2, TP-A, TA-A1, TA-A2, TA-A3, TP-I, TA-I1, TA-I2, TP-T, TA-T1, TP-D, TA-D1, TA-D2, TP-S, TA-S1, TA-S2, Q12-ar, Q12-ads, Q12-cr, Q17-E, Q17-N, Q17-J
- **R — Recommended rejection or withdrawal (30):** R5.2-S, R4.4-FTL, R4.4-WD, R4.4-WH, R4.4-IG, H10b, H16c, H11-BT3, H11-BT4, H11-BT5, H11-M3, H11-C2, H11-G4, H11-G5, H11-G6, H11-L3, B-A9, E04, E16, E18, B-E3, B-E4, B-E6, R6.7-ladder, B-JP, T-dist, T-zero, T-period, Q4, V2
- **D — Recommended deferral (74):** R10.5-WD, R4.5, H13a, H13b, H14, B-A12, B-V2, H18a-S, R6.4, R6-test, N13b, Q-U, R7.3, R7.4-S, R7.4-B, R7.4-A, R8.7b, R9.1c, R9.2b, R9.3V, R9.3D, N12e, N12f, B-X1, B-X2, B-X3, B-X5, B-X7, B-J, B-J1, B-J3, B-Jtype, B-J4, B-JT, B-JB, B-F1, B-F4, B-F5, BV15, T-1d, T-1f, Q1, Q2, Q2-R, Q3, Q3-D, Q5, Q9, Q14-E, Q11, Q13, Q15-E, Q15-M, Q15-A, Q17-F, Q17-M, V5, HB-Q2e, HB-Q2m, HB-Q2g, HB-Q4, HB-flag, HB-order, HB-count, HB-build, HB-art, HB-anchor, VG-Q4, VG-Q5, VG-Q6, VG-Q7, A7-test, A10-A, A-Q3
- **L — Sources: limited candidate (69):** BT-01, BT-02, BT-05, BT-06, BT-07, BT-08, BT-09, BT-10, X-01, X-02, SC-01, SC-02, SC-03, SC-04, SC-05, SC-06, SC-07, SC-08, SC-09, SC-11, SC-12, SC-13, SC-14, SC-15, SC-16, SC-18, SC-19, SC-21, SC-23, SC-24, SC-25, SC-26, SC-27, SC-28.I, SC-29, SC-30, P-S2, K-S1, K-S2, K-S3, K-S4, K-S6, K-S7, K-S10, K-S11, K-S12, K-S13, D-S3, D-S4, D-S5, D-S6, D-S8, F-S1, F-S2, F-S4, M-S1, M-S3, M-S7, M-S8, M-S9, W-S4, W-S5, BB-S4, BB-S6, BB-S10, C1, C2, C3, T-PS
- **HOLD — Sources: investigate first (44):** BT-03, BT-11, SC-10, SC-17, SC-20, SC-22, SC-28.II, F-01, P-S3, K-S5, K-S8, K-S9, K-S14, K-S16, K-S17, K-S18, D-S1, D-S2, D-S7, M-S2, M-S4, M-S6, W-S1, W-S6, W-S7, BB-S1, BB-S2, BB-S3, BB-S7, BB-S8, BB-S9, T-Gi, T-Gr, T-Ag, T-Du, T-Hi, T-DR3, T-Mann, T-Gaia, T-EDR, T-Ast, T-Bias, T-BJ, T-Del
- **OUT — Sources: exclude this use (3):** BT-04, P-S4, K-S15
- **Resolved by existing authority, no response (4):** H16a, H16b, H17, B-X10

Totals: 159 + 110 + 81 + 30 + 74 = **454** non-source; 69 + 44 + 3 = **116** source-use; **570** pending fields; plus **4** resolved rows = **574** rows.

Lead with a craft and a question: **What would it take to get there?** Show the physical principle, the proposed engineering and the missing evidence together. A visitor can compare a laser sail with a solar sail without having to tour three historical missions first. A theoretical geometry deserves a diagram, not a working vehicle. A destination can be interesting even when no ship can be specified.

The most consequential choices are whether to separate the imagined relativistic ship from the measured limits, how to present time dilation without implying alternate realities, and whether to concentrate scarce experience slots on introductory pages. My recommendations: separate the ship, use the twins as a comparison rather than a universe, and postpone spacecraft attachment until direct discovery has been tested. Keep content review independent of building a viewer.

**Reading order:** [reconciliation](#2-reconciliation) → [risks](#3-evidence-and-architecture) → [owner tables](#4-consolidated-owner-decision-table) → [sources](#8-source-approval-register) → [response](#9-returning-a-single-response). The tables are the final ballot, grouped by subject rather than duplicated as a second editable list.

## 2. Reconciliation

### Locked record — no response fields

The owner's session decisions control over older unchecked cells, headings and draft recommendations. No originals are updated by this review.

- **H1 final:** collection pages remain navigation hubs; entry topics are ordinary subjects, exactly one evidence label per topic. No container hierarchy. *(This line is a summary, not the authority.)*
  - **H1 authoritative wording (owner decision, recorded 20 December 2026):** the owner's original approval of 16 December 2026, quoted word for word. The later restatements that day shortened it and withdrew nothing.
    > "The owner approved Option D:
    > - Existing collection pages remain the navigation hubs.
    > - Entry topics remain ordinary topics.
    > - Every topic has exactly one evidence label.
    > - The label must accurately represent the topic's content.
    > - No schema, API, or frontend changes are required for this content model.
    >
    > This approval does not approve any individual topic label, title, relationship, or subsequent H-row."
  - **Existing rules, recorded separately** (already approved or implemented; not part of the H1 decision): one collection per topic (`topic.category_id NOT NULL`); no parent topic (the schema has none); collection pages carry no label (`category` has no label column); exactly one of the five labels per topic (`ck_topic_evidence_required`, FR-04). Label accuracy is governed by H2 below.
- **H2 final, modified:** “Every topic is an actual subject, and its one label is true of its subject and main claims. Claims at another level are kept short, worded at their own level, and never shown under a stronger label than they have; otherwise they move to their own topic.”
- **H3 final:** “Branching Timelines & Alternate Realities”, ordinary SPECULATIVE topic, speculative ideas, fiction and the boundary with science. Name Many-Worlds and Cosmological Multiverse once in plain text; no summaries. Separate subjects; Loki source remains open. No implicit alias, link or implementation.
  - **H3 amended, 19 December 2026 (owner clarification):** “Branching Timelines & Alternate Realities is a theoretical concept, not an ordinary topic.” The owner has clarified that it should be understood as theoretical. This supersedes “ordinary SPECULATIVE topic” in the H3 entry above, which stays as the 16 December record. The rest of H3 is unchanged: Many-Worlds and the Cosmological Multiverse stay separate subjects and are not merged into it, the *Loki* source stays open, and no alias, link or implementation is approved. How it is represented under H1 is settled by the structure entry below; what the subject then covers so that its label is true of it under H2 was pending (H3-S) and was approved on 20 December 2026 (see the H3-S and H3-L entry below). The rows that assumed an ordinary SPECULATIVE topic (IDENT-BT, COPY-A1, H11-BT1 to H11-BT5, H18a-T to H18c-T, E01, E02, P6a, E12) are unchanged and should be read against this amendment.
  - **H3 structure, 19 December 2026 (owner clarification):** “Branching Timelines & Alternate Realities is a theoretical concept, not an ordinary SPECULATIVE topic.” The intended structure is three distinct subjects, not merged into one topic: Branching Timelines & Alternate Realities, its own dedicated page explaining the broader theoretical concept; the Many-Worlds Interpretation, a separate dedicated topic; and the Cosmological Multiverse, a separate dedicated topic. Under H1 and the schema, each is an ordinary topic record with one collection and one evidence label; no parent topic, concept entity, navigation relationship or sixth label is created. Branching's label is THEORETICAL, which is true of it only after the rescope proposed in [branching-timelines.md Part B §1a](branching-timelines.md#1a-h3-as-clarified-on-19-december-2026-structure-and-label-assessment) (H3-S, approved 20 December 2026, scope only). **Correction:** the owner's 16 December H3 already said “Many-Worlds Interpretation and Cosmological Multiverse remain separate topics”, so the 18 December reading that H3 does not create those topics is withdrawn. INC-MW and INC-CM, which ask about inclusion only, are answered by owner decision: their fields are left blank on purpose and need no answer, as with B-J4. Everything else about the two topics stays pending: identity (IDENT-MW, IDENT-CM), labels (R2.2, P2), copy (COPY-A2, COPY-A3), aliases (H11-M*, H11-C*), edges (E01, E02, P6a, E12) and sources. No topic is approved for publication and no source is VERIFIED.
  - **H3-S and H3-L, approved (owner decision, recorded 20 December 2026):**
    - **H3-S (scope only):** Branching's scope is the rescoped subject in [branching-timelines.md Part B §1a](branching-timelines.md#1a-h3-as-clarified-on-19-december-2026-structure-and-label-assessment), so THEORETICAL is true of it. It approves no copy (COPY-A1 stays pending and must be redrafted for this scope), aliases, relationships, sources, the Many-Worlds label (R2.2), the Cosmological Multiverse label (P2), publication or implementation.
    - **H3-L (conditional):** if P2 is answered HYPOTHESIS, the THEORETICAL Branching page may carry one short sentence about the Cosmological Multiverse, worded as a hypothesis. P2 is still pending; until it is answered HYPOTHESIS, the page names the Cosmological Multiverse in plain text only. The sentence's wording is not approved.
    - The three subjects stay three separate ordinary topics; neither decision creates a hierarchy, a parent topic or a concept entity.
- **H4 final:** time dilation has its own topic, not a Branching section; plain-text pointer to Wormholes for travel into the past, Time Travel deferred. Retain curator text and sources.
- **[N1a final, modified — exact decision](DECISION-REVIEW.md#n1a--collection-direction-future-spacecraft--space-travel):** conceptual spacecraft and extraordinary journeys lead; engineering, physics and limits are essential. Real achievements are context. No invented functioning craft or implied feasibility.
- **[H5a final, modified — exact decision](DECISION-REVIEW.md#h5a--scientific-context-topic):** ordinary optional ESTABLISHED scientific context; independent exploration; not a hub, catalogue or gateway. The linked six paragraphs govern verbatim, not A0. Title, coverage, placement and copy remain open.

**Owner decision received after this ballot, 19 December 2026:** B-J4, option A: the wormhole illustrative prototype is Release 2. It is recorded in Technical Blueprint v0.4 D28 and SRS C22; which Release 2 milestone carries it is open (Blueprint Q18). Its response field in §4 is left blank on purpose and needs no answer.

### Coverage and counting

One field per independent disposition, not per mention. All blank fields mean **PENDING**, including proposals to withdraw, reject or defer. The original recommendations remain visible by ID in [D: decision review](DECISION-REVIEW.md), [N: proposal](conceptual-spacecraft-proposal.md), [index](README.md) and [audit](CONTENT-AUDIT.md). R denotes numbered older rows in D §§2.1–2.12. Additional prefixes distinguish reviewer splits, not new product scope. The wider [batch](../m4-batch-1/README.md) and platform questions are shown separately so they do not inflate the H/N ledger. This is a snapshot of named decisions and identifiable sources in the reviewed documents, not a certification of undiscovered decisions, stashed documents or future data. No stashed specification was opened or changed.

| Original rows | Where the decision lives and why it is counted there |
|---|---|
| P1; H1–H5a; R1.1–R1.5, R2.1, R2.4, R5.1 | P1 indexes H, not a group vote. H1/H3 cover ordinary Branching and its label. Inclusion of the two science subjects (old R1.2) is **not** decided by H3: see INC-MW and INC-CM. R1.3's duplicate would repeat that subject; trace as incompatible, not a new topic vote. H4 covers R1.4 and time in R1.5/5.1. Fiction format and text remain FIC, H12 and COPY. R2.4's speculative spacecraft hub conflicts with H5a. No retroactive checkmarks. *(Corrected 19 December 2026: the owner's H3 said “Many-Worlds Interpretation and Cosmological Multiverse remain separate topics”, and the owner confirmed the three-subject structure on 19 December 2026, so INC-MW and INC-CM are answered by owner decision; see the H3 structure entry in the locked record.)* |
| N1b; H5b, H6, H7; R3.1–3.5, R5.2 | N1b is pending through the remaining title, mission and travel rows, not an additional consent. R3.1 is the union of the individual subject decisions; H4 already covers time dilation's existence. R3.2 is the mission alternative. R5.2 also contains duration and summary, separately listed. Original 9 new + 1 reused becomes 10 + 1 only if N3a is added and the rest retained; Time Travel stays outside both counts. |
| H8; R2.2–2.6; P2/P3/P4/P10; H9 | Each label once; P3=GS, P4=LS plus scope, P10=AM, P2=R2.3. Old THEORETICAL engineering recommendations remain alternatives. H9 is placement, not classification. |
| H10–H14; P5–P9; R11.1–11.4 | H10 policy ≠ P7 wording ≠ edge merits. R11.3 historical `futuristic-spacecraft` references map to the context subject, not an approved slug. P6a/b each have one field. P5 is H11 Branching; all H11-other terms get separate fields, including withdrawn ones. P8 shared with batch item 8; P9 is documentation only. |
| H15–H17; R4.1–4.5 | Tier tests, individual placements, display wording and storage are independent. H16/H17 remain tracked as proposals to retire incompatible alternatives, never a vote to undo H1/H2 or FR-04. |
| H18; R2.7, R6.1–6.9, R7.1–7.5, R12.1–12.3 | Split attachment, label and timing per experience. N8=spacecraft attachment only. R6.7 vs N7 is a structure choice, R6.8 vs N7b a title choice. R7.5 ≠ R11.4 (where versus how). Scheduling direction cannot grant roadmap authority. |
| N2–N6, N9–N13 | N2 asks only about treatment within the SRS. N3a=H7 near-light scope, N3c=one tier placement. N4=R3.4 plus exhibit. N5b=H7 galaxy placement. N6 separates craft, topic and ending. N10 separates method, source, page and readouts; N11b=individual source fields, not permission to merge. N12 separates research leads. N13 distinguishes topic and exhibit naming. |
| R8.1–8.8, R9.1–9.3 | Visual treatments, class application, rights, model reuse and data readiness are different decisions. R8.1's historical note is not consent here. D27 already defines the target; adoption of a specific asset still needs review. |
| R10.1–10.5 | R10.1's 41-entry arithmetic predates SC-28. Actual 42 register IDs + two NASA reports = 44 register identities. SC-21 is the same paper on reinspection, not a 45th work. SC-28 bundles two URLs: separate use decisions below. R10.3 is a manual check plus a fallback choice, not authority to verify fiction by vote. |

### What the locked decisions approve and do not approve

Read this with the locked record above, which is unchanged. It only routes what remains to the fields that decide it.

| Locked | Approves | Does not approve (decided by) |
|---|---|---|
| H1, H2 | Collection pages as navigation hubs; ordinary topics with exactly one of the five labels; the H2 convention for claims at other levels | Any individual topic, title or label (rows below) |
| H3 | *(16 December wording; “ordinary topic” and SPECULATIVE are superseded by the 19 December 2026 amendment in the locked record.)* The Branching topic, its title “Branching Timelines & Alternate Realities”, SPECULATIVE, its subject, and naming Many-Worlds and the Cosmological Multiverse once in plain text without summaries | *(Corrected 19 December 2026: creating the two topics is answered by owner decision; see the H3 structure entry in the locked record. The rest of this cell stands.)* **Creating separate Many-Worlds or Cosmological Multiverse topics (INC-MW, INC-CM).** H3 says they are explained “only on their own pages”: that constrains where they are explained, not whether the pages exist. Also their names, slugs and collections (IDENT-MW, IDENT-CM), labels (R2.2, P2), copy (COPY-A2, COPY-A3), aliases (H11-M*, H11-C*) and edges (E01, E02, P6a, E12); Branching's slug and collection (IDENT-BT), copy (COPY-A1), aliases (H11-BT*) and experience (H18a-T, H18b-T, H18c-T). The Loki source stays open (F-01, FIC). |
| H4 | Time dilation has its own topic; plain-text pointer to Wormholes; Time Travel deferred | Its name and slug (IDENT-TD), label (H8-TD), collection (H9), alias (H11-T) and edges (E05, E09, E17) |
| N1a | The collection direction | Any topic, title, vehicle or experience |
| H5a | The optional ESTABLISHED context topic in Future Spacecraft & Space Travel, and its limits | Title (H5b), slug (IDENT-GAP), coverage (H6, H7, R5.2), copy (COPY-A0), aliases (H11-G*), edges and experience attachment (H18a-S) |

### Response IDs and conflicts

An ID after `/` or `=` in the **ID column** is a cross-reference, not a second response. Use the first ID. A family ID such as H8, N1b, P1 or R10.1 cannot authorise the children. Where older proposals conflict, the wording in the **question column** controls which option APPROVE selects.

| Related fields | Resolve before combining replies |
|---|---|
| H7-NL / N3a → N3b, N3-name, N3c, E17 | H7 proposes a section only; N3a proposes a separate subject. These are opposite choices, not equivalent yes votes. A separate crewed subject requires MODIFY on H7-NL. Its name, label, tier and relationship remain separate. |
| H7-IG / N5b; N5a, J-IG, N10-I | A context section is not a voyage exhibit. An exhibit is not permission to display numbers. No intergalactic vessel follows from any of these. |
| N7a, N7b / R6.8a, R6.7-path, H18a-S / N8 | One experience, its title, its sequence and its host are four different choices. N7b proposes The Hangar; R6.8a proposes Beyond the Stars. A host never becomes a mandatory gateway. |
| H10a/b, H12b / R11.1, P7a–c, P6a/b | H12b proposes **removing** the pseudo-links retained in the earlier R11.1. A pointer, an eligible pair and a database edge are different. P6b has abstract evidence, not a reviewed full paper. |
| H15, R4.2, R4.4, R8.4, H18b | A vehicle tier is not a topic label or visual class. An illustrated geometry need not have a vehicle tier. An experience has a label separate from its host. |
| H16a–c, H17, N2, R7.1, R12.3, B-X10 | Historical alternatives are recorded for disposition only. A response conflicting with a locked rule or mandatory requirement needs clarification, not implementation or an implied amendment. |
| R6.3, H4, H8-TD, H9 | Keeping two clocks in one spacetime does not restore travel content to the Branching topic. TD subject, evidence and placement are distinct. |
| B-E4 / B-J4; B-X9; G1–G6 | B-E4 is a K2–Fermi edge; B-J4 is wormhole timing. Audit item 9 maps to B-J and related journey fields, not a missing B-X9 vote. Audit gaps G1–G6 are not the Gaia response IDs G1–G6. |
| N11a, N11b, SC-21, SC-28, R10.5 | Register editing, source use, publication version and verification are separate. SC-21b is inspection history; SC-28.I and SC-28.II require distinct replies. Never use bare batch `S1` as an ID. |
| V2, V3, V5; TP1–7; Q17 | In §6.2 V numbers are scientific checks, not §7 visual responses. TP1–7 are not the hyphenated TP- measurement IDs. Q17 is a dependency family, not a single approval for all eight Q17 rows in §7. |
| D1–D20; Blueprint D17–D27 | A bare D number cites [D §3](DECISION-REVIEW.md) D1–D20; there, D17 means no large models, textures or audio in Git (R9.2a). Blueprint v0.4 §8 decisions are written “Blueprint D17” (five labels; research status is a separate field), “Blueprint D18–D26” and D27, which exists only in the Blueprint. The two series share numbers but not meanings. |
| E1–E3; E01–E18 | E1–E3 (B-J, B-J1, B-J3, B-X8) are journey proposals in [TRAPPIST review §8](../m4-batch-1/REVIEW-trappist-1-and-1e.md); they are not ballot fields. E01–E18 are relationship rows in §4.4. |
| H6-V/P/I; E06–E10, E15, E16, P6b; H11-G1–G3; H18a-S | **Cumulative risk under locked H5a.** H5a forbids the context topic from being “a navigation hub, a mandatory introduction, a catalogue of existing spacecraft or the collection's primary attraction”. Each row is acceptable alone. Approved together, three mission sections can read as a catalogue, eight graph edges ending on the Gap can make it the graph hub, broad aliases can make it the search landing page for all travel queries, and attachment can make it the experience's gateway. Resolution for the owner: answer each row on its merits, then check the combined result against H5a before any content is drafted. No row's recommendation changes. |
| G1, G2, G4, G5, G6, N10b, T-axis, T-rho, B-D6, B-E5 | **APPROVE selects the option the advice argues against.** In these rows the first option, which APPROVE selects, is not what the rationale recommends. Each row now says so. To adopt the advised option, answer MODIFY (or DEFER where stated). |
| B-Ld / B-Ud | The dossier's ESTABLISHED label for dark matter is conditional on B-Ud (“Under investigation”). The two are answered separately; neither answer implies the other. |
| COPY-A0–A3; B-Cs–B-Cb | **The copy is not reproduced here.** APPROVE on these 13 rows approves draft text that lives in the linked dossier or draft file. Read the named section first. If only this file is available, DEFER rather than approve text you have not seen. |
| R3.1-*, H7-NL / N3a, B-T*, INC-*; IDENT-*, COLL-*, TITLE-WD | **Inclusion is not identity.** An inclusion row includes a subject only. Its name, slug and collection are §4.5 rows. Its label, research status, copy, aliases and edges are their own rows. Each §4.5 row applies only if its topic is included. |

**Coverage boundary.** No existing ballot field is dropped when a proposal is discouraged, stale or conditional. The count is for this review, not every historical work plan. In particular, [TRAPPIST visitor plan §9.3](../../TRAPPIST-1e_VISITOR_EXPERIENCE_PLAN.md) uses local U numbers. U1/U4/U14 relate to §6.2; U2/U3/U5 to Q17 and G6; U7/U8 to B-Ce, BV3–4 and C1–3; U9/U10 to R9.2b and D27; U12 to P8/Q17; U13 to T-1d/f. These are partial links, **not authorisations**. Specific `input_hash` and “Calculated” wording, solar/au references, U6 gravity/weight, surface and rotation evidence, provider terms, U11 historical scaffold checks, video migration details and scheduling are not separately balloted here. They remain unresolved where applicable; do not infer them from a related response. U11's old “no React” premise is stale given `TopicPage.tsx`. The 18 December audit added 25 fields for missing identity, inclusion and collection decisions (§4.5); no other field was added.

### Dependency map

1. Locked intent → scope/title → labels and placement → aliases and editable copy. A rejected subject leaves dependent rows pending/inapplicable, not rejected by implication.
2. Source identity → owner reads passage and checks version, units, uncertainty, context and rights → claim → ordinary page → possible exhibit. A proposal to research a source is not approval of it.
3. H10 → P7 → individual candidate → reviewed source + exact explanation, type, inverse, priority and both endpoints published → separate future data review. Navigation is never evidence.
4. Topic set + source gates → scenario choice → attachment/slot check → classification, accessibility and asset rights → later requirements review. No experience depends on making H5a mandatory.
5. P8 is a drafting convention; Q17 still gates visitor-first frontend work. D27 migration review, audited targets and hosting precede integration. R1=M0–M8 atlas; R2=M9–M17 per delta; Expansion has no assigned date. No ballot entry moves work between them.

## 3. Evidence and architecture

**Authority.** [SRS](../../Exoverse%20%E2%80%94%20Software%20Requirements%20Specification.md) §§2.2, 4, FR-03/04/07/08/13/32 (FR-33, cited in earlier notes, is not in the tracked SRS: it exists only in `stash@{0}` and is not normative here), §12; [Blueprint base](../../Exoverse%20%E2%80%94%20Technical%20Blueprint%20v0.3.md) §§3, 11 and [delta](../../Exoverse%20%E2%80%94%20Technical%20Blueprint.md) §§7–8, D27, Q17; [Visual Guide](../../Exoverse%20%E2%80%94%20Visual%20Requirements%20%26%20Design%20Guide.md) §§1.1, 6–10, 14, 16; [checklist](../../M4_CONTENT_CURATION_CHECKLIST.md) §§1–7. D §3 D1–D20 is a secondary account for stash-only directions. Confirm those against accessible approved text before build.

- **Actual model:** `backend/src/main/resources/db/migration/V1__core_schema.sql` requires topic/category and evidence, has separate measurement and experience evidence, no vehicle tier, and three image-only classes. `TopicPage.tsx` splits overview paragraphs, not Markdown. `JdbcTopicSearchRepository` indexes name, short description and aliases for text matching. `RelatedTopicDto` and `GraphNodeDto` lack evidence. No claim that title length guarantees fit or aliases guarantee ranking.
- **Future model:** D27/FR-08 specify four classes, scene caption and one matching portal poster. Do not misclassify an illustration to pass V1. `source_type` lacks natural entries for TV, opinion, blogs and some reference works. `DISPUTED` cannot stand in for VERIFIED. [Topic](../../../backend/seed/trappist-1e/README.md), [relationship](../../../backend/seed/relationships/README.md) and [experience](../../../backend/seed/experiences/README.md) contracts apply. Only `PLANET_VIEWER` is allowlisted; `ExperienceInvariantRules` limits a topic to one published experience, not vice versa.
- **Scientific guardrails:** Observed and Established are not a numerical ladder. Separate topic label, research status, measurement kind, vehicle maturity and visual class. A null search constrains a model, not every universe. An observable horizon is not a border to a different universe. A relative-state interpretation, distant spatial copies and inflationary bubbles are not interchangeable. Neither the owner nor this ballot decides whether other worlds exist.
- **Flight calculations:** audit of N §§2.1, 6.1, 6.7: for midpoint rapidity η, ideal initial/final mass ratio is exp(2η); fuel/delivered mass is exp(2η) **minus one**. The reported initial ratio near 38.4 implies about 37.4 fuel units, not 38.4. At 0.866c equality to rest energy is approximate; exact equality requires √3/2 c. Kinetic energy is frame-dependent, not launch energy. A printed 1.000000c from rounding is not attainment. Constant proper acceleration, a stationary destination in flat spacetime, reversal at halfway, no coast, ideal conversion and no losses are model assumptions, not vehicle capabilities. At galactic distances avoid implying a fixed future target. No derived number here is cleared for visitors.
- **Source conflicts:** SC-06's point design and SC-05's estimates are distinct. SC-07 models particular materials. SC-13 exhaust is not ship speed. SC-16's population is conditional, not a minimum viable civilisation; “centuries” and its multi-millennial scenario are not interchangeable. SC-18 cannot establish a human endurance ceiling. SC-09/12 use different premises; no universal energy price or simple progress ladder. SC-29/30 count different research sets, not a common denominator. Replace “no published figure” with “no comparable figure in the reviewed sources”.
- **Open questions, not votes:** D §6 probability and tests, inflation and topology, chronology protection, beam survival, programme continuity, antimatter scale, multigenerational biology, negative energy and throat stability remain unresolved. The decision is how to communicate or investigate them. No confirmed traversable wormhole, demonstrated warp technology or known route between universes. SRS §2.2 controls despite looser “later” language elsewhere.

## 4. Consolidated owner decision table

**Read each row as “Should we adopt the first option for this subject?”** The question names the proposal first, then alternatives after “vs”. The rationale explains the trade-off and any suggested replacement. The last columns are **Cursor's recommendation:confidence** and **your response**, respectively. An alternative requires MODIFY with the chosen wording. Where only one proposal is listed, the alternatives are to omit it, change it or wait. If a proposal lacks a concrete value, specify that value before acceptance.

These shared implications apply to each row in the indicated family, in addition to its own rationale. They avoid repeating the same architectural constraints hundreds of times.

| Applies to | Benefit and cost | Scientific dependency / architectural limit |
|---|---|---|
| Topic, title, copy and placement | Focused pages improve discovery; extra pages add review and maintenance. | H1/H2, N1a/H5a and FR-04. One subject, category and label; no new hierarchy. Draft copy is not a publication decision. |
| Labels, maturity and research status | Clear classifications protect trust; a broad subject can mislead under one label. | Check scope before label. No new enum or per-section badges. Research status needs dated evidence, not just an uncertain subject. |
| Aliases, edges and vocabulary | More routes improve discovery but risk misdirection or invented scientific connections. | H10–H12 and D10. Test collisions; only direct evidence supports a graph link. No auto-generated links. |
| Experiences and visuals | Interactivity can teach better than prose, but can imply a working technology or exclude users. | N2, H18, FR-08 and D27. Require an ordinary-page basis, accessible alternative, slot and rights checks; no build or new type. |
| Measurement, evidence and source rows | Specific numbers aid comparison but create precision and provenance risks. | Check version, unit, method, uncertainty and assumptions. Retaining a candidate is not a seed, primary-value or verification decision. |
| Platform, API, schedule and personal inputs | Earlier choices reduce planning uncertainty but risk premature commitments. | No new scientific assertion unless stated. No schema, stack, delivery or budget change. References to future milestones are dependencies, not implementation permission. |

### 4.1 Subjects, scope and scientific wording

See [spacecraft A0 and Part B](futuristic-spacecraft.md), [Branching A1–A3](branching-timelines.md), D §§2,4 and N §§3–6. LS=laser sail, AM=antimatter, GS=generation ship, WD=warp geometry, TD=time dilation, NL=crewed relativistic craft. Gap denotes the context subject only. Inclusion rows here (R3.1-*, H7-NL/N3a) include a subject only; its name, slug and collection are §4.5 rows.

| ID | Current question / alternative | Trade-off, boundary and dependency | Advice | Owner |
|---|---|---|---|---|
| H5b | “The Interstellar Gap: Humanity and the Limits of Space Travel” vs short “The Interstellar Gap”? | Long title overpromises all space travel; short is opaque. Use **The Interstellar Gap: Why Star Travel Is Hard**. No slug decision. | M:H | ☐ |
| H6-V | Voyager 1 section vs mission topic? | Keep one dated distance benchmark, not a biography. SC-01/02; interstellar medium ≠ arrival at a star. | M:H | ☐ |
| H6-P | Parker section vs mission topic? | Useful extreme, but a perihelion peak is not cruise. Brief comparison only, SC-03. | M:H | ☐ |
| H6-I | IKAROS section vs mission topic? | Keep a solar-pressure example; avoid repeating laser engineering. SC-04/26. | A:H | ☐ |
| R5.2-H | Human duration section vs standalone topic? | One tightly bounded example supports scale; defer broader health claims pending longitudinal evidence, SC-17/18. | M:H | ☐ |
| R5.2-S | Reality-check matrix in Gap vs curator notes? | Useful audit but implies speculative vehicles inherit ESTABLISHED. Keep as notes. | R:H | ☐ |
| H7-NL / N3a | Section only vs separate near-light starship subject? | Keep local physical limit in Gap; separate imagined craft as a question, not a design. X-01, SC-07 support physics, not a vessel. | M:M | ☐ |
| N3b | SPECULATIVE vs THEORETICAL for NL? | If N3a exists, unbuilt crewed vehicle is the subject, not the Lorentz equations. | A:H | ☐ |
| N3-name | “Near-light-speed starships” vs explicitly crewed title? | **Applies only if H7-NL is answered MODIFY to create the separate subject (N3a); otherwise not applicable.** Specify “Crewed near-light-speed starships” to distinguish probes; longer but accurate. N3a. | M:M | ☐ |
| H7-FTL | FTL limit in Gap vs independent FTL topic? | Retain local massive-body limit only; no blanket ruling on all geometries. SC-23/24. | M:H | ☐ |
| H7-IG / N5b | Galaxy section vs separate vessel page? | Keep sourced distance only; SC-19 supports scale, not a route. Revisit vessel literature after N12a. | M:H | ☐ |
| N5a | Andromeda thought experiment vs distance only? | Dual clocks teach relativity, but extrapolation needs N10 and defensible ordinary-page coverage. | E:H | ☐ |
| R3.1-LS | Separate interstellar sail topic vs combine with flown sails or split both? | A focused beamed-probe page separates design from demonstration without a second introductory page. P4, SC-04/06. | A:H | ☐ |
| R3.1-AM | Separate propulsion topic vs paragraph? | Distinct production, storage and conversion questions justify a page; no mission performance. SC-13–15. | A:M | ☐ |
| R3.1-GS | Separate GS topic vs life-support note? | Distinct societal question; separate demographic assumptions from unsupported ecology. SC-16/18. | A:M | ☐ |
| R3.1-WD | Separate metric topic vs fictional craft page? | Geometry has literature, a working drive does not. SC-08–12; SRS §2.2. | A:H | ☐ |
| R3.3a | Concept name `light-sail-probes` vs Starshot brand? | Retain concept identifier but display “Laser-sail interstellar probes”; avoids confusing solar demonstrations. | M:H | ☐ |
| R3.3b | Starshot as reference design vs no example? | Concrete published assumptions help; do not imply a funded launch. SC-06, W4. | A:H | ☐ |
| N4a / R3.4 | Reuse batch Wormholes vs separate craft topic? | Reuse theoretical subject; no sourced vehicle. Plain reference ≠ P6b edge. | A:H | ☐ |
| N4b | Inspect a hypothetical throat vs omit exhibit? | Valuable constraints; no traverse, control or real destination. SC-21, N2. | A:H | ☐ |
| N6a | No inter-universe vessel vs symbolic ship? | Absence prevents false mechanism; loses a silhouette. N1a, N2. | A:H | ☐ |
| N6b | No additional inter-universe topic vs separate page? | Existing subjects suffice; a horizon explainer would require independent cosmology sources. | A:M | ☐ |
| N6c | “Edge of the Map” ending vs omit? | Keep a question, not a geographic edge. Distinguish horizons, branches and bubbles; no mapped portal. BT-01/06/07. | M:H | ☐ |
| N2 | Requirements-only exhibits vs request an SRS amendment? | Use explanatory diagrams. No known physical mechanism for inter-universe travel: explore the question without inventing a vehicle or requirements. Compliance remains mandatory. | M:H | ☐ |
| R3.5 | Wait for entire set vs draft each selected subject separately? | Gate per subject, label and sources; avoid speculative work without blocking unrelated research. | M:H | ☐ |
| H8-LS / P4 | SPECULATIVE vs THEORETICAL or broad ESTABLISHED? | Unbuilt interstellar system; demonstrated pressure does not validate integration. R2.5. | A:H | ☐ |
| H8-AM / P10 | SPECULATIVE vs THEORETICAL? | R2.5; engine concept, not the annihilation phenomenon. Do not report simulated performance as flight. | A:H | ☐ |
| H8-GS / P3 | SPECULATIVE vs THEORETICAL? | R2.6; population model alone cannot sustain a ship. | A:H | ☐ |
| H8-WD | THEORETICAL vs SPECULATIVE? | R2.5; restrict to metric, not ship. Negative energy and control unresolved. **Condition:** THEORETICAL is true only if the topic's title and scope name the spacetime geometry. The working name in D §5a is “Warp drive”, and FR-04 defines SPECULATIVE as hypothetical future technologies, so a drive-titled page labelled THEORETICAL would overstate it. No ballot field sets this title (§10 gap 3). | A:H | ☐ |
| H8-TD | ESTABLISHED vs OBSERVED? | R2.5; general effect tested, not merely one clock observation. X-01/02. OBSERVED is a defensible alternative: FR-04 defines it as directly supported by observation, and time dilation is measured directly (X-01, X-02). The case for ESTABLISHED is that the page's main claims include traveller-scale consequences (twin comparison, crewed voyages) that are predictions of a well-tested theory, never observed at those scales. Under H2 the label must fit the main claims. | A:H | ☐ |
| H9 | TD in Future Spacecraft vs Multiverse or Origins? | Traveller comparison fits; one category means cross-discovery needs search, not duplication. H4. | A:M | ☐ |
| R2.2 | Many-Worlds THEORETICAL vs SPECULATIVE? | Interpretation grounded in QM; no unique detection. Explicitly say interpretation, not a prediction that choices create worlds. BT-01/03. | A:M | ☐ |
| P2 / R2.3 | Cosmological Multiverse HYPOTHESIS vs THEORETICAL or SPECULATIVE? | Separate possible real populations from mathematical examples; use HYPOTHESIS for the existence proposal only after reviewing contemporary work. BT-07 alone cannot establish current study. | E:M | ☐ |
| COPY-A1 | Use Branching draft verbatim vs revise? | Replace universal “no experiment ever” with “no confirmed evidence of another timeline in the evidence reviewed”. Avoid equating worlds with timelines. F-01. | M:H | ☐ |
| COPY-A2 | Use Many-Worlds draft vs revise? | Retain measurement illustration but name analogy and probability problem. Avoid literal particle choices or unique-test claims. BT-01. | M:H | ☐ |
| COPY-A3 | Use cosmology draft vs revise? | Contrast Level I conditional copies with Level II bubbles; no infinite-space deduction from data. Attribute “many models”, not consensus. Audit F1/2, P2. | M:H | ☐ |
| COPY-A0 | Use Gap draft vs rewrite? | Date the hook, say “at constant speed”, remove model erosion and proponent verdict from established claims; no assumed future links. SC-22 and H6/H7. | M:H | ☐ |
| W1 | No known contact plus tests beyond foresight vs categorically impossible? | Attribute the test limit to Vaidman, not all theories. A1/B4. | M:H | ☐ |
| W2 | “Simulate one theory” vs imitation? | Say “simulate one model”; post-selection is not a physical time loop. BT-10/B16, notes only under H4. | M:H | ☐ |
| W3 | Published tiny probe design vs only viable approach? | Specific and falsifiable; remove “only” also for crew (audit F8/11). Separate SC-05 and SC-06 profiles. | A:H | ☐ |
| W4 | Executive director's dated hold statement vs ongoing status chip? | Attribute 2025 report, distinguish later participant commentary, no present-tense cancellation. SC-25/27/28. | M:H | ☐ |
| FIC / R10.3 | Wait for Loki check vs generic story? | Use generic fiction until F-01 passes; retain named draft in notes. Permission to reference is not evidence. R1.5/5.1. | M:H | ☐ |
| R10.4 | Keep earlier crew numbers out vs restore? | Citation chains cannot support visitor ranges. Original Moore and Smith publications absent. Audit F10. | A:H | ☐ |
| R10.2 | Separate analyst review from database status vs reuse VERIFIED? | Use “passage checked” for editorial review; prevents false trust. D12 binds regardless. | M:H | ☐ |
| R10.5-AM | Record reviewed SC-13 version as PREPRINT vs journal? | Preserve inspected version; verify final bibliographic identity before changing. | A:M | ☐ |
| R10.5-GS | Record SC-16 as preprint only vs journal? | Retain arXiv version and note authors report JBIS acceptance; final issue/pages unresolved. | M:H | ☐ |
| R10.5-WD | Mark SC-10 DISPUTED if ever stored vs omit? | Retain in research with SC-11, not as support in a verified-only bundle. Resolve representation first. | D:H | ☐ |

### 4.2 Classification, storage and vocabulary

| ID | Proposal / alternative | Trade-off, evidence and dependency | Advice | Owner |
|---|---|---|---|---|
| R4.1 | First passing maturity test vs free descriptions? | Test actual flight, integrated proposed design, component research, then imagined craft; apply to a specified vehicle version only. Allow “not applicable”. | M:H | ☐ |
| R4.3 | Categories vs certainty ranking? | Avoid implying inevitable progress. Neither publication nor detail proves buildability. Visual §6. | A:H | ☐ |
| H15 | “Speculative vehicle” vs “Speculative”? | Extra word separates maturity from evidence. Do not place beside an unrelated topic label. | A:H | ☐ |
| R4.2 | Badge explanation covering unknown physics or remote engineering vs physics only? | “Imagined vehicle; no demonstrated way to build it as shown.” Avoid claiming exhaustive literature knowledge. H15. | M:H | ☐ |
| R4.4-V | Voyager Existing vs proposed? | Flight history, not proposed star journey; SC-01. | A:H | ☐ |
| R4.4-P | Parker Existing vs proposed? | SC-03 supports craft, not interstellar cruise. | A:H | ☐ |
| R4.4-I | IKAROS Existing vs omit retired craft? | Add retired context; operations ended, flight still real. SC-26. | A:H | ☐ |
| R4.4-LS | Proposed design vs researched concept? | SC-06 integrates a specific design; status does not imply readiness. | A:H | ☐ |
| R4.4-AM | Researched concept vs proposed design? | Component simulation only; revisit after N12b. | A:M | ☐ |
| R4.4-GS | Researched concept vs proposed design? | Population studies support concept, not habitat geometry. N12g. | A:M | ☐ |
| N3c / R4.4-NL | Speculative vehicle vs researched concept? | **Applies only if H7-NL is answered MODIFY to create N3a.** Apply to invented crewed silhouette only, never TD or laser probes. N3a. | A:H | ☐ |
| R4.4-FTL | Tier generic FTL as speculative vs none? | A speed regime is not a craft. | R:H | ☐ |
| R4.4-WD | Tier warp diagram as vehicle vs none? | No vehicle in metric view. Qualify any invented marker separately. | R:H | ☐ |
| R4.4-WH | Tier wormhole as vehicle vs none? | Throat diagram is not transport hardware. N4b. | R:H | ☐ |
| R4.4-IG | Tier galaxy crossing vs none? | N5a is a calculation, no craft design. | R:H | ☐ |
| R4.4-TD | No vehicle tier for TD vs tier? | Physical effect, not engineering. | A:H | ☐ |
| R4.4-H | No tier for human duration vs tier? | Biology is not a vehicle. | A:H | ☐ |
| R4.5 / R9.3T | Store tier vs caption and asset notes? | Queryable but lacks field and version semantics; wait for Vault requirement. | D:H | ☐ |
| H10a | Direct support per conceptual edge vs co-mention? | Sparse graph preferable to false associations. D10; apply to batch too. | A:H | ☐ |
| H10b / R11.2 | Add PART_OF or HUB_OF vs no navigation type? | Easy navigation would misstate editorial grouping as scientific structure. H1. | R:H | ☐ |
| H12a | Plain text without inline badge imitation vs markers? | Matches overview renderer; express levels in sentences. | A:H | ☐ |
| H12b / R11.1 | Remove pseudo-link lists vs “Explore further” text? | Names are not links. Keep H4 pointer; no implied associations. | A:H | ☐ |
| H12c | Exclude Markdown from overview vs format in body? | Prevent raw syntax; retain editable headings in dossiers only. P8. | A:H | ☐ |
| H13a | Add evidence to RelatedTopicDto vs leave? | Useful context but contract/test cost; review at actual link presentation. | D:M | ☐ |
| H13b | Add evidence to GraphNodeDto vs leave? | Useful in graph view; no approved graph redesign. | D:H | ☐ |
| H14 | Link hero's collection name vs existing Back/Explore? | Better deep-link escape, but separate routing/accessibility work. | D:M | ☐ |
| H16a | Retain “Mixed” alternative vs withdraw? | Sixth label violates FR-04; narrow subject instead. **Resolved by existing authority** (closure rule): FR-04 allows only five labels and H1 requires exactly one per topic, so a “Mixed” label cannot be adopted by any answer here. No response needed. | R:H | Resolved by FR-04 and H1 |
| H16b | Retain evidence ranges vs withdraw? | Range defeats one accurate topic label. H1. **Resolved by existing authority** (closure rule): a label range would give one topic more than one label, which H1 forbids. No response needed. | R:H | Resolved by H1 |
| H16c | Per-claim badges vs separate derived wording review? | Reject badge proliferation; Q17 may derive wording, not new stored labels. | R:H | ☐ |
| H17 | Pursue unlabelled navigation topics vs withdraw? | V1 check and H1 prohibit; collection already navigates. **Resolved by existing authority** (closure rule): H1 keeps navigation in collection pages and FR-04 requires a label on every topic (`ck_topic_evidence_required`). No response needed. | R:H | Resolved by H1 and FR-04 |
| P7a | Single RELEVANT_TO vs specific vocabulary? | Use generic only for justified conceptual comparisons, not orbital facts; shared review with batch. | M:H | ☐ |
| P7b | “Related to” vs “Relevant to” forward? | Prefer natural “Related to”; specific explanation carries meaning. P7a. | A:M | ☐ |
| P7c | Explicit “Related to” inverse vs directional wording? | Only for symmetric relevance, not causal directions. P7a. | A:H | ☐ |
| P8 | Hook + plain six sections vs immediate schema change? | Use short/long text for drafts only; plain paragraphs do not satisfy structured known/unknown rendering or settle Q17. | M:H | ☐ |
| P9 | Align CLAUDE.md to four visual classes vs leave three? | Separately authorise documentation alignment; name V1 limitations and D27 target. No edit here. | A:H | ☐ |
| R11.4 | experience_topic vs scientific edge? | Existing join for attachments avoids synthetic evidence. No attachment granted. | A:H | ☐ |
| R12.2 | Future content batch vs M4 batch 1 or wait for Expansion? | Ordinary atlas content when individually ready. Drop fixed totals and “children”; no experience gate. | M:H | ☐ |
| R12.3 | Preserve roadmap vs seek rescheduling? | Avoid scope creep; schedule remains outside this review regardless. | A:H | ☐ |

### 4.3 Each search term is a decision

Question per row: include this exact alias on this target or omit it? `+` proposed, `−` discouraged, `w` withdrawn in research (not an owner disposition). **R** here always recommends excluding the alias. H11-BT=P5; H11-other is the remaining future rows. B-prefixed IDs are local batch proposals. All depend on the named topic, final spelling, case/accent collision checks and search tests. No alias creates a subject or a relationship.

| ID | Target: alias | Benefit versus risk | Advice | Owner |
|---|---|---|---|---|
| H11-BT1 | + Branching: alternate reality | Singular phrasing; clear speculative intent. | A:H | ☐ |
| H11-BT2 | + Branching: alternate timeline | Direct match without changing title. | A:H | ☐ |
| H11-BT3 | − Branching: Loki | Recognition but fiction-specific and unchecked. | R:H | ☐ |
| H11-BT4 | − Branching: multiverse | Broad discovery misroutes cosmology. | R:H | ☐ |
| H11-BT5 | w Branching: parallel universes | D §1a example stale; BT-05 spans multiple subjects. | R:H | ☐ |
| H11-M1 | + Many-Worlds: many worlds | Useful unhyphenated form; test tokenisation. | A:M | ☐ |
| H11-M2 | + Many-Worlds: Everett interpretation | Historical search; avoid implying all versions identical. | A:M | ☐ |
| H11-M3 | − Many-Worlds: parallel worlds | Captures fiction and cosmology too. | R:H | ☐ |
| H11-C1 | + Cosmology: bubble universes | Useful only if inflationary models covered. P2. | A:M | ☐ |
| H11-C2 | − Cosmology: eternal inflation | Mechanism, not a synonym. | R:H | ☐ |
| H11-G1 | + Gap: interstellar travel | Strong discovery; broad intent could bury craft. Test ranking first. | E:M | ☐ |
| H11-G2 | + Gap: travel to the stars | Plain language; same broad intent risk. Test after H5b. | E:M | ☐ |
| H11-G3 | + Gap: interstellar distances | Precise context query. | A:H | ☐ |
| H11-G4 | − Gap: Voyager 1 | Mission name misidentifies subject despite H6-V. | R:H | ☐ |
| H11-G5 | − Gap: Parker Solar Probe | Same catalogue risk, H6-P. | R:H | ☐ |
| H11-G6 | − Gap: IKAROS | Demonstration is not the whole topic. | R:H | ☐ |
| H11-L1 | + LS: Breakthrough Starshot | Named case helps discovery if R3.3b retained; distinguish programme. | A:M | ☐ |
| H11-L2 | + LS: light sail | Too broad alone; prefer “laser sail” subject to collision test. | M:M | ☐ |
| H11-L3 | w LS: solar sail | Would conflate sunlight and external laser. | R:H | ☐ |
| H11-A | + AM: antimatter rocket | Useful propulsion term, not operational status. | A:M | ☐ |
| H11-S | + GS: generation starship | Specific equivalent. | A:H | ☐ |
| H11-W1 | + WD: Alcubierre drive | Named example, not every metric. | A:M | ☐ |
| H11-W2 | + WD: warp bubble | Common geometry term; avoid engine promise. | A:M | ☐ |
| H11-T | + TD: twin paradox | Well-known example if explained on page. | A:M | ☐ |
| B-A1 | + TRAPPIST-1e: TRAPPIST-1 e | Archive spelling aids exact match. | A:H | ☐ |
| B-A2 | + Proxima Centauri b: Proxima b | Usual shorthand; not the star. | A:H | ☐ |
| B-A3 | + K2-18 b: K2-18b | Spacing variant. | A:H | ☐ |
| B-A4 | + K2-18 b: EPIC 201912552 b | Host identifier alone insufficient; verify planet designation. | E:H | ☐ |
| B-A5 | + Fermi: Where is everybody? | Historical question; verify quotation against F-S1. | E:M | ☐ |
| B-A6 | + Fermi: Fermi's question | Useful shorthand if page retains historical framing. | A:M | ☐ |
| B-A7 | + M87*: M87 black hole | Avoid punctuation dependence. | A:H | ☐ |
| B-A8 | + M87*: Messier 87 black hole | Expanded catalogue name; subject explicit. | A:H | ☐ |
| B-A9 | + M87*: M87 star | May imply stellar object; avoid. | R:H | ☐ |
| B-A10 | + Wormholes: Einstein–Rosen bridge | A subtype, not a traversable synonym. Use only if distinction central. | M:M | ☐ |
| B-A11 | + Wormholes: wormhole | Singular; check redundancy. | A:M | ☐ |
| B-A12 | + Big Bang: Big Bang | Redundant if display name already matches; test before adding. | D:M | ☐ |
| B-A13 | + Big Bang: Big Bang theory | Science intent except entertainment ambiguity; test. | E:M | ☐ |

### 4.4 Relationship ballot

For each pair, **retain this candidate for the stated explanation, or exclude?** First 16 follow D §2.0a in order, then N §9, then batch README. `+` previously supported, `−` unsupported, `~` partial or new. In §§4.3–4.4 APPROVE always means include the alias or retain the pair for review, even for `−` or `w`; REJECT means exclude. H10, P7 and D10 apply independently. Generic theory does not establish a link to a particular object. Exact record fields remain future gates. One stored direction; inverse view only. B-V1–3 ask about vocabulary, not pairs.

| ID | Proposed endpoints | Evidence, utility and limitation | Advice | Owner |
|---|---|---|---|---|
| E01 | + Many-Worlds ↔ cosmological multiverse | BT-05 compares taxonomic levels, not equivalence. Attribute the taxonomy. | M:H | ☐ |
| E02 | + Branching ↔ Many-Worlds | BT-05 supports branching analogy, not fictional premise. Explicit contrast only. | M:H | ☐ |
| P6a | + Branching ↔ cosmological multiverse | BT-05 distant copies under assumptions, not branching time. Only if A3 explicitly discusses Level I; otherwise omit. | M:M | ☐ |
| E04 | − Branching ↔ Wormholes | Time pointer under H4 is not evidence of alternate realities. | R:H | ☐ |
| E05 | + TD ↔ Wormholes | BT-09 discusses twin paradox plus assumed shortcuts, not TD causing tunnels; require precise explanation. | M:M | ☐ |
| E06 | + LS ↔ Gap | SC-06 addresses interstellar distances directly; conditional design. | A:H | ☐ |
| E07 | + GS ↔ Gap | SC-16 models a population across a journey, not a workable ship. | A:M | ☐ |
| E08 | + WD ↔ Gap | SC-08 mathematical distant-star argument only; qualify, not “solves”. | M:H | ☐ |
| E09 | + TD ↔ Gap | SC-08 describes elapsed-time difference; reinforce with SR text before quantitative use. | A:M | ☐ |
| E10 | − AM ↔ Gap | SC-13 cites Frisbee; citation alone insufficient. N12b. | E:H | ☐ |
| E11 | + WD ↔ Wormholes | SC-08 compares exotic matter in specific models; avoid universal requirement. | M:H | ☐ |
| E12 | + Cosmological multiverse ↔ Big Bang | BT-06 inflation scenario only; distinguish hot early phase from inferred origin. P2. | M:H | ☐ |
| E13 | + GS ↔ Proxima b | SC-16 names destination, not habitability. Preserve preprint context. | A:M | ☐ |
| P6b | ~ Gap ↔ Wormholes | SC-21 abstract directly discusses theoretical interstellar travel. Restore narrow candidacy, not passage or engine. Full review before use. | M:H | ☐ |
| E15 | − Gap ↔ Proxima b | SC-06 system ≠ planet. Seek direct mission claim, not just star distance. | E:H | ☐ |
| E16 | − Gap ↔ Fermi | Similar scale is not an evidenced relationship. | R:H | ☐ |
| E17 | ~ NL ↔ TD | **Applies only if N3a exists (H7-NL MODIFY).** SC-08 connects relativistic travel to proper time, not feasibility. N3a. | A:H | ☐ |
| E18 | − NL ↔ AM | **Applies only if N3a exists.** Rest-energy arithmetic alone cannot select propulsion. | R:H | ☐ |
| B-E1 | TRAPPIST-1e → TRAPPIST-1 | Gillon/Agol host relation, check published tables; not reciprocal storage. | A:H | ☐ |
| B-E2 | Proxima b → TRAPPIST-1e | Two discovery papers do not establish similarity. Specify common observable and direct comparison. | E:H | ☐ |
| B-E3 | K2-18 b → Proxima b | Weak class similarity risks equating environments. | R:H | ☐ |
| B-E4 | K2-18 b → Fermi | Molecular retrieval does not demonstrate extraterrestrial technology. | R:H | ☐ |
| B-E5 | Dark matter → Big Bang | Planck constrains densities via CMB under a model, not through an event. Prefer narrower target after proof. **APPROVE retains Big Bang as the target;** a narrower target needs MODIFY and a topic that does not yet exist. | E:H | ☐ |
| B-E6 | M87* → Wormholes | W-S4 generic ER=EPR does not concern this observed object. | R:H | ☐ |
| B-V1 | ORBITS “Orbits” / “Host star of” vs generic? | Precise for planet→star only; inverse fails for nonstellar hosts. Restrict domain. | M:H | ☐ |
| B-V2 | SIMILAR_TO “Similar to” both ways vs omit? | Vague without a dimension and evidence. Wait for qualifying edge. | D:H | ☐ |
| B-V3 | CONSTRAINED_BY “Measured through” / “Helps measure” vs omit? | Words overstate inference; prefer “Constrained by” / “Constrains” if supported. B-E5. | M:H | ☐ |

### 4.5 Topic identity and inclusion

Added 18 December 2026. Checklist §1 requires owner approval of each topic's slug and name, and its collection is a review check. Values come from the dossiers ([batch README](../m4-batch-1/README.md), each dossier §§1–2) and the proposed hierarchy (D §5). Components already decided elsewhere are cited, not asked again. **APPROVE approves exactly the values named in the row**, and only if the topic is included. MODIFY must state the replacement value. Slugs follow `^[a-z0-9-]{1,120}$`.

| ID | Proposal / alternative | Trade-off, boundary and dependency | Advice | Owner |
|---|---|---|---|---|
| INC-MW | Create a separate ordinary topic for the Many-Worlds Interpretation vs no separate page? | **Answered by owner decision (H3, 16 December 2026, confirmed 19 December 2026; see the H3 structure entry in the locked record): a separate dedicated topic. The field is left blank on purpose and needs no answer.** Earlier analysis: H3 (locked) requires Many-Worlds to be explained only on its own page but does not create that page; decision-review row 1.2, which recommended it, was never answered. A page gives the interpretation its own label and literature (BT-01; BT-03 is HOLD). Without it, Branching's plain-text mention has nowhere to point. APPROVE includes the subject only: identity IDENT-MW, label R2.2, copy COPY-A2, aliases H11-M*, edges E01 and E02. | A:M | ☐ |
| INC-CM | Create a separate ordinary topic for the Cosmological Multiverse vs no separate page? | **Answered by owner decision (H3, 16 December 2026, confirmed 19 December 2026; see the H3 structure entry in the locked record): a separate dedicated topic. The field is left blank on purpose and needs no answer; its label (P2) is still open.** Earlier analysis: Same H3 basis as INC-MW. Inclusion does not settle the label: P2 needs contemporary sources first, and BT-06/07 support particular models only. Under H1 the topic cannot be published until P2 is answered. APPROVE includes the subject only: identity IDENT-CM, label P2, copy COPY-A3, aliases H11-C*, edges E01, P6a and E12. | A:M | ☐ |
| INC-BB | Include the Big Bang dossier as a topic vs omit? | The other eight batch topics have inclusion rows (B-Ts–B-Tw); B-Tb asks only its name. A core anchor for hot early-universe evidence (B-Lb, hot phase only); the risk is overreach into inflation or a known first instant (B-Cb). APPROVE includes the subject only: name B-Tb, identity IDENT-BB, label B-Lb, status B-Ub, copy B-Cb. | A:H | ☐ |
| IDENT-TR | TRAPPIST-1: name “TRAPPIST-1”, slug `trappist-1`, collection `stars-galaxies`? | Single proposal ([dossier §§1–2](../m4-batch-1/trappist-1.md)). The star, not the system (B-Ts). Only if B-Ts. | A:H | ☐ |
| IDENT-TE | TRAPPIST-1e: name “TRAPPIST-1e”, slug `trappist-1e`, collection `exoplanets-life`? | Blueprint v0.3 vertical-slice slug. The archive spelling “TRAPPIST-1 e” is alias B-A1, not the name. Only if B-Te. | A:H | ☐ |
| IDENT-PB | Proxima Centauri b: name “Proxima Centauri b”, slug `proxima-centauri-b`, collection `exoplanets-life`? | The full designation keeps the planet distinct from the star; “Proxima b” is alias B-A2. Only if B-Tp. | A:H | ☐ |
| IDENT-K2 | K2-18 b: name “K2-18 b”, slug `k2-18-b`, collection `exoplanets-life`? | Spaced designation; “K2-18b” is alias B-A3. Only if B-Tk. | A:H | ☐ |
| IDENT-DM | Dark matter: name “Dark matter”, slug `dark-matter`? | Collection is COLL-DM. Only if B-Td. | A:H | ☐ |
| IDENT-FP | Fermi paradox: name “Fermi paradox”, slug `fermi-paradox`? | Collection is COLL-FP. If B-Tf narrows the subject to proposed resolutions, check that the name still describes it (H2). Only if B-Tf. | A:M | ☐ |
| IDENT-M87 | M87*: name “M87*”, slug `m87-black-hole`, collection `black-holes`? | `*` is not allowed in slugs, and `m87-black-hole` is clearer than `m87-star`. Expanded names are aliases B-A7 and B-A8. Only if B-Tm. | A:H | ☐ |
| IDENT-WH | Wormholes: name “Wormholes”, slug `wormholes`, collection `multiverse-theory`? | One topic serves batch 1 and the future hierarchy (N4a reuses it), never a separate craft page. Only if B-Tw. | A:H | ☐ |
| IDENT-BB | Big Bang: slug `big-bang`, collection `universe-origins`? | Name is B-Tb; the slug fits either name. Only if INC-BB. | A:H | ☐ |
| COLL-DM | Dark matter in `cosmic-mysteries` vs `universe-origins`? | The dossier's “Approved collection” heading offers both, so placement is not approved. Cosmic Mysteries foregrounds the open question of its nature (the dossier's reason); Universe & Origins reflects its role as a parameter of the standard cosmological model. A topic has one collection. B-F4 (dark energy) raises the same choice. | A:M | ☐ |
| COLL-FP | Fermi paradox in `cosmic-mysteries` vs `exoplanets-life`? | The dossier recommends Cosmic Mysteries because the topic is an open question rather than an object; Exoplanets & Search for Life would place it beside the search programmes. Neither is approved. | A:M | ☐ |
| IDENT-BT | Branching: slug `branching-timelines`, collection `multiverse-theory`? | Name and label are locked (H3); slug and collection are not. D §5 places it in Multiverse & Theoretical Physics. The slug is shorter than the title. | A:M | ☐ |
| IDENT-MW | Many-Worlds: name “Many-Worlds Interpretation”, slug `many-worlds-interpretation`, collection `multiverse-theory`? | Names an interpretation, not a claim that worlds exist (R2.2, COPY-A2). Only if INC-MW. | A:M | ☐ |
| IDENT-CM | Cosmological Multiverse: name “Cosmological Multiverse”, slug `cosmological-multiverse`, collection `multiverse-theory`? | D §5 placement. The name covers both Level I copies and Level II bubbles only if COPY-A3 covers both. Only if INC-CM. | A:M | ☐ |
| IDENT-GAP | Context topic slug `interstellar-gap`? | Title is H5b; collection is fixed by H5a; H5b states “No slug decision”. The slug fits both the working and the suggested title. | A:M | ☐ |
| IDENT-LS | Light-sail topic in `future-spacecraft`? | Name and identifier are R3.3a; this row asks only the collection. Only if R3.1-LS. | A:H | ☐ |
| IDENT-AM | Antimatter propulsion: name “Antimatter propulsion”, slug `antimatter-propulsion`, collection `future-spacecraft`? | Names the propulsion concept, consistent with H8-AM. Only if R3.1-AM. | A:M | ☐ |
| IDENT-GS | Generation ships: name “Generation ships”, slug `generation-ships`, collection `future-spacecraft`? | “Generation starship” is alias H11-S. Only if R3.1-GS. | A:M | ☐ |
| TITLE-WD | Warp topic title: working name “Warp drive” vs a title naming the spacetime geometry? | The title fixes the subject under H2. “Warp drive” names a vehicle, which FR-04 maps to SPECULATIVE; a geometry title is what makes H8-WD's THEORETICAL true. No geometry title has been drafted or reviewed, so MODIFY must supply the wording. Answer together with H8-WD; R3.1-WD is inclusion only. | M:M | ☐ |
| IDENT-WD | Warp topic: slug `warp-drive`, collection `future-spacecraft`? | The slug follows the working name; if TITLE-WD changes the title, the slug should follow (MODIFY with the value). Single proposed collection (D §5). Only if R3.1-WD. | M:M | ☐ |
| IDENT-TD | Time dilation: name “Time dilation”, slug `time-dilation`? | H4 (locked) decides that the topic exists; its collection is H9. | A:H | ☐ |
| IDENT-NL | Crewed starship topic: slug `near-light-speed-starships`, collection `future-spacecraft`? | **Applies only if H7-NL is answered MODIFY to create N3a.** If N3-name adopts the crewed title, align the slug (MODIFY with the value). | M:M | ☐ |

## 5. Experiences, visuals and research

[Timeline Explorer](branching-timeline-experience.md) §§3–9; [Beyond the Stars](journey-beyond-stars-experience.md) §§3–10; N §§6–10. T=Timeline; S=spacecraft. “Keep” is concept review only. Respect D1–D20, including user-controlled entry, accessible static equivalents, no mandatory motion, no audio autoplay, no companion on poster, and no operational shortcuts. Explicit labels for experience and referenced topic are not per-section badges.

| ID | Proposal / alternative | Advantage, cost and dependency | Advice | Owner |
|---|---|---|---|---|
| H18a-T | Branching only vs several topic slots? | Natural framing, avoids consuming physics slots. H3; ensure atlas coverage. R7.5. | A:H | ☐ |
| H18a-S / N8 | Gap only vs concept topic or multiple? | Preserves slots but risks making optional context the gateway. Test direct gallery entry before choosing. R7.5. | D:H | ☐ |
| H18b-T | SPECULATIVE vs THEORETICAL? | Whole scenario unconfirmed; explicitly contrast measured clocks. R2.7. | A:H | ☐ |
| H18b-S | SPECULATIVE vs label of host? | Imagined voyages define experience, independent of host. R2.7. | A:H | ☐ |
| H18c-T | Expansion: Later vs request milestone? | Fits D2, reduces scope; longer wait. R12.1. | A:H | ☐ |
| H18c-S | Expansion: Later vs request milestone? | Vault-class content outside releases, no new commitment. R12.1. | A:H | ☐ |
| R6.1-main | Sourced Big Bang path vs quiz? | Use supported epochs only, not a known first instant; separate inflation hypothesis. Audit F15/16. | M:H | ☐ |
| R6.1-A | Quantum branch vs omit? | Explain interpretation with labelled coin analogy, not real split or personal choice. BT-01. | M:H | ☐ |
| R6.1-B | Bubble branch vs omit? | Use separate conditional model, not an event on a measured timeline. BT-06/07, P2. | M:H | ☐ |
| R6.1-nav | Premise, assumptions, comparison, return vs linear lesson? | Keep VIS-C7 pattern. Return changes view, never a claim of crossing branches. | A:H | ☐ |
| R6.2 | Fiction entry only vs fiction branch? | Distinct story frame avoids a fourth physical mechanism. FIC; generic fallback. | A:H | ☐ |
| R6.3 | Returning twin branch vs no twins? | Keep as two worldlines in one spacetime beside branches; reunion ≠ switching realities. H4, X-01. | M:H | ☐ |
| R6.4 | More counterfactuals now vs later? | Variety costs assumption audits; wait for comprehension evidence. | D:H | ☐ |
| R6.5 | Flat diagram in shell vs pure 2D vs 3D path? | Shell for continuity, semantic HTML/static equivalent; no geometry suggesting places. Compare against pure 2D later. | A:M | ☐ |
| R6.6 | 2D parallax first vs immediate 3D? | Start static; add motion only for tested benefit, not implied spatial distance. | M:M | ☐ |
| R6-test | Test shell vs flat and depth options now vs prototype? | No valid comprehension test without stimuli. Include keyboard and reduced motion. | D:H | ☐ |
| N7a | Evolve one experience vs two? | Avoid duplicated models and slots. Retain comparison depth rather than a second journey. | A:H | ☐ |
| N7b / R6.8a | The Hangar vs Beyond the Stars vs Journey Beyond the Stars? | Prefer **Beyond the Stars** for scope; Hangar names the opening space, not a promise of flight. “Journey” risks L4 confusion. | M:M | ☐ |
| R6.8b | Chapter “The Voyage” vs neutral heading? | Use “Journey scenarios” only for eligible profiles; no chapter number until structure settled. | M:M | ☐ |
| R6.7-path | Five chapters vs seven Hangar stops? | Open directly on concept bays, fold Gap into optional comparison, keep inspection available. No compulsory benchmarks. N1a/H5a. | M:H | ☐ |
| R6.7-inspect | Inspection Bay vs no inspection? | Rotate and inspect sourced hotspots with keyboard/text alternatives; a diagram is enough for geometry. N2. | A:H | ☐ |
| R6.7-race | Race to Proxima vs comparator? | Use comparator, not race: distinguish flyby, stop, peak, average, frame and unsupported rows. SC-22. | M:H | ☐ |
| R6.7-ladder | Ranked warp energy ladder vs annotated cases? | Reject ranking unlike metrics, units and wall assumptions. SC-09–12. | R:H | ☐ |
| N7-challenge | Always-visible challenge board vs optional detail? | Keep one critical limitation visible, expand evidence on request; preserves mobile space. | M:H | ☐ |
| N9 | Science/Concept switch vs single annotated view? | Same facts, tier, qualifiers and limitations in both, sources always reachable. Test comprehension and focus preservation. | A:M | ☐ |
| N13a | Descriptive topics vs codenames? | Clarity and search outweigh drama; not a specific title vote. | A:H | ☐ |
| N13b | Optional exhibit codenames vs descriptive only? | Hold until distinct invented names and confusion checks exist. Never imply a real programme. | D:M | ☐ |
| J-V | Voyager baseline voyage vs comparison? | Comparison only; not flying toward Proxima. SC-01. | M:H | ☐ |
| J-P | Parker comparison vs voyage? | Keep peak as context, not a sustained transit prediction. SC-03. | A:H | ☐ |
| J-I | IKAROS entrance bay vs sail comparison? | Pair with LS, avoid mission-first entrance. SC-04/26. | M:H | ☐ |
| J-L | Laser flyby scenario vs inspection? | Diagram of a named point design, no invented arrival or braking. SC-06/07. | M:H | ☐ |
| J-A | AM nozzle cutaway vs flight? | Simulation only, no ship speed. SC-13. | A:H | ☐ |
| J-G | Generation voyage vs inspection? | Show one conditional demographic sequence, not a functioning habitat or guaranteed survival. SC-16. | M:H | ☐ |
| J-N | NL selectable dual clock vs still? | **Applies only if N3a exists.** Model not instrument; wait for N10 and source-backed bounds. | E:H | ☐ |
| J-W | Warp inspection vs omit? | Diagram of assumptions; passive marker, no engage button or passage. SC-08. | A:H | ☐ |
| J-IG | Andromeda point voyage vs text panel? | Keep scale and licensed observation first; conditional clocks gated by N5a. | M:H | ☐ |
| R6.9-T | Companion as external selection marker vs none? | Optional orientation; redundant with text, never inside diagram or poster. | A:M | ☐ |
| R6.9-S | Companion at entrance only vs aboard? | No false crew or ungrounded size comparison. Never on poster. | A:H | ☐ |
| Q-U | Schedule companion now vs later? | Visual direction does not set delivery; wait for M6/M7 review. | D:H | ☐ |
| R7.1 | Both types conceptual only vs register now? | Existing allowlist only; names below are proposals, not API tokens. | A:H | ☐ |
| R7.2 | WHAT_IF vs TIMELINE_EXPLORER? | WHAT_IF suits scenarios but does not require generic runtime. Working term only. **Inconsistent with R7.3 and B-Jtype,** which defer the same kind of naming choice. The experience contract adds a type “only together with an approved experience that uses it”, so this name has no effect until then. | A:M | ☐ |
| R7.3 | SPACECRAFT_JOURNEY vs shared guided type? | No known runtime contract or L4 scope; postpone vocabulary. | D:H | ☐ |
| R7.4-S | Store scenario records vs authored content? | VIS-C8 needs requirements, not ad hoc fields. | D:H | ☐ |
| R7.4-B | Store branch nodes vs authored sequence? | Branch reuse unknown; review after scenario shape. | D:H | ☐ |
| R7.4-A | Persist assumption records vs reviewed prose? | Need traceability, but no model agreed. Write assumptions in proposals now. | D:H | ☐ |

### 5.1 Presentation and assets

| ID | Proposal / alternative | Trade-off and dependency | Advice | Owner |
|---|---|---|---|---|
| R8.1 | Conceptual glass vs hologram? | Thin mist edges and grid distinguish invention; legible solid fallback. Not proof of transparency. | A:M | ☐ |
| R8.2-E | Matte documentary existing craft vs glossy? | Protect factual intent; render still is not a photo. | A:H | ☐ |
| R8.2-P | Blueprint annotations vs photoreal proposal? | Annotate sourced dimensions and show hypothetical status. SC-06. | A:H | ☐ |
| R8.2-R | Cutaways vs solid researched hulls? | Mark invented layout and distinguish component from ship. N §7. | M:H | ☐ |
| R8.3 | Cold key, dark fill, one glow vs ice rim? | Restrained lighting, no glow outlines; test contrast on small screens. | A:M | ☐ |
| R8.4-D | Illustrative diagrams vs scientific reconstruction? | Use ILLUSTRATIVE_VISUALIZATION unless reproducible quantitative basis. D27. | A:H | ☐ |
| R8.4-V | Artist impression for invented hull vs observation? | ARTIST_IMPRESSION plus Hypothetical; not a fifth class. | A:H | ☐ |
| R8.4-P | Observation for real photos vs generic real-craft badge? | Require actual capture and processing credits. Model renders excluded. | A:H | ☐ |
| R8.5-T | Illustrative + Hypothetical Timeline vs artist impression? | Only when fiction artwork outside composite; otherwise least observational class wins. FR-08. | M:H | ☐ |
| R8.5-S | Artist impression + Hypothetical Hangar vs illustrative? | Imagined vehicles govern composite even with real sky. | A:H | ☐ |
| POST-T | Timeline diagram poster vs story art? | One class-matched still, tags included; no companion. R8.5-T. | A:H | ☐ |
| POST-S | Opening poster with burned tier text vs caption? | Render concept view with persistent readable qualifier and accessible equivalent. Check localisation. | M:M | ☐ |
| R8.6 | Original fiction storyboard vs borrowed imagery? | Distinct prose framing and original art only, no Marvel assets or dashed class marks. FIC. | A:H | ☐ |
| R8.7a | Catalogue subset vs labelled illustrative sky? | Use illustrative unless viewpoint and positional accuracy matter. No fake coordinates. | M:H | ☐ |
| R8.7b | Select catalogue now vs Expansion? | Licence, epoch, coordinate transformation and device budgets unresolved. | D:H | ☐ |
| R8.8-T | IBM Plex Mono readouts, Inter labels vs single face? | Clear data distinction; check fonts, licensing and zoom. | A:M | ☐ |
| R8.8-M | Bottom sheets vs inline mobile detail? | Prefer nonblocking disclosure until focus, escape and collision tested. | M:M | ☐ |
| R8.8-R | Static reduced-motion default vs motion only? | Equal information, text not colour, manual exploration without camera motion. | A:H | ☐ |
| V-L | Thin sail and chip vs generic probe? | Show array schematically; zoom inset breaks scale so label it. SC-06. | M:H | ☐ |
| V-A | Nozzle coils and tanks vs component alone? | Draw simulated nozzle and conceptual paths; remove implied proven storage. SC-13. | M:H | ☐ |
| V-G | Rotating habitat cutaway vs exterior only? | Clearly invented interior; rotation not a sourced design or solved ecology. | M:M | ☐ |
| V-N | Shield and long spine vs symbolic craft? | **Applies only if N3a exists.** Label invented proportions; mass ratio cannot determine geometry. No working engine or crew interior. | M:H | ☐ |
| V-scale | Shared human/ship scale lineup vs separate comparisons? | Use sourced dimensions only; never infer sizes from energy or render. | M:H | ☐ |
| R9.1a | One master per craft vs copies? | Canonical version and provenance reduce drift; distinct design versions need identities. | A:H | ☐ |
| R9.1b | Hero/mobile GLBs and poster vs one model? | Start poster, derive variants to measured budgets. Asset preview ≠ required scene poster. | M:H | ☐ |
| R9.1c | Link every craft through topic_media MODEL_3D vs separate asset inventory? | Invented hull on Gap could imply evidence; audit mapping and reuse, no fake topics. | D:H | ☐ |
| R9.2a | External model/texture masters vs Git? | Respect D §3 D17, version URLs, provenance and integrity; no binaries here. | A:H | ☐ |
| R9.2b / Q-F | M8 S3/CloudFront default vs earlier hosting? | Resolve before integration; no infrastructure pulled forward without need. | D:H | ☐ |
| R9.3V | Model classification through reviewed migration vs V1 fallback? | D27 target is set; verify exact model/video coverage, data audit and test plan. Never relabel for storage. | D:H | ☐ |
| R9.3D | Dimension-source fields vs asset notes? | Preserve per-dimension notes now; design schema only when needed. | D:H | ☐ |
| LIC-N | Reuse NASA models/images vs original diagrams? | Check each creator, terms, attribution and modifications first. | E:H | ☐ |
| LIC-J | Reuse JAXA models/images vs original diagrams? | Separate rights review; agency publication is not reuse permission. | E:H | ☐ |

### 5.2 Derived facts and research priorities

| ID | Proposal / alternative | Trade-off and dependency | Advice | Owner |
|---|---|---|---|---|
| N10a | Show derived comparisons vs quotations only? | Allow conditional calculations only with cited inputs, units, uncertainty treatment, model bounds, frames and independent reproduction. | M:H | ☐ |
| N10b | Accept equations as standard vs obtain textbook? | Require named SR and photon-rocket references including derivation and units; none supplied. **APPROVE would accept the equations without a cited reference,** contrary to this advice and to the proposal's own §2.1 rule; to require a textbook, answer MODIFY. | E:H | ☐ |
| N10c | Put figures in ordinary pages vs experience only? | One reviewed fact per model on an appropriate topic; if none, omit from experience. No mixed badge on Gap. Q17. | M:H | ☐ |
| N10-KE | Energy/kg ladder vs qualitative? | Source γ and units; separate kinetic energy from propulsion budget and braking. §3. | E:H | ☐ |
| N10-MR | Display photon fuel bar vs omit? | Correct ratio subtraction, delivered mass and impossible idealisation. §3, N10b. | E:H | ☐ |
| N10-C | Cruise clocks vs none? | Constant velocity excludes acceleration/braking. SC-22, G6, N10b. | E:H | ☐ |
| N10-G | 1 g nearby clocks vs none? | Specify proper acceleration, reversal and endpoint frames. Check peak and rounding independently. Inputs use 4.22 ly from SC-22 (HOLD) and need G6. | E:H | ☐ |
| N10-I | Andromeda clocks vs scale only? | Flat stationary-target toy scenario, not cosmological prediction. N5a, SC-19. | E:H | ☐ |
| N10-S | GS average speed vs Parker comparison? | No equivalence to sustained performance. Reconcile study distance and transit assumptions first. | E:H | ☐ |
| N11a | Merge additions later vs parallel registers? | One authoritative register with dated inspection history. Update SC-21, add SC-29/30, no verification promotion. | A:H | ☐ |
| N12a | Read Armstrong–Sandberg vs omit? | Prioritise original paper; wrong Oxford PDF excluded. SC-20. | A:H | ☐ |
| N12b | Read Frisbee 2003 vs infer from nozzle? | Resolve mission and design evidence directly. SC-13. | A:H | ☐ |
| N12c | Read full Morris–Thorne vs abstract only? | Check assumptions before technical claims. P6b. | A:H | ☐ |
| N12d | Review Daedalus fusion vs stop at current set? | Useful design comparator, not automatic scope. | A:M | ☐ |
| N12e | Add nuclear-pulse research now vs wait? | New subject and sourcing burden; keep uncommitted. | D:M | ☐ |
| N12f | Add ramjet research now vs wait? | Distinct concept but no reviewed sources or priority case. | D:M | ☐ |
| N12g | Seek world-ship study vs rely on demographics? | Essential to distinguish social assumptions from engineering. | A:H | ☐ |

## 6. Batch 1 and shared scientific readiness

These decisions are distinct from H/N. [Batch README](../m4-batch-1/README.md) owner items 1–12 map respectively to C1–3; B-Ue; B-D; B-L; P7/B-V; FIC/B-F; B-G; P8; B-J4; B-ORDER; B-J; B-NASA. [TRAPPIST review §8](../m4-batch-1/REVIEW-trappist-1-and-1e.md) adds distance, habitability, star name and journey slots. [Visitor audit](../m4-batch-1/VISITOR-EXPERIENCE-CONTENT-AUDIT.md) G1–G6 and suggestions 1–11 are mapped below. Batch aliases and relationships already have fields in §4. No endorsement of seed records. For the nine dossiers, treat inclusion, copy, topic evidence and research status as separate owner choices; “NONE” means no status flag, not absence of science. B-T rows include a subject only; name, slug and collection are §4.5 rows, and Big Bang inclusion is INC-BB.

| ID | Proposal / alternative | Trade-off and dependency | Advice | Owner |
|---|---|---|---|---|
| B-ORDER | Give Branching and spacecraft priority in a future batch vs fill all collections first? | Prioritise one well-sourced concept and Branching after source checks, not breadth targets. R12.2. | M:M | ☐ |
| B-Ts | Include TRAPPIST-1 as star vs system? | Star owns distance and measured properties; distinguish system in prose. | A:H | ☐ |
| B-Te | Include TRAPPIST-1e vs omit? | Vertical slice; avoid atmosphere assumptions. | A:H | ☐ |
| B-Tp | Include Proxima b vs omit? | Distance anchor, not a destination known habitable. | A:H | ☐ |
| B-Tk | Include K2-18 b vs omit? | Excellent uncertainty example if the counter-analyses (K-S10, K-S11) carry equal prominence; they report insufficient evidence for DMS, not proof of absence. | A:M | ☐ |
| B-Td | Include Dark Matter vs omit? | Teaches inference; separate effects from particle identity. | A:H | ☐ |
| B-Tf | Include Fermi paradox vs omit? | Engaging question, but narrow to speculative resolutions for one honest label. | M:M | ☐ |
| B-Tm | Include M87* vs generic black hole? | Specific measured target; reconstruction limits. | A:H | ☐ |
| B-Tw | Include Wormholes vs omit? | Reusable theoretical anchor; no working tunnel. | A:H | ☐ |
| B-Tb | Long name “Big Bang and the origins of the universe” vs “The Big Bang”? | Prefer short; “origins” can imply a known first cause. | M:M | ☐ |
| B-Ls | Star OBSERVED vs ESTABLISHED? | Observed host; inferred parameters separately qualified. | A:H | ☐ |
| B-Le | Planet e OBSERVED vs HYPOTHESIS? | Confirmed planet, not atmosphere. | A:H | ☐ |
| B-Lp | Proxima b OBSERVED vs model label? | Radial velocity evidence, not direct imagery. P-S2. | A:H | ☐ |
| B-Lk | K2-18 b OBSERVED vs disputed topic? | Planet only. Do not place speculative biology under its badge. | A:H | ☐ |
| B-Ld | Dark matter ESTABLISHED vs HYPOTHESIS? | Frame gravitational evidence within standard interpretation; identity unresolved. D-S3/4. **The modification is the dossier's own two conditions** ([dark matter §5](../m4-batch-1/dark-matter.md)): the hook and overview say plainly that its nature is unknown, and research status is “Under investigation”. The second condition is **B-Ud**, which is recommended for research first (E). Approving B-Ld does not approve B-Ud. If B-Ud is rejected or deferred, revisit B-Ld. | M:H | ☐ |
| B-Lf | Fermi SPECULATIVE vs OBSERVED or HYPOTHESIS? | Only for proposed answers, not universal silence. Refocus B-Tf or hold. **The modification is to scope, not the label:** SPECULATIVE is advised only if B-Tf narrows the subject to proposed resolutions. If B-Tf includes the topic as drafted, the label must fit the paradox as a whole (H2) and should be revisited. B-Lf and B-Tf are answered separately. | M:M | ☐ |
| B-Lm | M87* OBSERVED vs ESTABLISHED? | Observed target; inferred mass not direct photograph. | A:H | ☐ |
| B-Lw | Wormholes THEORETICAL vs SPECULATIVE travel? | Dossier requires geometry; do not shift subject to transit. | A:H | ☐ |
| B-Lb | Big Bang ESTABLISHED vs mixed? | Hot early evolution only. Distinguish inflation by question or separate topic. “Mixed” is not one of the five labels (FR-04, H1), so it is not an available alternative. | A:H | ☐ |
| B-Us | Star NONE vs Under investigation? | Planet observations alone insufficient for a star-wide note. | A:M | ☐ |
| B-Ue | Planet e Under investigation vs NONE? | Confirm active atmosphere study beyond C2/C3 dates; time-bound note. | E:H | ☐ |
| B-Up | Proxima NONE vs active? | No specific active investigation in proposed note. | A:M | ☐ |
| B-Uk | K2 Under investigation vs NONE? | K-S16/17 excerpts incomplete; review exact programme, not hype. | E:H | ☐ |
| B-Ud | Dark matter Under investigation vs NONE? | Identify active search and review date, not generic mystery. D-S6/8. **B-Ld depends on this row:** the dossier recommends ESTABLISHED for dark matter only with this status set. Answering B-Ud does not answer B-Ld. | E:M | ☐ |
| B-Uf | Fermi NONE vs active? | Search programmes do not automatically flag every explanatory question. | A:M | ☐ |
| B-Um | M87* NONE vs active? | Distinguish a new paper from a documented status. | A:M | ☐ |
| B-Uw | Wormholes NONE vs active? | Theory alone does not establish active observation. | A:H | ☐ |
| B-Ub | Big Bang Under investigation vs NONE? | Name open inflation question separately, check current source; do not undermine hot phase. | E:M | ☐ |
| B-Cs | Star copy vs revise? | Limit generalisations to e, explain contamination and source stellar unknown. C1/C3. | M:H | ☐ |
| B-Ce | Planet copy vs revise? | “In the habitable zone, might support liquid water with the right atmosphere”, not “habitable”. Prefer “almost weekly”; avoid air claim. | M:H | ☐ |
| B-Cp | Proxima copy vs revise? | Minimum mass, not actual mass or known surface. Check historical discovery vs confirmation. | M:H | ☐ |
| B-Ck | K2 copy vs revise? | Keep methane separate from disputed DMS/DMDS. No life, ocean or surface inference. K-S6/8/10–13. | M:H | ☐ |
| B-Cd | Dark matter copy vs revise? | Lensing map is reconstructed; exclusions are model-specific. Separate evidence and composition. | M:H | ☐ |
| B-Cf | Fermi copy vs revise? | “No confirmed signal in these searches” not “no life”; no single Drake number. F-S1/2/4. | M:H | ☐ |
| B-Cm | M87* copy vs revise? | Identify shadow versus horizon and distinguish stellar/gas/image methods. M-S1/6–8. | M:H | ☐ |
| B-Cw | Wormhole copy vs revise? | Bridge ≠ traversable throat; hold 2022 debate until original read. W-S1/5–7. | M:H | ☐ |
| B-Cb | Big Bang copy vs revise? | No measured first instant; remove cut-off Hubble values and unsupported multiverse expansion. BB-S5/8/9. | M:H | ☐ |
| B-NASA | Catalogue descriptions only vs measurement authority? | Keep as locator, not disputed numbers or classes. P-S4, K-S15. | A:H | ☐ |
| B-G1 | One glossary source vs term-specific citations? | Reuse a reviewed glossary where exact; exceptions per term. None selected. | M:H | ☐ |
| B-G2 | Background sourcing pass vs assume common knowledge? | Audit every G claim before use; extra time prevents unsourced causal explanations. | A:H | ☐ |
| B-F | Separate fiction treatment vs evidence badge? | Plain “In fiction” now; distinct component later, not a visual class. H12. | M:H | ☐ |
| B-X1 | Focus/tap glossary vs inline only? | Preserve first inline definition; interaction needs keyboard proof. | D:M | ☐ |
| B-X2 | Certainty strip vs existing label? | No new score, repeated badge or confidence field; Q17. | D:H | ☐ |
| B-X3 | Fiction component vs paragraph? | Useful visual boundary, requires model and accessible rendering. P8. | D:H | ☐ |
| B-X4 | Science disclosure vs flat detail? | Keep essential caveats visible; uncertainty and full basis expandable. Q17. | M:H | ☐ |
| B-X5 | Question-led routes vs graph only? | Editorial routes are not scientific edges; wait for legitimate destinations. | D:M | ☐ |
| B-X6 | Next-question links vs names only? | Use real sourced links only, not overview lists. H10/H12. | M:H | ☐ |
| B-X7 | Planet comparison card vs separate pages? | Need comparable quantities and uncertainty, no inferred radii. Q17. | D:H | ☐ |
| B-X8 | TRAPPIST-1e overlay vs extra experience? | Fold E2 into planned viewer, no settled atmosphere. C1–3. Folding adds an overlay to the M6 planet viewer: a scope change to a Release 1 milestone, which needs its own approval. | M:H | ☐ |
| B-X10 | Silent default and reduced motion vs autoplay? | Preserve mandatory accessibility and sound settings; not a waiver vote. **Resolved by existing authority** (closure rule): reduced motion is required by FR-13 and autoplay audio is ruled out by Visual Guide §10. The audit suggestion cites FR-33, which exists only in `stash@{0}`; the tracked documents already require its substance. No response needed. | A:H | Resolved by FR-13 and Visual Guide §10 |
| B-X11 | Visitor comprehension checks vs readability alone? | Test uncertainty, not yes/no existence of life. Needs prototypes, no test claims now. | A:H | ☐ |
| B-J | E1+E3 combined Sun–Proxima–TRAPPIST journey vs two? | Avoid slot lock-in and overlap with Hangar. Wait for real distances, coordinates and distinct teaching task. Audit 9. | D:H | ☐ |
| B-J1 | Attach E1 to star vs leave slot? | Fits scale but distance unresolved. G1–7. **Depends on B-J:** assumes separate journeys. If B-J chooses one combined journey, the attachment must be answered again for that journey. | D:H | ☐ |
| B-J3 | Attach E3 to Proxima b vs planet viewer? | Consumes sole slot for a stellar distance. Wait. **Depends on B-J:** assumes separate journeys. If B-J chooses one combined journey, the attachment must be answered again for that journey. | D:H | ☐ |
| B-Jtype | JOURNEY vocabulary vs existing viewer? | Neither a generic new token nor misuse of PLANET_VIEWER now. R7.1. | D:H | ☐ |
| B-J4 | Separate wormhole prototype R1 vs R2 vs later? | FR-07 permits a clearly labelled illustrative prototype. **The documents conflict:** v0.3 §3 lists “Wormhole illustrative prototype” in the Release 2 (should) column, v0.3 §11 lists wormhole experiences as future enhancements with no milestone, and v0.4 §7.1 redefines Release 2 as M9–M17 without it. Per CLAUDE.md this conflict is for the owner to resolve; no answer here amends either Blueprint. No commitment. Clarify optional illustration separately from Expansion and N4. | D:H | ☐ |
| B-JT | Standalone approach-light-speed viewer vs clocks within Hangar? | Avoid duplicate TD slot; compare only after N10. | D:M | ☐ |
| B-JP | Separate parallel-universe scene vs Timeline? | Adds unsupported geography risk. Reuse explanatory comparison. | R:M | ☐ |
| B-JB | Falling into a black hole vs M6 visualisation? | Keep fall scenario later; no expansion of planned prototype. | D:H | ☐ |
| B-JG | Asterion vs GS documentary merger? | Retain separate fictional later concept. No engineering inference. APPROVE keeps a later fiction concept on record only. It has no topic, experience type, label, slot or schedule, and approves none of them. | A:H | ☐ |
| B-F1 | Higher dimensions topic vs wait? | Needs independent mathematical scope and sources. | D:H | ☐ |
| B-F2 | Habitable zone topic vs contextual note? | Useful cross-planet explanation; source definitions first. | E:M | ☐ |
| B-F3 | Alien life and technosignatures combined vs separate? | Distinguish chemical clues and technology searches. No Mixed label. | M:H | ☐ |
| B-F4 | Dark energy in Mysteries vs Origins? | Choose after deciding evidence vs expansion focus. | D:M | ☐ |
| B-F5 | Neutron stars and extremes now vs later? | No dossier; taxonomy Q10n first. | D:H | ☐ |

### 6.1 Batch visual proposals (dossiers §4)

Each asks whether to pursue the proposed visual versus omit/use plain text. All subject to FR-08, D27 and rights; no art commissioned.

| ID | Proposal | Benefit, constraint or missing evidence | Advice | Owner |
|---|---|---|---|---|
| BV1 | Star/Sun radius comparison | Scale useful after T-Ag and stellar review; neutral colour without source. | E:H | ☐ |
| BV2 | Transit light curve | Label illustration, not actual data. | A:H | ☐ |
| BV3 | Planet e atmospheric fingerprint | Method only; show possible absence of air. | M:H | ☐ |
| BV4 | Planet e rock vs nitrogen images | Hypothetical artist views; verify current compatibility, not exhaustive. C2. | E:H | ☐ |
| BV5 | Proxima wobble | State exaggerated motion and colour analogy. | A:H | ☐ |
| BV6 | Sun–Proxima light clock | Wait for SC-22 and G6; time compression explicit. | E:H | ☐ |
| BV7 | K2 ocean vs gas worlds | Artist alternatives; no equal probabilities or implied surface. K-S12–14. | M:H | ☐ |
| BV8 | K2 spectrum | Illustrative, not Webb data; do not draw contested detections. | A:H | ☐ |
| BV9 | Bullet Cluster overlay | Reconstructed mass layer may change composite class; audit method, licence and caption. | E:H | ☐ |
| BV10 | Trampoline gravity | Mark analogy, not literal gravitational mechanism. | M:H | ☐ |
| BV11 | Fermi recipe dial | False precision risk; prefer qualitative sensitivity until model sourced. | M:H | ☐ |
| BV12 | Search bubble | No single reach for all signals; source instrument, direction and epoch. | E:H | ☐ |
| BV13 | EHT image | Review rights and interferometric reconstruction class, not optical photo. | E:H | ☐ |
| BV14 | Ring light paths | Illustrative unless model and inputs justified; not actual gas. | M:H | ☐ |
| BV15 | M6 black-hole scene class | Determine from actual basis before assignment. | D:H | ☐ |
| BV16 | Folded wormhole grid | Illustrative + Hypothetical unless derived geometry. No traveller. | M:H | ☐ |
| BV17 | Planck map | Verify processed data provenance and licences. | E:H | ☐ |
| BV18 | Raisin bread | Label analogy, no implied external space or centre. | A:H | ☐ |
| BV19 | Ballooning inflation | Hypothetical; illustrative unless simulation sourced. | M:H | ☐ |

### 6.2 Measurement review queue

[Readiness §§1–5](../../TRAPPIST-1e_V2_SEED_READINESS.md) and [verification §§4–6](../../TRAPPIST-1e_SCIENTIFIC_VERIFICATION.md). Technical checks are dependencies, not questions settled by a vote. Local TP1–7 are publisher checks, not P1–7. V1/TP5–7: compare published versions and alternates; V2/TP1: mean period; V3/TP2: irradiation unit; V4/TP3: density mismatch; V5/TP4: temperature assumptions; V6: archive discrepancy; V7: Gaia; V8: Grimm reference. “Nine” includes an empty eccentricity slot: eight primary candidates, no primary eccentricity. No source use authorises a value. For rows below choose retain for verification vs withhold; never silently correct, zero-fill or attach archive provenance to a different paper value.

| ID | Proposal / alternative | Benefit and check | Advice | Owner |
|---|---|---|---|---|
| G1 | Use mirror vs direct ESA row? | Direct Gaia source 2635476908753563008 and diagnostics required. **APPROVE would select the mirror, which this advice argues against;** to adopt the direct row, answer MODIFY. | E:H | ☐ |
| G2 | Raw inversion vs extrapolate correction vs bound? | Colour outside validated range; prefer justified bound, separate statistical/systematic errors. **APPROVE selects raw inversion;** to choose the bound, answer MODIFY. | E:H | ☐ |
| G3 | Bailer-Jones cross-check vs high-S/N rationale? | Check geometric distance or document why inversion is justified. | E:H | ☐ |
| G4 | Accept solution code vs consult release? | Confirm code 31 and missing pseudocolour. **APPROVE accepts the code unchecked;** to require consulting the release, answer MODIFY. | E:H | ☐ |
| G5 | DR3 citation only vs EDR3 lineage? | Verify original astrometry, bias and release references. **APPROVE selects the DR3 citation alone;** to require the EDR3 lineage, answer MODIFY. | E:H | ☐ |
| G6 | Adopt parsec/light-year conversion vs hold? | Cite definitions and Julian year; shared SC-22 gate. **APPROVE adopts the conversion before the definitions are cited;** to hold, answer DEFER. | E:H | ☐ |
| G7 | Host-only distance vs duplicate planet value? | Keep on star, no duplicate; cross-topic display awaits Q17. | A:H | ☐ |
| T-dist | Show candidate distance vs withhold? | Withhold until G1–7 resolved; marker cannot bypass verification. | R:H | ☐ |
| T-unit | Symbol vocabulary vs prose? | Canonical reviewed units plus human labels, retain originals. | M:H | ☐ |
| T-zero | Blanket positivity vs individual ranges? | Reject blanket rule. Define each property's limits separately with its data; blanks are not zero. Per-property limits have no home in `property_definition` today; they need validator rules or new schema fields, which is a separate decision. | R:H | ☐ |
| T-rho | Earth units vs g/cm³? | Preserve original; normalise only after constant and density disagreement resolved. **Neither option is the advice:** keep each value in its original unit (`original_unit`) for now; answer MODIFY or DEFER. | E:H | ☐ |
| T-period | Agol osculating period as ordinary alternate vs distinct property? | Keep in notes unless distinct demand. Different definition, not comparable. | R:H | ☐ |
| T-axis | Report archive axis uncertainty discrepancy externally vs wait? | Confirm published table first. No external action here. **APPROVE would authorise contacting an outside archive,** an outward action that this advice does not support; to wait, answer DEFER. | E:H | ☐ |
| T-1d | Add planet d now vs wait? | Readiness §4.4 lacks complete dossier; honour batch list. | D:H | ☐ |
| T-1f | Add planet f now vs wait? | Same evidence gap, independent scope. | D:H | ☐ |
| B-D1 | “1,800 times dimmer” vs luminosity ratio? | Prefer “about 1/1,800 as luminous”, not apparent brightness. T-Du. | M:H | ☐ |
| B-D2 | One-eighth stellar width? | Approximation only; T-Mann and T-Ag. | E:H | ☐ |
| B-D3 | 9% stellar mass? | T-Mann primary and rounding check. | E:H | ☐ |
| B-D4 | 92% planet width? | Check radius ratio and publisher table. T-Ag. | E:H | ☐ |
| B-D5 | About 70% Earth mass? | Include stellar uncertainty. T-Ag. | E:H | ☐ |
| B-D6 | Two-thirds Earth irradiation? | Prefer about 65% after source and unit check, not exact fraction. **APPROVE keeps “two-thirds”;** to use the advised wording, answer MODIFY once checked. | E:H | ☐ |
| B-D7 | About six days? | Verify mean period definition, TP1. | E:H | ☐ |
| B-D8 | Star appears four times wider? | Hold for angular diameter, reference constants and propagated errors. | E:H | ☐ |
| B-D9 | Five times more dark matter? | Use “about five times as much” within fitted model. D-S4. | M:H | ☐ |
| B-D10 | Proxima about 4.2 ly? | G6 and SC-22; missing uncertainty not zero. | E:H | ☐ |

**Individual TRAPPIST-1e candidates.** For each row, retain this paper/property in the stated role for verification or omit it? TP- means proposed primary, TA- alternate. Retention preserves disagreement but requires a publisher-table, unit and uncertainty check for every value. It does not settle provisional selections, authorise storage or verify the paper. Each paper's use is separately reviewed in §8.3. **About the E code on these 26 rows:** retaining a candidate can be decided now. APPROVE keeps the paper/property as an unverified candidate in the stated role; REJECT drops it; DEFER leaves it pending. The named checks gate whether a candidate can become the primary value (checklist §6: values read in the source, primary selection owner-approved), not whether it may be kept for checking. No answer here selects, stores or verifies a value.

| ID | Retain candidate rather than omit? | Benefit and outstanding check | Cursor | Owner |
|---|---|---|---|---|
| TP-R | Agol radius as primary? | Consistent system fit; verify stellar radius and propagated errors. T-Ag. | E:H | ☐ |
| TA-R1 | Gillon radius as alternate? | Early baseline; compare stellar inputs before interpreting differences. T-Gi. | E:H | ☐ |
| TA-R2 | Grimm radius as alternate? | Comparison across fits; resolve stellar reference V8, T-Gr and T-Del. | E:H | ☐ |
| TA-R3 | Ducrot 3.6 µm radius as alternate? | Preserves band-specific fit; confirm channel and errors separately. T-Du. | E:H | ☐ |
| TA-R4 | Ducrot 4.5 µm radius as alternate? | Second band for comparison; do not merge with 3.6 µm. T-Du. | E:H | ☐ |
| TP-M | Agol mass as primary? | Transit-timing fit; check stellar mass scaling and uncertainty. T-Ag. | E:H | ☐ |
| TA-M1 | Gillon mass as alternate? | Early constraint; inspect asymmetric limits and stellar assumptions. T-Gi. | E:H | ☐ |
| TA-M2 | Grimm mass as alternate? | Timing comparison; verify stellar mass and error propagation. T-Gr. | E:H | ☐ |
| TP-P | Ducrot mean period as primary? | Matches ordinary recurrence; confirm definition and baseline, TP1 and T-Du. | E:H | ☐ |
| TA-P1 | Gillon period as alternate? | Historical ephemeris; check baseline against mean period. T-Gi, T-period. | E:H | ☐ |
| TA-P2 | Hirano period as alternate? | Short-baseline comparison; verify exact passage and discrepancy. T-Hi. | E:H | ☐ |
| TP-A | Agol semimajor axis as primary? | System scale; resolve archive uncertainty discrepancy before use. T-Ag, T-axis. | E:H | ☐ |
| TA-A1 | Gillon semimajor axis as alternate? | Early distance scale; check units and stellar assumptions. T-Gi. | E:H | ☐ |
| TA-A2 | Ducrot semimajor axis as alternate? | Transit comparison; distinguish physical from scaled axis. T-Du. | E:H | ☐ |
| TA-A3 | Grimm semimajor axis as alternate? | Dynamics comparison; verify stellar inputs and error magnitude. T-Gr. | E:H | ☐ |
| TP-I | Agol inclination as primary? | System geometry; check reference plane, units and errors. T-Ag. | E:H | ☐ |
| TA-I1 | Gillon inclination as alternate? | Earlier transit fit; compare angle convention and limits. T-Gi. | E:H | ☐ |
| TA-I2 | Ducrot inclination as alternate? | Transit geometry comparison; check reference plane and units. T-Du. | E:H | ☐ |
| TP-T | Ducrot equilibrium temperature as primary? | Model comparison only, not surface temperature; verify irradiation and zero albedo. TP2/4, T-Du. | E:H | ☐ |
| TA-T1 | Gillon equilibrium temperature as alternate? | Compare estimates only under compatible albedo and redistribution assumptions. TP4, T-Gi. | E:H | ☐ |
| TP-D | Agol density as primary? | Consistent fit; resolve density mismatch and unit reference. TP3, T-rho, T-Ag. | E:H | ☐ |
| TA-D1 | Grimm density as alternate? | Earlier inference; check reference density and original uncertainty. T-rho, T-Gr. | E:H | ☐ |
| TA-D2 | Gillon density as alternate? | Historical inference; verify units before comparing mass/radius fits. T-rho, T-Gi. | E:H | ☐ |
| TP-S | Agol insolation as primary? | Irradiation comparison; verify reference flux and formula. TP2, T-Ag. | E:H | ☐ |
| TA-S1 | Gillon insolation as alternate? | Earlier flux estimate; check stellar luminosity and normalization. TP2, T-Gi. | E:H | ☐ |
| TA-S2 | Ducrot insolation as alternate? | Cross-check temperature inputs; confirm irradiation unit and definition. TP2, T-Du. | E:H | ☐ |

Other dossier §7 facts remain **research inputs**, not proposed primary selections. Check star mass/radius/temperature/luminosity attribution; Proxima minimum mass, orbital period, discovery method and year; K2 radius by epoch, host type, period, distance, irradiation, retrieval significance; dark matter lensing offset, model densities and LZ confidence bound; M87 ring diameters, contrast, polarisation, mass by method, wavelength and distance; Big Bang CMB temperature, last scattering and model parameters. Do not invent independent seed choices where no value, source, range, `value_kind`, evidence label, publication date or uncertainty review has been submitted. Those require row-level review later. Fermi and Wormholes propose no measured journey.

## 7. Other named platform questions

Separate from research scope. [Homepage open items](../../Exoverse%20%E2%80%94%20Homepage%20Visual%20Breakdown.md), Visual §16, SRS Q7–11, base Q1–6 and delta Q12–17. Old planning prompts are flagged, not presumed live blockers. [Scope alignment §7](../../Exoverse%20%E2%80%94%20Scope%20Alignment%20ML,%20AI%20Assistant%20and%20Roadmap.md) is a draft, not authority. A1's status-as-Hypothesis hint conflicts with Blueprint D17. A2–A9 and A-Q1/2/4/5 overlap recorded Blueprint D18–D26, the release split, budget and existing documents; no second approval of those constraints. A7 evaluation and A10 presentation questions below do not authorise a stack change.

| ID | Proposal / alternative | Trade-off, gate or conflict | Advice | Owner |
|---|---|---|---|---|
| Q1 | Supply weekly hours for estimates now vs leave dates open? | Owner capacity unknown; avoid speculative deadlines. Include hours if supplied. | D:L | ☐ |
| Q2 | Specify a Java learning pace now vs leave flexible? | Tailoring helps plan lessons but is not a product gate. Include the pace if set. | D:L | ☐ |
| Q2-R | Specify a React learning pace now vs leave flexible? | Separate pacing can help frontend work but depends on availability. Include the pace if set. | D:L | ☐ |
| Q3 | AWS account available vs later setup? | Confirm readiness before M8, no access check here. | D:L | ☐ |
| Q3-D | Existing domain vs later selection? | Naming affects deployment only. | D:L | ☐ |
| Q4 | Git/Docker vs Spring first lesson? | Historical sequencing, no reason to rerun foundations. Recommend retiring prompt. | R:M | ☐ |
| Q5 | Six-exoplanet import list vs batch order? | Keep separate M5 coverage review (TRAPPIST-1e, Proxima b, Kepler-452b, K2-18 b, TOI-700 d, 55 Cnc e); not nine-page ballot. | D:M | ☐ |
| Q6 | Owner alone vs additional reviewer? | Seek independent science read for disputed claims; owner retains final authority. | M:H | ☐ |
| Q7 | Signed-in assistant vs guest quota? | Signed-in initially under budget, not a change to public atlas. M11, FR access controls. | A:M | ☐ |
| Q8 | Single research flag plus note vs richer states? | Use NONE/Under investigation separately; do not overload verification. Blueprint D17. V1 already implements the single flag and a 255-character note, so REJECT would require a schema migration. | A:H | ☐ |
| Q9 / Q14-L | LLM provider and model now vs evaluated later? | Price, conversion, citations and quality need measurements before commitment. | D:H | ☐ |
| Q14-E | Local CPU embeddings vs API? | Evaluate cost, latency and retrieval quality; local baseline, no lock-in. | D:H | ☐ |
| Q10n | Neutron stars in extremes vs stars? | Prefer extremes for compact-object physics, single category. | A:M | ☐ |
| Q10s | Supernovae under stars vs extremes? | Prefer stars for evolution, not every remnant. | M:M | ☐ |
| Q10b | Nebulae under stars vs origins? | Star formation framing; avoid new collection. | M:M | ☐ |
| Q10m | Real missions by explored subject vs spacecraft catalogue? | Classify by primary science if independently warranted, respect N1a. | M:H | ☐ |
| Q11 / Q16 | Private object prefix with manifests vs other store? | Review licence, cost, access and checksum policy at M12. No models in Git. | D:H | ☐ |
| Q12-ar | arXiv abstracts in corpus vs metadata only? | Check terms and attribution first. | E:H | ☐ |
| Q12-ads | NASA ADS abstracts vs metadata only? | Access is not redistribution permission. | E:H | ☐ |
| Q12-cr | Crossref abstracts vs metadata only? | Check publisher rights per item. | E:H | ☐ |
| Q13 | Daily quota vs later tuning? | Calculate from actual costs and ₹500 ceiling, no guessed requests. | D:H | ☐ |
| Q15-E | Set a Finder display count now vs wait for M12? | Representative sample vs full coverage; specify count if set. | D:H | ☐ |
| Q15-M | Set a Mars display count now vs wait for M15? | Balance class coverage, rights and payload; specify count if set. | D:H | ☐ |
| Q15-A | Set an anomaly display count now vs wait for M16? | Balance false positives and narrative coverage; specify count if set. | D:H | ☐ |
| Q17-F | Structured facts vs prose only? | Need typed basis and assumptions for comparisons; P8 cannot settle schema. | D:H | ☐ |
| Q17-B | Fact-to-measurement link vs copied values? | Recommend one canonical versioned basis, including cross-topic cases. G7. | M:H | ☐ |
| Q17-C | Controlled templates vs handcrafted sentences? | Templates for numbers, reviewed prose for context; avoid drift. | M:M | ☐ |
| Q17-I | Derived certainty phrasing vs independent field? | Use reviewed mappings, never a new confidence score. H16. | M:H | ☐ |
| Q17-M | MediaDto class exposure now vs D27 alignment? | Resolve compatibility and fallback, do not freeze obsolete enum. | D:H | ☐ |
| Q17-E | Earth references vs ad hoc conversions? | Review definitions individually including density before use. | E:H | ☐ |
| Q17-N | Neptune reference vs omit? | Select sourced radius convention; no value proposed. | E:H | ☐ |
| Q17-J | Jupiter reference vs omit? | Nominal versus measured distinction; no value proposed. | E:H | ☐ |
| V2 | Smooth wheel library vs native? | Keep native unless measured need; touch and reduced motion preserved. | R:M | ☐ |
| V3 | Inter Light vs distinctive grotesk? | Start Inter, test legibility at small sizes before final typography. | M:M | ☐ |
| V5 | Add ember accent vs omit? | No semantic need yet. Avoid token growth. | D:H | ☐ |
| HB-Q2e | Name a featured exoplanet now vs wait for published assets? | Prefer a verified example with a complete page; specify the planet if selected. | D:M | ☐ |
| HB-Q2m | Featured Worlds plate (Homepage §5.3): Mars vs an already-available topic? | No corresponding batch subject; do not add placeholder science. | D:H | ☐ |
| HB-Q2g | Featured Worlds plate (Homepage §5.3): black hole vs galaxy? | M87* candidate only after rights and publication. | D:M | ☐ |
| HB-Q3 | Fixed homepage experience list vs published set? | Only published experiences; no cards implying unavailable features. | M:H | ☐ |
| HB-Q4 | TRAPPIST-1e hero vs other real topic? | Match published values, asset and visual class before committing. | D:H | ☐ |
| HB-flag | Featured flag vs editorial selection? | Check existing model and actual ranking need first. | D:M | ☐ |
| HB-order | Stored order vs existing sorting? | Explicit order useful but needs curation lifecycle. | D:M | ☐ |
| HB-count | Catalogue summary endpoint vs reuse? | Avoid extra requests until count semantics and reuse checked. | D:H | ☐ |
| HB-tag | Read existing image kind vs duplicate? | Use reviewer class aligned to D27; distinguish scene from image. Depends on Q17-M (class on `MediaDto`) and R9.3V (classification migration). V1 has three image classes and none for models or video. | M:H | ☐ |
| HB-build | Static hero first, choreography later vs combined? | Preserve existing milestone gates; separate plan, not rescheduling. | D:H | ☐ |
| HB-art | Parallel artwork and later loop vs placeholder? | Licence, performance and motion review before production. | D:M | ☐ |
| HB-anchor | Per-export anchors vs hard-coded layout? | Test crop/asset version coupling before adding storage. | D:M | ☐ |
| VG-Q4 | Chart library vs accessible native tables? | Table equivalent required, benchmark at M12. | D:H | ☐ |
| VG-Q5 | Segmentation colours/patterns vs palette alone? | Require redundant cues and colour-vision tests at M15. | D:H | ☐ |
| VG-Q6 | Tablet assistant side panel vs sheet? | Test content width, keyboard and focus at M11. | D:H | ☐ |
| VG-Q7 | Five label icons vs text only? | Test comprehension; never icons alone. | D:M | ☐ |
| A7-test | Vector bake-off now vs after baseline? | Blueprint D23 in-process first, no speculative infrastructure. | D:H | ☐ |
| A10-T | Single authored topic depth plus details vs multiple copies? | Prefer one canonical science basis; B-X4. | A:M | ☐ |
| A10-A | Adaptive assistant levels vs fixed? | Evaluate citation fidelity at each level before choice. | D:M | ☐ |
| A-Q3 | Local GPU vs managed notebooks? | Owner hardware unknown; isolate offline ML and check data policy. | D:L | ☐ |

## 8. Source approval register

**Every source below is pending owner review.** Question per field: admit this identified version **only for the named claim**, narrow it, reject it or hold it? A source can be useful without supporting a number, edge or visitor statement. No source is marked database VERIFIED. A responsive URL, DOI, publication or prior analyst's “VERIFIED” does not satisfy [checklist §4](../../M4_CONTENT_CURATION_CHECKLIST.md). Record the exact passage and version, check units, uncertainty and limitations, and confirm type/rights before reuse. No bulk approvals.

**What a source response decides, and what it does not.** Six different things are easy to confuse:

| # | Act | Where it happens | Decided by a §8 response? |
|---|---|---|---|
| 1 | Identity: the exact work and version | §8 quality cell; the version named in the response | Partly. A positive response must name the version reviewed. |
| 2 | Suitability for one named claim | §8 rows | **Yes. This is all APPROVE or MODIFY decides,** for the named claim only. |
| 3 | Owner verification after reading (checklist §4) | The owner's own reading of the passage | No. A response may record that the passage was read, but it is not the checklist §4 act. |
| 4 | Scientific accuracy of the claim | Claim review in the dossiers and register | No. |
| 5 | Permission for a visitor-facing statement | Copy rows (COPY-*, B-C*) and measurement rows | No. |
| 6 | Database `VERIFIED` | `source.verification_status`, set at seed review | No. It is never set by this ballot. |

**Data-model limit.** `source.verification_status` belongs to the whole source. Once a source is `VERIFIED`, the loaders accept it for any measurement or edge, so the claim scope in acts 2, 4 and 5 lives only in review records and must be enforced by review. Claim-level source scoping is not part of the current architecture and is not proposed here; it would be a future requirement if needed. The source register's “VERIFIED” column is the analyst's review status (register §1.1), not act 3 or act 6.

**Source-type limit.** `source_type` allows JOURNAL_ARTICLE, PREPRINT, DATASET, ARCHIVE_RECORD, IMAGE_CREDIT and AGENCY_PAGE. No honest type exists for F-01 (television series), SC-25 (magazine article), SC-28.I/II (blog essays), BT-01 and BT-02 (encyclopaedia entries) or BT-05 (book chapter). SC-29, SC-30, F-S1 and F-S4 are reports for which ARCHIVE_RECORD or AGENCY_PAGE may fit; that choice is undecided. A positive response for any of them decides suitability only. Storing them is an open architectural question, not part of this ballot.

**Key:** J journal publication, P preprint/version not confirmed, O official institution, C commentary/reference, T report, F fiction. `text` = register reports text access, not necessarily complete reading; `part` = selected passages; `abs` = abstract; `meta` = identifier/title only; `page` = agency or programme page; `?` = not inspected or unresolved. `*` indicates a direct passage spot-check during the original review, not complete source verification. Others are desk assessments of dossier evidence, not independent full-paper reads. **L** limited candidate worth owner reading, **HOLD** more evidence needed, **OUT** exclude for proposed use. Final H/M/L is confidence in advice. For each source a blank remains pending, including OUT. A positive response never automatically approves secondary uses.

### 8.1 Future exploration — R10.1, N11b

Identifiers resolve to [register §§2–3](SOURCE-REGISTER.md) and [proposal §5](conceptual-spacecraft-proposal.md). SC-28 I/II split because separate essays support different assertions. SC-21b is the inspection history of SC-21, not another approval. S-numbers in this subsection are register **claim** numbers, not batch source IDs.

| Source ID | Quality / inspection | Claim eligible or withheld; reason and gap | Advice | Owner |
|---|---|---|---|---|
| BT-01 | C Stanford, part | B1–4/20/21 interpretation, probability and tests. Proponent's account; no proof or universal impossibility. | L:H | ☐ |
| BT-02 | C Stanford, part | B13–15 chronology debate; open question, not travel. Curator notes only under H4. | L:H | ☐ |
| BT-03 | J Everett, meta | B2 bibliographic history only; read original before attributing modern branching language. | HOLD:H | ☐ |
| BT-04 | J Zurek review, abs | B5 decoherence background not used; not proof of separate worlds. | OUT:H | ☐ |
| BT-05 | C Tegmark chapter, text | B9/10 levels and conditional copies; one taxonomy, not consensus, no time travel. P6a. | L:M | ☐ |
| BT-06 | J Guth talk, part | B6/7 eternal-inflation models, not established initial conditions or all universes. | L:M | ☐ |
| BT-07 | J Feeney, text | B8 WMAP search did not require collisions; no universal null or current-state assertion. | L:H | ☐ |
| BT-08 | C Nature Comment, standfirst | B10 objection to exempting ideas from testing, opinion only, not empirical refutation. | L:M | ☐ |
| BT-09 | P Visser survey, text | B14/17 S29 conditional chronology issues; older conference work, pair with BT-02. | L:M | ☐ |
| BT-10 | J Lloyd, abs | B16 simulation of one model, no physical time travel. W2. | L:H | ☐ |
| BT-11 = W-S3 | J Morris et al., meta | Wormhole time machines; not needed for future B17, batch W-S3 still needs actual text. | HOLD:H | ☐ |
| X-01 | J Botermann, abs | B11/S24 ion time-dilation test, not traveller engineering. Abstract re-read 18 Dec 2026: agreement of the γ–β relation with SR “to within 2.3 ppb” **at β = 0.338**. That is not a general precision of time dilation; the proposal's “±2.3 × 10⁻⁹” needs that qualifier. Abstract only, not a full read. | L:H | ☐ |
| X-02 | J Ashby review, part | B12 GPS corrections include motion and gravity, not speed alone. | L:H | ☐ |
| SC-01 | O NASA, page | S1/4 crossing and dated speed. Record epoch/frame, not directed Proxima travel. | L:H | ☐ |
| SC-02 | O [NASA](https://www.nasa.gov/news-release/nasas-voyager-1-makes-history-reaching-one-light-day-from-earth/), page* | S2/3 dated Earth distance, 18 Nov 2026. Image is an artist concept, not flight photo. Date and caption re-checked 18 Dec 2026 (release dated 19 Nov 2026); a working page is not verification. | L:H | ☐ |
| SC-03 | O NASA, page | S7/7b Solar perihelion peak and Venus encounters; not cruise velocity. | L:H | ☐ |
| SC-04 | O [JAXA](https://www.isas.jaxa.jp/en/missions/spacecraft/past/ikaros.html), page* | S8 solar acceleration and sail size; not interstellar laser flight. | L:H | ☐ |
| SC-05 | J Lubin manuscript, text | S9/13/37 proposal and proponent assessment only. Keep distinct from Parkin. | L:M | ☐ |
| SC-06 | J [Parkin](https://arxiv.org/abs/1805.01306), text* | S9–11 cost-optimal point design, not achieved acceleration, current price or funded schedule. | L:H | ☐ |
| SC-07 | J [Hoang](https://arxiv.org/abs/1608.05284), text* | S12 model material and column dependent. Not measured or extrapolatable to arbitrary speed. | L:H | ☐ |
| SC-08 | J Alcubierre, text | S25/29 metric and exotic matter in model; no engine, limited TD discussion. | L:H | ☐ |
| SC-09 | J Pfenning/Ford, text | S26 quantum inequality and specific walls. Withhold numerical comparison pending assumptions audit. | L:M | ☐ |
| SC-10 | J Lentz, text disputed | S27 positive-energy proposal contested by SC-11. No settled result or VERIFIED support. | HOLD:H | ☐ |
| SC-11 | J Santiago et al., text | S27 energy-condition critique within standard GR; distinguish null, weak and energy-density claims. | L:H | ☐ |
| SC-12 | J Bobrick/Martire, text | S23/27/28 specific constructions and acceleration problem; not universal cost reduction. | L:M | ☐ |
| SC-13 | P [Keane/Zhang](https://arxiv.org/abs/1205.2281), text* | S15/18 simulated pion exhaust only. Verify publication; no flight or Frisbee mission claim. | L:M | ☐ |
| SC-14 | O CERN press kit, page | S16/17 low yield analogy. Date and system boundary required for quantitative efficiency; not engine efficiency. | L:M | ☐ |
| SC-15 | O CERN, page | S14 annihilation principle only, not fully usable thrust or storage. | L:H | ☐ |
| SC-16 | P [Marin/Beluffi](https://arxiv.org/abs/1806.03856), text* | S20 conditional Monte Carlo result. Author comment says JBIS accepted; exact issue unconfirmed. Not S33. | L:M | ☐ |
| SC-17 | J Twins Study, ? | No primary result read in dossier. Do not cite through summary as if read. | HOLD:H | ☐ |
| SC-18 | O NASA summary, page | S21/22 one twin pair; radiation inference qualified, no multigeneration inference. | L:H | ☐ |
| SC-19 | O NASA, page | S30 approximate Andromeda distance; no error supplied, not farthest possible journey. | L:H | ☐ |
| SC-20 = F-S3 | J Armstrong/Sandberg, meta | S31 removed. Wrong manuscript retrieved; no design or colonisation claim. N12a. | HOLD:H | ☐ |
| SC-21 = W-S2 | J [Morris/Thorne](https://www.osti.gov/biblio/5435651), abs* | N §5.2 supersedes only inspection depth. Interstellar use discussed on paper. No observed throat, no hardware. | L:H | ☐ |
| SC-22 = P-S1 | J Anglada-Escudé, batch abs | S5/6 input and Proxima discovery. Check stellar distance uncertainty, not planet separation; G6. | HOLD:H | ☐ |
| SC-23 | O [NASA](https://www.nasa.gov/solar-system/three-ways-to-travel-at-nearly-the-speed-of-light/), page* | S23 local vacuum speed limit; not exotic spacetime exclusion. | L:H | ☐ |
| SC-24 | O archived NASA Q&A, part | S23 acceleration energy asymptote, prefer contemporary textbook for equations. | L:M | ☐ |
| SC-25 | C Scientific American, page | S9/32 dated director statement, not definitive cancellation or current status. | L:M | ☐ |
| SC-26 | O JAXA notice, page | S8/34 end of search operations vs last communication, distinguish dates. | L:H | ☐ |
| SC-27 | O initiative, page | S35 objectives and absence of statement on inspected page only. | L:H | ☐ |
| SC-28.I | C Benford essay, part | S36 attributed participant view about pause, not programme confirmation. | L:M | ☐ |
| SC-28.II | C Benford follow-up, part | N §6.4 technical downlink statement needs underlying report; cannot establish link performance. | HOLD:H | ☐ |
| SC-29 | T [NASA 2004](https://ntrs.nasa.gov/citations/20040070788), text | Historical programme, 16 tasks and obstacles, not current feasibility or quantitative authority. | L:M | ☐ |
| SC-30 | T [NASA 2005](https://ntrs.nasa.gov/citations/20060000022), part | Abstract/introduction, 14 reported tasks. Not today's forecast or intergalactic engineering. | L:M | ☐ |
| F-01 | F official synopsis, ? | B18 official premise not checked. Use generic framing; no imagery, not a science record. | HOLD:H | ☐ |

### 8.2 Batch 1 additions

Use each linked dossier's §8 for bibliographic identity. J/abs means only abstract-level evidence in this batch even if journal published. No independent new publisher-PDF verification. Source ID is prefixed with the dossier to prevent S1 collisions. **Local IDs already represented:** [Proxima](../m4-batch-1/proxima-centauri-b.md) S1=SC-22; [Fermi](../m4-batch-1/fermi-paradox.md) S3=SC-20; [Wormholes](../m4-batch-1/wormholes.md) S2=SC-21, S3=BT-11; [Big Bang](../m4-batch-1/big-bang.md) S5=[Dark matter](../m4-batch-1/dark-matter.md) S4. The combined row names both uses; owner can narrow use by local ID. [M87](../m4-batch-1/m87-black-hole.md) skips S5; the wrong robotics identifier is excluded, not an evidence candidate. Hart 1975 was excluded, not verified. [K2](../m4-batch-1/k2-18-b.md) uses S1–18.

| Source ID | Quality / inspection | Claim and limit | Advice | Owner |
|---|---|---|---|---|
| P-S2 | J ESPRESSO abs | Confirmation, minimum mass and period; distinguish dataset and combined fit. | L:H | ☐ |
| P-S3 | J Faria abs | Additional candidate/context, not another value for b; check citation. | HOLD:M | ☐ |
| P-S4 | O NASA page | Internal inconsistency; locator only, no measured values. | OUT:H | ☐ |
| K-S1 | J Montet abs | Validation and initial parameters; not current radius. | L:M | ☐ |
| K-S2 | J Sarkis abs | Host and RV context, approximate mass not measurement. | L:M | ☐ |
| K-S3 | J Tsiaras abs | Historical water interpretation; do not imply ocean. | L:M | ☐ |
| K-S4 | J Benneke abs | Stellar input and atmospheric fit, no surface claim. | L:M | ☐ |
| K-S5 | J Radica abs | RV reanalysis, inspect fit before numerical use. | HOLD:M | ☐ |
| K-S6 | J Madhusudhan 2023 abs | Reported carbon species, not biosignature proof. | L:M | ☐ |
| K-S7 | O NASA news page | Webb summary only; pair with primary studies. | L:M | ☐ |
| K-S8 | J Madhusudhan 2025 abs | Disputed DMS/DMDS retrieval. Compare S9/10 methods first. | HOLD:H | ☐ |
| K-S9 | P Pica-Ciamarra abs | Alternative trace molecules, not final resolution. | HOLD:M | ☐ |
| K-S10 | J Luque abs | Insufficient DMS evidence; not proof of absence. | L:H | ☐ |
| K-S11 | J Schmidt abs | Independent methane retrieval; not independent proof of every species. | L:H | ☐ |
| K-S12 | J Wogan abs | Gas-rich solution consistent with data; not established interior. | L:M | ☐ |
| K-S13 | J Shorttle abs | Water/magma ambiguity, not detection of either. | L:M | ☐ |
| K-S14 | P Hu abs | Water-rich model, needs journal and alternative-model check. | HOLD:M | ☐ |
| K-S15 | O NASA catalogue page | Classification conflict; no canonical class or measurements. | OUT:H | ☐ |
| K-S16 | J Lavvas fragment | Cloud/haze work, not sufficient for activity note. | HOLD:H | ☐ |
| K-S17 | P Tsai fragment | Outstanding questions; incomplete abstract and citation. | HOLD:H | ☐ |
| K-S18 | J Barclay fragment | Stellar contamination possibility; review before applying. | HOLD:H | ☐ |
| D-S1 | J Zwicky republication meta | Original history not read. | HOLD:H | ☐ |
| D-S2 | J Rubin/Ford meta | Rotation history; title insufficient for results. | HOLD:H | ☐ |
| D-S3 | J Clowe abs | Mass offset under lensing analysis, not particle imaging. | L:H | ☐ |
| D-S4 = BB-S5 | J Planck VI abs | Model densities and acoustic quantities; age and Hubble excerpt missing. | L:H | ☐ |
| D-S5 | J review abs | Candidate families; not current exclusions. | L:M | ☐ |
| D-S6 | J LZ abs | First-run bound at stated mass/confidence only; no detection. | L:H | ☐ |
| D-S7 | J Milgrom meta | Alternative gravity history, no substantive comparison yet. | HOLD:H | ☐ |
| D-S8 | O NASA page | Overview and approximate percentages, no precision cosmology. | L:M | ☐ |
| F-S1 | T Jones OSTI abs | Recollections about lunch; not transcript or exact spoken quote. | L:M | ☐ |
| F-S2 | P Sandberg abs | Parameter uncertainty, not empirical civilisation counts. | L:M | ☐ |
| F-S4 | T NASA workshop abs | Search context, not all-sky exclusion. | L:M | ☐ |
| M-S1 | J EHT I abs | Ring and shadow, not directly resolved event horizon. | L:H | ☐ |
| M-S2 | J EHT VI fragment | Mass result cut off; retrieve full passage. | HOLD:H | ☐ |
| M-S3 | J EHT VII abs | Polarisation fraction local to region, not whole ring. | L:H | ☐ |
| M-S4 | J Lu meta | Jet connection needs paper text. | HOLD:H | ☐ |
| M-S6 | J Lai abs | Independent analysis with scaling assumptions; confirm actual publication and method first. | HOLD:M | ☐ |
| M-S7 | J Gebhardt abs | Stellar-dynamical mass, compare like assumptions. | L:M | ☐ |
| M-S8 | J Walsh abs | Gas-dynamical disagreement, not an averaged mass. | L:M | ☐ |
| M-S9 | O ESO page | Context distance and press mass only, no uncertainty. | L:M | ☐ |
| W-S1 | J Einstein/Rosen meta | Historical bridge, not evidence of passage. | HOLD:H | ☐ |
| W-S4 | J Maldacena/Susskind abs | Theoretical entanglement proposal only, no M87 claim. | L:M | ☐ |
| W-S5 | J Gao et al. abs | Boundary-coupled model, conditional traversability, no causality violation. | L:M | ☐ |
| W-S6 | J Jafferis meta | Simulation claims cannot be reconstructed from title. | HOLD:H | ☐ |
| W-S7 | P Kobrin abs | Specific critique, review original and response before presenting dispute. | HOLD:H | ☐ |
| BB-S1 | J Hubble meta | Historical velocity relation; original conclusions unread. | HOLD:H | ☐ |
| BB-S2 | J Penzias/Wilson meta | Antenna excess, original paper needed. | HOLD:H | ☐ |
| BB-S3 | J Mather meta | FIRAS spectral result, not justified from title alone. | HOLD:H | ☐ |
| BB-S4 | J Fixsen abs | CMB temperature with uncertainty; inspect combination method. | L:H | ☐ |
| BB-S6 | J Cyburt review abs | Nucleosynthesis framework; check reported abundances individually. | L:M | ☐ |
| BB-S7 | J Guth 1981 meta | Inflation history only; not observational confirmation. | HOLD:H | ☐ |
| BB-S8 | J BICEP/Keck fragment | Limit cut off, no detection claim. | HOLD:H | ☐ |
| BB-S9 | J Riess fragment | Local expansion value unread. | HOLD:H | ☐ |
| BB-S10 | O NASA page | Broad history and approximate last scattering, no precision values. | L:M | ☐ |

### 8.3 TRAPPIST shared references and named verification leads

[Star §8](../m4-batch-1/trappist-1.md), [planet §8](../m4-batch-1/trappist-1e.md), readiness §§1–4. C1–3 are explicit requests to extend reuse-only scope. Other T IDs are local handles for named works, fixture and archive inputs, not invented database IDs. Final six rows are additional provenance leads, not existing future-register entries.

| Source ID | Quality / inspection | Claim and limit | Advice | Owner |
|---|---|---|---|---|
| C1 | J Espinoza abs | Rocky framing, conditional zone, contamination and specific H₂ models only. Applies to star and e. | L:M | ☐ |
| C2 | J Glidden abs | Atmosphere unresolved, not proof of nitrogen or bare rock. Date activity. | L:H | ☐ |
| C3 | P Allen abs | Observing programme and flares, not a direct planet-e atmosphere determination. | L:M | ☐ |
| T-Gi | J Gillon manuscript | Discovery/system, old fit alternates. Confirm Nature version and publication date. | HOLD:H | ☐ |
| T-Gr | J Grimm manuscript | TTV alternates and stellar input; V8 citation unresolved. | HOLD:H | ☐ |
| T-Ag | J Agol partial | Star and planet values; TP3–6 and V4/6 discrepancies. | HOLD:H | ☐ |
| T-Du | J Ducrot manuscript | Period, irradiation, temperatures, bands, luminosity. TP1/2. | HOLD:H | ☐ |
| T-Hi | J Hirano candidate | Short-baseline period only; confirm source passage. | HOLD:H | ☐ |
| T-DR3 | J Gaia summary, meta | Release description not individual distance or EDR3 bias. | HOLD:H | ☐ |
| T-Mann | Original stellar input ? | Identify exact paper and table; no secondary verification by Agol alone. | HOLD:H | ☐ |
| T-PS | O NASA archive fixture | Name, transit method, discovery year; verify snapshot, not substitute for paper uncertainties. | L:M | ☐ |
| T-Gaia | O catalogue row via mirrors | Source 2635476908753563008 parallax; ESA row and diagnostics outstanding. | HOLD:H | ☐ |
| T-EDR | J EDR3 summary meta | Resolve erratum versus main citation, G5. | HOLD:H | ☐ |
| T-Ast | J Lindegren solution meta | Solution code and pseudocolour, G4. | HOLD:H | ☐ |
| T-Bias | J Lindegren bias meta | Correction domain G2; no extrapolation by default. | HOLD:H | ☐ |
| T-BJ | J Bailer-Jones meta | Geometric distance comparison, table row missing. G3. | HOLD:H | ☐ |
| T-Del | J Delrez secondary mention | Stellar radius underlying Grimm; verify paper before reusing. | HOLD:H | ☐ |

## 9. Returning a single response

Use the [batch template](#start-here--owner-response-template) in any order. For each positive source response give the reviewed version and permitted claims. For exclusions, identify the use being declined. An unresolved dependency still blocks use even after an explicit response. Count each canonical ID once: answered plus pending must equal **454 non-source** and **116 source-use** fields separately; the four resolved rows are never counted. Nothing in this file grants a write, publication, migration, scheduling or release action.

**Validation record, 18 December 2026.** Parsed from the tables in this file: 574 rows, 574 unique first IDs, no duplicates; 570 pending response fields (454 non-source, 116 source-use), all owner boxes blank; four rows resolved by existing authority. No cross-reference ID (after `/` or `=`) repeats a first ID. The six locked decisions have no row, and their text is unchanged. No row is marked approved, and no source is marked VERIFIED. Recommendation totals match §1 and the [queue index](#review-queues-by-id). Internal anchors and relative links resolve. Re-run these checks after any edit.

Suggested first pass: decisions affecting scope, misleading scientific claims and conflicts; next, use the A rows for straightforward confirmations; leave E/D rows pending where evidence or timing is unavailable. Owner may return all responses together.

## 10. Independent audit, 18 December 2026

Final audit of all 574 rows against the tracked SRS v2.0, Blueprint v0.3 and v0.4, Visual Guide v2.0, Homepage Breakdown, Scope Alignment (draft), checklist §§1–9, the V1 schema, the relationship and experience seed contracts, `ExperienceInvariantRules`, the decision review, source register, proposal and the nine batch dossiers. No Cursor recommendation code was changed, no earlier row was removed, and the locked record is unchanged. Nothing here approves a decision or verifies a source.

**Inventory.**

| Item | Count |
|---|---:|
| Rows retained from the 17 December ballot | 549 |
| New fields added (§4.5) | 25 |
| Rows resolved by existing authority, no response (H16a, H16b, H17, B-X10) | 4 |
| Pending response fields | 570 |
| of which non-source decisions | 454 |
| of which source-use decisions | 116 |
| Audit PASS / CLARIFY / BLOCKED / DUPLICATE | 365 / 110 / 99 / 0 |
| PASS among the 549 earlier rows | 340 |
| Scientific or source blockers (BLOCKED, first five groups in §10.1) | 91 |
| Non-scientific blockers (rights, terms, usability tests) | 8 |

The total changed from 549 because the documents require 25 decisions that had no field: 19 identity rows (checklist §1 requires owner approval of every slug and name), two contested collections (dark matter, Fermi paradox), the warp topic's title (on which H8-WD depends), and inclusion of Many-Worlds, the Cosmological Multiverse and the Big Bang. None duplicates an existing row; where a component was already decided elsewhere (H3, H4, H5a, H5b, H9, R3.3a, N3-name, B-Tb), the new row cites it instead of asking again.

**Corrections in this pass.** Closure rule for four rows, replacing the earlier informal “closed”. A table of what each locked decision approves and does not. H3 is now read strictly: it constrains where Many-Worlds and the Cosmological Multiverse are explained but does not create their topics, so the earlier suggestion that H3 settled inclusion is withdrawn. A six-way source-semantics table. Dependency text for B-Lf, B-Ud, B-J1, B-J3, B-JG, HB-tag and N10-G. Correction of B-Lb's invalid “mixed” alternative. The §6.2 note on what APPROVE means for the 26 measurement candidates. Regenerated summary table and queue index.

**Architectural blockers to later implementation** (a positive answer is recordable, but acting on it needs work outside the current model, and none is pulled into Release 1 by this ballot):
- Schema or migration: R4.5/R9.3T (vehicle tier), R9.3V and R8.4-D, R8.5-T, POST-T and BV classes (four visual classes need the reviewed D27 migration; V1 has three image classes), R9.3D, T-zero (per-property limits), HB-flag, HB-order, HB-anchor, Q8 if rejected.
- API or frontend: H13a, H13b, H14, Q17-F/B/C/I/M, HB-count, B-X1–B-X7, B-X8 (M6 scope).
- Vocabulary or contract: R7.2, R7.3 and B-Jtype (only `PLANET_VIEWER` is allowlisted; a type is added only with an approved experience); P7a, B-V1 and B-V3 (new relationship types are reviewed bundle data, need explicit inverse labels, and each edge needs both topics PUBLISHED and a VERIFIED source).
- Sources: claim-level scoping and the undecided storage type for nine sources (§8).
- Invariant: a topic may have at most one PUBLISHED experience, so H18a-T, H18a-S, B-J1, B-J3 and B-X8 each consume a host topic's only slot.
- Release placement: Q7, Q9/Q14-L, Q14-E, Q11/Q16, Q12-*, Q13, Q15-*, VG-Q4–Q6, A7-test, A10-A and A-Q3 belong to Release 2 (M9–M17); most of §§5–5.1 and the B-J family are Later (no milestone). Q17 still blocks topic-page frontend work.

**Unresolved items the owner must know about.** (1) B-J4: Blueprint v0.3 §3 and §11 disagree about the wormhole prototype, and v0.4 omits it; CLAUDE.md requires the owner to resolve this. (2) FR-33 (sound) exists only in `stash@{0}`; B-X10 is resolved by tracked requirements, not by FR-33. (3) Research status: no future-exploration topic proposes “Under investigation”, so none is balloted; each would carry `NONE` unless a source later supports otherwise (checklist §2). (4) Still unballoted and disclosed in §2: TRAPPIST visitor-plan U items, the batch dossier §7 facts, and stash-only D §3 rules D14, D15 and D17–D20.

**Limits.** Every row was read, but 114 of the 116 sources were not re-read at full text; their quality cells remain desk assessments (§8). Re-checked at source: X-01 and SC-02. Every derived relativistic figure in §3 was recomputed and confirmed (mass ratio 38.38, so 37.38 kg of fuel per kg delivered; 3.53 years on board, 5.84 years on Earth, peak 0.949c), but it still depends on the 4.22 ly input from SC-22 (HOLD). The 99 BLOCKED rows cannot be answered with APPROVE on current evidence; DEFER keeps them pending.

### 10.1 Audit status by ID

Auditor's status for every one of the 574 rows. **It is not an owner response, approves nothing and is independent of Cursor's advice code.** PASS: clear on its own, with enough rationale for an informed answer. CLARIFY: wording, a condition or a dependency was missing; corrected in the row, its section note or the conflict table unless stated. BLOCKED: an informed APPROVE needs evidence that does not exist yet; DEFER is always available. DUPLICATE: none found.

**Totals: PASS 365 · CLARIFY 110 · BLOCKED 99 · DUPLICATE 0 = 574.**

- **PASS (365):** H5b, R5.2-H, R5.2-S, N3b, H7-FTL, H7-IG, R3.3a, R3.3b, N4a, N4b, N6a, N6b, N6c, N2, R3.5, H8-LS, H8-AM, H8-GS, H9, W1, W2, W3, W4, FIC, R10.4, R10.2, R10.5-AM, R10.5-GS, R10.5-WD, R4.1, R4.3, H15, R4.2, R4.4-V, R4.4-P, R4.4-I, R4.4-LS, R4.4-AM, R4.4-GS, R4.4-FTL, R4.4-WD, R4.4-WH, R4.4-IG, R4.4-TD, R4.4-H, R4.5, H10a, H10b, H12a, H12b, H12c, H13a, H13b, H14, H16c, P7a, P7b, P7c, P8, P9, R11.4, R12.2, R12.3, H11-BT1, H11-BT2, H11-BT3, H11-BT4, H11-BT5, H11-G4, H11-G5, H11-G6, H11-L1, H11-L2, H11-L3, H11-A, H11-S, H11-W1, H11-W2, H11-T, B-A1, B-A2, B-A3, B-A6, B-A7, B-A8, B-A9, B-A10, B-A11, B-A12, E04, E05, E11, E13, B-E1, B-E3, B-E4, B-E6, B-V1, B-V2, B-V3, INC-MW, INC-CM, INC-BB, IDENT-TR, IDENT-TE, IDENT-PB, IDENT-K2, IDENT-DM, IDENT-FP, IDENT-M87, IDENT-WH, IDENT-BB, COLL-DM, COLL-FP, IDENT-BT, IDENT-MW, IDENT-CM, IDENT-GAP, IDENT-LS, IDENT-AM, IDENT-GS, TITLE-WD, IDENT-WD, IDENT-TD, IDENT-NL, H18a-T, H18b-T, H18b-S, H18c-T, H18c-S, R6.1-main, R6.1-A, R6.1-B, R6.1-nav, R6.2, R6.3, R6.4, R6.5, R6.6, R6-test, N7a, N7b, R6.8b, R6.7-path, R6.7-inspect, R6.7-race, R6.7-ladder, N7-challenge, N9, N13a, N13b, J-V, J-P, J-I, J-L, J-A, J-G, J-W, J-IG, R6.9-T, R6.9-S, Q-U, R7.1, R7.3, R7.4-S, R7.4-B, R7.4-A, R8.1, R8.2-E, R8.2-P, R8.2-R, R8.3, R8.4-D, R8.4-V, R8.4-P, R8.5-T, R8.5-S, POST-T, POST-S, R8.6, R8.7a, R8.7b, R8.8-T, R8.8-M, R8.8-R, V-L, V-A, V-G, V-scale, R9.1a, R9.1b, R9.1c, R9.2a, R9.2b, R9.3V, R9.3D, N10a, N10c, N11a, N12a, N12b, N12c, N12d, N12e, N12f, N12g, B-ORDER, B-Ls, B-Le, B-Lp, B-Lk, B-Lm, B-Lw, B-Us, B-Up, B-Uf, B-Um, B-Uw, B-NASA, B-G1, B-G2, B-F, B-X1, B-X2, B-X3, B-X4, B-X5, B-X6, B-X7, B-X11, B-J, B-Jtype, B-JT, B-JP, B-JB, B-F1, B-F3, B-F4, B-F5, BV2, BV3, BV5, BV7, BV8, BV10, BV11, BV14, BV15, BV16, BV18, BV19, G7, T-dist, T-unit, T-period, T-1d, T-1f, B-D1, B-D9, Q1, Q2, Q2-R, Q3, Q3-D, Q4, Q5, Q6, Q7, Q9, Q14-E, Q10n, Q10s, Q10b, Q10m, Q11, Q13, Q15-E, Q15-M, Q15-A, Q17-F, Q17-B, Q17-C, Q17-I, Q17-M, V2, V3, V5, HB-Q2e, HB-Q3, HB-Q4, HB-flag, HB-order, HB-count, HB-build, HB-art, HB-anchor, VG-Q4, VG-Q5, VG-Q6, VG-Q7, A7-test, A10-T, A10-A, A-Q3, BT-04, BT-06, BT-07, BT-08, BT-09, BT-10, X-02, SC-01, SC-03, SC-04, SC-05, SC-06, SC-07, SC-08, SC-09, SC-11, SC-12, SC-13, SC-14, SC-15, SC-16, SC-18, SC-19, SC-21, SC-23, SC-24, SC-26, SC-27, P-S2, P-S4, K-S1, K-S2, K-S3, K-S4, K-S6, K-S7, K-S10, K-S11, K-S12, K-S13, K-S15, D-S3, D-S4, D-S5, D-S6, D-S8, F-S2, M-S1, M-S3, M-S7, M-S8, M-S9, W-S4, W-S5, BB-S4, BB-S6, BB-S10, C1, C2, C3, T-PS

**CLARIFY (110), by issue:**

- *Dependency or condition made explicit (identity, inclusion or another pending row)* (35): N3-name, N3c, E17, E18, V-N, H8-WD, B-Ld, B-Lf, B-J1, B-J3, HB-tag, H7-NL, R3.1-LS, R3.1-AM, R3.1-GS, R3.1-WD, R2.2, B-Ts, B-Te, B-Tp, B-Tk, B-Td, B-Tf, B-Tm, B-Tw, B-Tb, H11-M1, H11-M2, H11-M3, H11-C1, H11-C2, E01, E02, P6a, E12
- *Cumulative risk under locked H5a (conflict table)* (11): H6-V, H6-P, H6-I, E06, E07, E08, E09, E16, P6b, H11-G3, H18a-S
- *Approves copy not reproduced in this file* (13): COPY-A0, COPY-A1, COPY-A2, COPY-A3, B-Cs, B-Ce, B-Cp, B-Ck, B-Cd, B-Cf, B-Cm, B-Cw, B-Cb
- *Factual or authority correction* (5): H8-TD, B-J4, X-01, SC-02, B-Lb
- *Unstated consequence or inconsistency* (5): Q8, T-zero, B-X8, R7.2, B-JG
- *Not understandable on its own* (2): HB-Q2m, HB-Q2g
- *Resolved by existing authority (closure rule)* (4): H16a, H16b, H17, B-X10
- *Meaning of APPROVE on a measurement candidate (§6.2 note)* (26): TP-R, TA-R1, TA-R2, TA-R3, TA-R4, TP-M, TA-M1, TA-M2, TP-P, TA-P1, TA-P2, TP-A, TA-A1, TA-A2, TA-A3, TP-I, TA-I1, TA-I2, TP-T, TA-T1, TP-D, TA-D1, TA-D2, TP-S, TA-S1, TA-S2
- *Suitability decidable; storage type undecided (§8 note)* (9): BT-01, BT-02, BT-05, SC-25, SC-28.I, SC-29, SC-30, F-S1, F-S4

**BLOCKED (99), by missing evidence:**

- *Source evidence: passage, version or text not yet read (HOLD)* (44): BT-03, BT-11, SC-10, SC-17, SC-20, SC-22, SC-28.II, F-01, P-S3, K-S5, K-S8, K-S9, K-S14, K-S16, K-S17, K-S18, D-S1, D-S2, D-S7, M-S2, M-S4, M-S6, W-S1, W-S6, W-S7, BB-S1, BB-S2, BB-S3, BB-S7, BB-S8, BB-S9, T-Gi, T-Gr, T-Ag, T-Du, T-Hi, T-DR3, T-Mann, T-Gaia, T-EDR, T-Ast, T-Bias, T-BJ, T-Del
- *Measurement checks outstanding* (19): G1, G2, G3, G4, G5, G6, T-rho, T-axis, B-D2, B-D3, B-D4, B-D5, B-D6, B-D7, B-D8, B-D10, Q17-E, Q17-N, Q17-J
- *Derived calculation lacks a cited reference or inputs* (9): N5a, N10b, N10-KE, N10-MR, N10-C, N10-G, N10-I, N10-S, J-N
- *Scientific evidence for a label, status, edge, alias or subject* (12): P2, B-Ue, B-Uk, B-Ud, B-Ub, E10, E15, B-E2, B-E5, B-A4, B-A5, B-F2
- *Visual basis, provenance or licence* (7): BV1, BV4, BV6, BV9, BV12, BV13, BV17
- *Rights or provider terms* (5): LIC-N, LIC-J, Q12-ar, Q12-ads, Q12-cr
- *Search or usability test needed* (3): H11-G1, H11-G2, B-A13

**DUPLICATE (0).** Near-duplicates checked and kept as distinct decisions with stated links: B-X2/Q17-I (whether to show a certainty strip vs how certainty is derived); HB-tag/Q17-M (homepage tag vs API exposure); B-NASA/P-S4/K-S15 (policy vs instances); R10.5-WD/SC-10, R10.5-AM/SC-13, R10.5-GS/SC-16 (record status vs use); N12a–c/SC-20, SC-13, SC-21 (reading priority vs use); FIC/F-01 (copy approach vs source); B-J/B-J1/B-J3 (structure vs attachment); H6-V/R4.4-V/J-V (section, tier, exhibit); B-D4–B-D7/TP-R, TP-M, TP-S, TP-P (visitor wording vs data candidate); H12b/B-X6 (future pages vs batch pages).
