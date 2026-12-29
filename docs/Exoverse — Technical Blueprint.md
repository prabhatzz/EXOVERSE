# Exoverse — Technical Blueprint v0.4


Blueprint v0.4 extends v0.3 with the agreed machine-learning and AI scope: three ML Labs (Exoplanet Finder, Mars Rover Terrain Segmentation, Spacecraft Anomaly Detection) and the AI Astronomy Research Assistant. It is written as a controlled extension: every section that changed or is new is restated here in full, and a status table shows what happens to each v0.3 section, so nothing is silently removed. v0.3 remains the base text for sections marked Unchanged. Java Spring Boot stays the primary backend; Python is the specialized ML and AI layer. No application code has been written.

## 1. Change log and v0.3 section status

**What changed from v0.3**

| Area | v0.3 | v0.4 |
| --- | --- | --- |
| Scope | Atlas plus a simple grounded AI guide (M11) | Adds exactly three ML Labs and a three-stage assistant; no other ML project |
| Evidence vocabulary | evidence_status (SRS v1 labels) | Observed, Established, Theoretical, Hypothesis, Speculative; separate research_status for "Under investigation" |
| Value kinds | MEASURED, DERIVED, ESTIMATED, THEORETICAL | Adds MODEL_PREDICTED for predicted measurement values only |
| ML results | None | New tables for model versions, predictions, artifacts and anomaly events, published through the reviewed ingestion path |
| Services | One Spring Boot deployable | Adds an internal Python FastAPI service from assistant stage B; the ML training code is a separate exoverse-ml repository |
| AI | Spring only, SQL retrieval, LLM called from Spring | Stage A as before; stage B Python service with embeddings, in-process index, RAG and citation verification; stage C paper explorer and global page |
| Spending | Budget cap "to decide at M11" | ₹500 monthly planning ceiling with limits and a hard control, enforced before every paid call |
| Milestones | M0 to M11 | M0 to M8 unchanged; Release 2 becomes M9 to M18 (M18 added 20 December 2026, D28); parallel ML learning track |
| Security | Web and provider risks | Adds internal-service authentication, prompt injection, model-file safety and spend abuse |

**Amendment A1 (12 December 2026)**, section 9: the visual and interaction direction. It covers the portal and full-bleed observatory, camera drift, opt-in sound, native scrolling, revised M6 and M7 scope and estimates with unchanged boundaries, the approved classification and audio data model, and the L4 Journey sequence. After the owner's final review pass the same day (decisions O7 to O9), it also renames the media column to `visual_class`, requires a poster for every portal experience, defines a reviewed classification of existing records (section 9.3), and records four further superseded v0.3 passages (section 9.6).

**Amendment A1, update of 14 December 2026.** It records the owner's review decisions VIS-C1 to VIS-C4 (Visual and Interaction Specification §2.4):
- the only document-level input listener is Escape;
- no 3D asset loads before Enter;
- persistent chrome, HTML twins, the key legend and honest progress are approved (section 9.1);
- Q-H and Q-M are recorded in decision D27.

Section 8.6 notes that the placement of the wormhole prototype is open. No milestone, release or v0.3 text changed.

**Amendment A1, second update of 14 December 2026.** It records the owner's decisions VIS-C5 to VIS-C8 (Visual and Interaction Specification §2.5):
- the astronaut is a recurring companion, allowed inside the observatory as a restrained companion (Q-O);
- selected spatial transitions are allowed beyond the homepage (Q-R);
- the branching timeline is a later What If experience (Q-P), with scientific topic records kept separate from the hypothetical experience record (Q-Q).

Decision D27 records them, section 8.6 checks their consistency, and section 9.1 notes their architectural limits. They add no milestone, dependency, schema or API, and they schedule nothing. The wormhole placement stays open. Blueprint v0.3 is unchanged.

**Amendment A1, update of 15 December 2026.** It records the owner's decisions VIS-C9 to VIS-C11 (Visual and Interaction Specification §2.6): a companion outside the visualization leaves its class unchanged (Q-T); the cinematic black-hole direction, whose class waits for the documented basis (O4); and the homepage split, in which M4 delivers the functional homepage skeleton with a placeholder hero and M7 the cinematic homepage. D27 records them, section 8.6 checks them, and section 9.6 records four more superseded v0.3 passages. The decisions add no dependency or schema; any API the M4 homepage needs is planned with M4. The wormhole placement stays open. Blueprint v0.3 is unchanged.

**Restoration, 20 December 2026.** Amendment A1 and its three updates above were written on 12, 14 and 15 December 2026 but were not committed until 20 December 2026. Their statements that the wormhole placement is open are superseded: the owner placed the prototype in Release 2 on 19 December 2026 (D28) and approved milestone M18 for it on 20 December 2026 (section 7.1, Q18). Section 8.6 therefore keeps the D28 row in place of the earlier open wormhole row. The A1 classification and media questions are numbered Q19 and Q20, because Q18 was already used for the wormhole milestone; the Visual and Interaction Specification, written before that, calls them Q18 and Q19. The specification is committed with its owner review pending. No decision is added by this restoration.

**Amendment A1, update of 28 December 2026.** It records the owner's decisions VIS-C12 to VIS-C21 (Visual and Interaction Specification §2.7) on the Release 1 visual implementation. For the architecture: the class written in the frontend and the bundled planet stills are temporary until the M6 migration supplies `scene_class`, `scene_caption` and the poster row (sections 9.1 to 9.4 are unchanged); optional sound is generated in the browser and may ship before M7; and the frontend's shipped sizes have limits. No schema, API or milestone changes. Blueprint v0.3 is unchanged.

**Status of every v0.3 section**

| v0.3 section | Status in v0.4 | Where |
| --- | --- | --- |
| 1 Review of SRS and Visual Guide | Superseded by SRS v2 and Visual Guide v2 | Section 8 (gaps) |
| 2 Gaps G1 to G11 | Kept; new gaps G12 to G17 added. G3's "simulation" image type and its `image_kind` resolution superseded by A1 | Sections 8 and 9.6 |
| 3 Final MVP scope | Unchanged: Release 1 is M0 to M8. The wormhole illustrative prototype stays in Release 2, where this section's table places it (D28, 19 December 2026); its milestone is M18 (20 December 2026) | Section 7.1 |
| 4 System architecture | Amended. The rule that models are always Draco/Meshopt-compressed is superseded by A1: compression only where measured asset sizes justify the decoder cost | Sections 2 and 9.6 |
| 5 Backend modules | Amended: ml, research, ai changes | Section 3 |
| 6 MySQL design | Amended: new tables and enums; classification and audio model approved in A1 (migration plan still to be reviewed). The ER diagram's `image_kind` is superseded: the column is `image_class` in V1 and becomes `visual_class` in M6 | Sections 3, 9.3 and 9.6 |
| 7 REST API | Amended: new endpoints | Section 6 |
| 8 Frontend | Amended: Labs and assistant UI; 3D experience architecture further amended by A1 (portal, full-bleed observatory, camera drift, sound); GSAP scope extended from "hero intro and page transitions" to include the pull-back | Sections 6, 9 and 9.6 |
| 9 GitHub | Amended: exoverse-ml, milestones M9 to M18 | Section 6 |
| 10 CI/CD, Docker, AWS | Amended. Sections 6.3 and 6.4 also record, on 20 December 2026, how AD-3 (D29) was implemented and where the implementation differs from v0.3 section 10 | Section 6 |
| 11 Milestones | M0 to M8 boundaries unchanged; M5 follows M4 (D30, 29 December 2026); M6 and M7 scope and estimates amended by A1; Release 2 replaced. Its "Future enhancements" list no longer covers the wormhole illustrative prototype, which is Release 2 scope (D28, 19 December 2026) and milestone M18 (20 December 2026) | Sections 7 and 9 |
| 12 Learning roadmap | Extended | Section 7 |
| 13 Master roadmap | Phases 1 to 11 unchanged; phases for M9 to M18 added | Section 7 |
| 14 Decisions | Extended: C8 to C20, D17 to D30, Q12 to Q20 | Section 8 |
| 15 Multi-source architecture | Unchanged; exoverse-ml is an internal provider | Section 4 |
| 16 Provider matrix | Amended: NASA ADS added, to verify | Section 8 |
| 17 Adapter design, 18 DB changes | Unchanged (18 superseded where section 3 differs) | n/a |
| 19 Ingestion workflow | Extended: ML result batches; image-kind list in the review checklist superseded by A1 | Sections 4 and 9.3 |
| 20 Integration roadmap, 21 Integration learning plan | Unchanged, except that the image-kind wording of card F5.6 follows A1 (four classes plus the "Hypothetical" qualifier) | Section 9.3 |
| 22 Risks R1 to R15 | Kept; R16 to R25 added | Section 8 |
| 23 Versioning and provenance | Extended for ML | Sections 3 and 4 |
| 24 Consistency review | Re-run against SRS v2 and Visual Guide v2 | Section 8 |

## 2. Scope and architecture

**Scope.** Release 1 is the atlas (M0 to M8, unchanged from v0.3). Release 2 (M9 to M18) adds accounts, extra providers, the assistant in three stages and exactly three ML Labs: Exoplanet Finder, Mars Rover Terrain Segmentation and Spacecraft Anomaly Detection. It also holds the wormhole illustrative prototype (M18, approved 20 December 2026), which is not an ML project. The assistant is a separate AI and RAG feature. No other ML project is in the architecture or the roadmap unless you propose it.

![system architecture v0.4 · runtime and data path](media/Exoverse---Technical-Blueprint-v04-image1.png)

> **Figure (from source DOCX).** system architecture v0.4 · runtime and data path

> *This figure is stored as `docs/media/Exoverse---Technical-Blueprint-v04-image1.png`.*

system architecture v0.4 · runtime and data path

The top box is what runs in production; the bottom box is where data is prepared and reviewed before it is released. The highlighted Python service is the only new runtime and arrives with assistant stage B.

**Architecture rules.**

1. The browser talks only to the CDN and the Spring Boot API. Spring Boot is the only public backend; it owns the public API, authentication, user limits, rate limits, the spending budget and orchestration.
2. The Python service has no public endpoint, accepts calls only from Spring Boot over a private network with an authentication token, and holds no write access to MySQL.
3. ML training happens offline in exoverse-ml (laptop, free Colab or Kaggle). No model runs in production for the Labs: results are imported as reviewed batches, exactly like provider data.
4. Datasets and model files are never committed to GitHub. A manifest of names, sizes and checksums is committed; the files live in private storage.
5. The atlas never depends on AI or ML services. If the Python service, the LLM or the spending cap is unavailable, the assistant shows an unavailable state and everything else keeps working.
6. Evidence label, value kind, visual class and ML result type remain separate concepts everywhere in code, data and UI.

## 3. Backend modules and data model

### 3.1 Modules

v0.3 modules are kept. Changes and additions:

| Module | Owns | Depends on | Arrives | Change |
| --- | --- | --- | --- | --- |
| topics | Topics, property definitions, measurements, evidence label, research status | media, sources | M3 | Evidence vocabulary and research status |
| ingestion | Runs, staging, validation, review, publication | integration, topics, ml | M5 | Also publishes reviewed ML result batches |
| ml | Model versions, predictions, artifacts, anomaly events, Labs read APIs | ingestion, media, topics | M12 | New. Has no client for Python: results are batch data only |
| ai | Questions, limits, spending ledger, request log, retrieval client | topics, users | M11 | Amended: one RagClient interface with two implementations, SQL retrieval (stage A) and a Python HTTP client (stage B) |
| research | Papers, paper summaries, paper relations | integration, topics, ai | M17 | New |

The RagClient interface is the seam between stage A and stage B. The ai module's controllers, limits, ledger and logging do not change when the Python service arrives; only the implementation behind the interface does.

### 3.2 Evidence, research status and value kinds

- evidence_label ENUM: OBSERVED, ESTABLISHED, THEORETICAL, HYPOTHESIS, SPECULATIVE. It replaces v0.3's evidence_status on topics, measurements and experiences. Nothing has been built, so no data migration is needed; it is defined in the first M3 migration.
- topic.research_status ENUM: NONE (default), UNDER_INVESTIGATION, with an optional short note. It is independent of the evidence label: a hypothesis may or may not be under active investigation, and an established result may still have open follow-up work.
- value_kind ENUM: MEASURED, DERIVED, ESTIMATED, THEORETICAL, **MODEL_PREDICTED**. The last is used only for a predicted measurement value stored in topic_measurement. Classifications, masks and anomaly events never go there.

### 3.3 ML result structure

Three kinds of result need three suitable shapes, so they share model, version and provenance tables and differ only in how the prediction is stored.

| Table | Purpose | Key columns |
| --- | --- | --- |
| ml_model | One row per Lab model | slug, lab (EXOPLANET_FINDER, MARS_TERRAIN, MISSION_CONTROL), task type (CLASSIFICATION, SEGMENTATION, ANOMALY_DETECTION), title, summary |
| ml_model_version | One trained, evaluated version | model, version label, kind (BASELINE or DEEP), algorithm, training dataset and dataset version, split policy, code repository commit, training environment (LAPTOP, COLAB, KAGGLE), random seed, our evaluation metrics (JSON), baseline version compared against, limitations, model card text, private artifact key and checksum, status |
| ml_prediction | One prediction for one subject | model version, subject type (KEPLER_SIGNAL, ROVER_IMAGE, TELEMETRY_CHANNEL), subject reference, optional topic link, predicted label, score, class scores (JSON), plain explanation, the dataset's own label where known, data split (TRAIN, VALIDATION or TEST), input checksum, verification and publication status, ingestion run. Unique on model version and subject reference |
| ml_prediction_artifact | Files tied to a prediction | prediction, kind (FOLDED_GLOBAL, FOLDED_LOCAL, SOURCE_IMAGE, MASK, OVERLAY, TELEMETRY_SERIES), media asset, checksum |
| ml_anomaly_event | Anomaly events on a channel | prediction, origin (MODEL_FLAG or EXPERT_LABEL), start and end step, peak score, threshold, label type (POINT or CONTEXTUAL) where known, matched event |

Design notes:

- Recording the **data split** lets each Lab page say whether a signal or image was used in training, which keeps displayed results honest.
- Expert-labelled anomalies are stored as events too, so Mission Control can show flagged, correct and missed events side by side.
- Masks, overlays, folded light-curve views and telemetry series are files that reuse media_asset (storage key, licence, credit) and the existing CDN delivery. MySQL stores only the references.
- Predictions are published through the same staging and review path as provider data (section 4). Each carries model version and dataset version, so a result can always be traced.

### 3.4 AI and research tables

| Table | Arrives | Purpose |
| --- | --- | --- |
| ai_request_log (amended) | M11 | Per request: user or hashed IP, topic, explanation level, stage, outcome (ANSWERED, REFUSED_NO_SOURCE, REFUSED_LIMIT, REFUSED_CAP, ERROR), token counts, estimated cost in paise, latency, number of citations. Never the raw IP |
| ai_user_usage | M11 | Requests per user per day, for the daily limit |
| ai_spend_ledger | M11 | One row per month: cap, amount spent, amount reserved. Updated atomically so the cap cannot be exceeded under concurrency |
| rag_chunk | M13 | Metadata for each indexed passage: source kind (TOPIC_TEXT, MEASUREMENT, PAPER_ABSTRACT), source id, chunk position, text checksum, index version, evidence label, publication date. Citations resolve to these rows |
| research_paper | M17 | Source, external identifier or DOI, title, authors, publication date, venue, peer-review status (PEER_REVIEWED, PREPRINT, UNKNOWN), abstract, licence note, retrieval date, URL, content hash, statuses |
| topic_paper | M17 | Links a paper to a topic with a relevance note |
| paper_summary | M17 | AI-generated summary, findings and limitations, with generating model, prompt version and review status; always shown as AI-generated |
| paper_relation | M17 | Related papers: cites, cited by, similar |

Indexes: ml_prediction unique (model version, subject reference) plus (model version, publication status, subject type) and (topic); ml_anomaly_event (prediction, start step); rag_chunk (source kind, source id) and (index version); research_paper unique (provider, external id) and (publication date); ai_request_log (created at) and (user, created at).

That is 12 new tables plus the amended ai_request_log. The vector index itself is not a MySQL table.

### 3.5 ER diagram (new tables and their links)

```
erDiagram
  ml_model ||--o{ ml_model_version : has
  ml_model_version ||--o{ ml_prediction : produces
  external_dataset ||--o{ ml_model_version : trained_on
  ml_prediction ||--o{ ml_prediction_artifact : has
  media_asset ||--o{ ml_prediction_artifact : stores
  ml_prediction ||--o{ ml_anomaly_event : contains
  topic |o--o{ ml_prediction : links_to
  ingestion_run ||--o{ ml_prediction : published_by
  app_user |o--o{ ai_request_log : asks
  app_user ||--o{ ai_user_usage : counts
  topic |o--o{ ai_request_log : context
  topic ||--o{ rag_chunk : indexed_as
  research_paper ||--o{ topic_paper : cited_in
  topic ||--o{ topic_paper : has
  research_paper ||--o{ paper_summary : summarized_by
  research_paper ||--o{ paper_relation : relates
  ml_model { varchar slug enum lab enum task_type }
  ml_model_version { varchar version enum kind varchar dataset_version char code_commit json metrics varchar artifact_sha256 }
  ml_prediction { enum subject_type varchar subject_ref varchar predicted_label decimal score enum split }
  ml_anomaly_event { enum origin int start_step int end_step decimal peak_score }
  ai_spend_ledger { char month int cap_paise int spent_paise int reserved_paise }
  research_paper { varchar external_id enum peer_review_status date published_on }
```

## 4. ML integration

### 4.1 Publication path

Training and evaluation happen offline in the exoverse-ml repository. Results reach the product only as a reviewed bundle, the same way provider data does (v0.3 section 19).

1. **Develop and train** in exoverse-ml on a laptop, free Colab or free Kaggle.
2. **Evaluate** on data held out from training and tuning, against the simple baseline, and record results with seeds and checksums.
3. **Export a result bundle**: manifest.json (bundle schema version, model and version label, dataset and version, code commit, seed, creation time, file checksums), predictions.jsonl, metrics.json, model_card.md and an artifacts/ folder (masks, overlays, folded light-curve series, telemetry series).
4. **Import** in the local or staging environment through an internal exoverse-ml provider adapter in the ingestion module. It checks the schema version, checksums, row counts and label sets, then stages the rows. Nothing is published yet.
5. **Review**: a reviewer inspects metrics, a sample of predictions and artifacts, and the model card, then approves or rejects each version.
6. **Release** through a dedicated, reviewed bundle importer or publishing job that writes the prediction rows and syncs the files, run by an admin until the production review screen exists (M9 onward). The same path serves NASA data. Flyway stays for schema migrations only, never for prediction data.
7. **Retire**, never delete: a new model version adds new rows; the old version is marked RETIRED and stays traceable.
Import is idempotent: predictions are unique per model version and subject, so re-importing a bundle cannot create duplicates. Bundles contain plain data files only. No pickled or otherwise executable model files are ever loaded by the product.

### 4.2 The three Labs

|  | Exoplanet Finder | Mars Terrain Lab | Mission Control |
| --- | --- | --- | --- |
| Subject | Kepler Q1 to Q17 DR24 TCE signals from the NASA Exoplanet Archive | AI4Mars rover images | SMAP and MSL telemetry channels from the NASA JPL anomaly dataset |
| v1 / first model | Gradient boosting on catalogue features (period, duration, depth); runs on a laptop | DeepLabV3+ with a pretrained ResNet-50 encoder, trained on a GPU (Colab or Kaggle) | One LSTM per channel on 250-step windows, with smoothed errors and a dynamic threshold |
| Later model | v2: two-view 1D CNN, global view 2,001 bins and local view 201 bins, from light curves downloaded from MAST | None planned | None planned |
| Baseline | Gradient boosting (v1 itself is the baseline for v2) | Predict "soil" for every pixel | Z-score threshold on raw telemetry |
| Split rule | Split by star: all signals of one star in one split | Keep the expert-labelled test set untouched until the end | Never tune the threshold on the labelled anomalies used for reporting |
| Metrics shown (our own) | ROC-AUC, precision, recall | Per-class IoU, mean IoU; pixel accuracy secondary | Event-level precision and recall |
| Published per subject | Class, score, explanation, truth label, split, folded views (v2) | Mask and overlay files, split | Series with predicted values, error and threshold; flagged and labelled events |
| Frontend | Signal browser, light-curve chart, prediction panel | Image slider between original and overlay, class legend | Telemetry chart with threshold and events, baseline comparison |
| Milestone | M12 (v1), M14 (v2) | M15 | M16 |

Points that apply to all three:

- Every Lab page shows the model version, our own results against the baseline, the data split of the item shown, a Limitations section and a link to the model card. Numbers reported in papers are never displayed as ours.
- The Exoplanet Finder predicts candidates. It does not confirm planets or detect life, and a topic page link appears only where a topic exists for that signal. The Kepler DR24 table's column names and label definitions are checked against the Archive's documentation at the start of M12 (to verify).
- Mission Control shows downsampled series for display and says so. It is labelled experimental and not a spacecraft safety system.
- Displayed items are chosen by the reviewer (a curated set per Lab, size decided in each milestone), not the whole dataset.
- Image and telemetry credits and licences are recorded per asset. NASA media guidelines apply, as in v0.3.

### 4.3 The exoverse-ml repository

- **Layout:** data/ (git-ignored; only small checksum manifests are committed), notebooks/, src/exoverse_ml/ (data, features, models, evaluation, export), tests/, results/ (small metrics tables), model_cards/, docs/, a pinned environment file and a README that opens with the one-line summary, results table and limitations.
- **No large files in GitHub.** .gitignore covers datasets, model weights and arrays; a size check in pre-commit and CI rejects large files (a 1 MB threshold is proposed). Git LFS is not used.
- **Where artifacts live:** a private storage location with checksums recorded in committed manifests. Recommended: a private S3 prefix (open question Q16). Colab sessions use temporary storage and upload final files.
- **Reproducibility:** fixed seeds, a runs table written at every training run, dataset checksums, a locked environment, and the code commit recorded in each bundle.
- **Tests:** a check that no star appears in two splits, unit and bin-count checks, a schema test for exported bundles and a golden-file test for the importer fixtures.
- **CI:** lint and the tests above on small fixtures. Training never runs in CI.

### 4.4 Model cards

Every published version has a card with: purpose and what it must not be used for; data source, version and label definitions; method; split policy; our baseline-versus-model table with test-set size; error analysis; limitations; reproducibility details (commit, seed, environment, hardware); and version history. The product renders the card from stored text. Context from published papers may appear only in a separate, cited "from the literature" note.

### 4.5 When live inference may be introduced

Not in this roadmap. If a future feature must score visitor-supplied or very large unseen input, that is a change to SRS v2. The likely shape would be a second internal Python endpoint behind Spring Boot, reusing the rag-service pattern, with the same authentication and limits. It is deliberately not designed now.

## 5. AI and RAG architecture

### 5.1 Three stages

| Stage | Milestone | What it is | Runtime |
| --- | --- | --- | --- |
| A | M11 | Topic-page assistant. Spring Boot retrieves published topic text and measurements with SQL (keyword and structured lookup) and calls the LLM API directly | Spring Boot only |
| B | M13 | Python rag-service (FastAPI): embeddings, semantic retrieval, RAG, citation verification. Spring Boot calls it over a private network | Spring Boot + Python |
| C | M17 | Research Paper Explorer, paper summaries and the global Ask page, on top of the stage B service | Spring Boot + Python |

Stage A ships the whole user-facing contract (limits, citations, refusals, explanation levels, ledger) so stage B changes only what sits behind the RagClient interface.

### 5.2 Responsibilities

- **Spring Boot owns:** the public endpoints, authentication, per-user and per-IP limits, rate limits, the monthly spending budget, request logging, orchestration, and rendering of citations from database rows.
- **Python owns:** chunking, embeddings, the vector index, retrieval and reranking, prompt assembly, the LLM call, and citation verification. It never talks to the browser.
- **Internal contract (stage B):** POST /internal/v1/answer receives question, topic id (optional), explanation level, maximum output tokens and a request id. It returns answer text, the retrieved passage ids, the verified citation ids, a refusal reason if any, token counts and index version. Calls carry a shared-secret bearer token, travel over a private network only, and time out at 20 seconds with one retry at most. Spring Boot treats every response as untrusted input and re-checks the ids against rag_chunk.

### 5.3 Request flow

1. Spring Boot authenticates, checks the user's daily limit, the IP rate limit and the monthly cap, and **reserves** an estimated cost in ai_spend_ledger. Any failure returns a clear refusal before the LLM is called.
2. It calls RagClient.answer (SQL retrieval in stage A, Python in stage B).
3. Retrieved passages are placed in the prompt as data; the system prompt tells the model to answer only from them.
4. The model's answer must cite passage ids. The verifier checks each cited id was actually retrieved, and that each answer sentence with a factual claim has a supporting citation. Unverified sentences are removed. If nothing verified remains, the response is "not in the sources".
5. Spring Boot resolves ids to topic, section, source title and URL from the database and sends the answer to the browser. Evidence label, date and peer-review status come from the passage metadata, never from the model.
6. The reservation is settled to actual cost, and one ai_request_log row is written.

### 5.4 Explanation levels

Beginner, Intermediate and Advanced change the system prompt's reading level, vocabulary and use of equations. They never change which passages are retrieved, so the facts and citations stay the same. The default is Intermediate and the user's choice is remembered per account. Level names and prompt versions are stored with each logged request.

### 5.5 Corpus and licensing

Indexed: Exoverse's own published topic text and measurements, scientific metadata, and paper **abstracts** from providers that allow it (arXiv metadata, NASA ADS metadata and abstracts, subject to each provider's terms). Not indexed: full paper text, until licensing for each source has been checked. Each paper record stores source, retrieval date, licence note and a content hash. Provider terms are re-checked before a source is added to the index (open question Q12).

### 5.6 Vector search

- **First choice:** an in-process index inside the Python service, built from rag_chunk text at deploy time. At this corpus size (low thousands of chunks) exact search is fast and has no extra service to operate. The index is versioned and rebuilt, not updated in place.
- **Why not MySQL:** its VECTOR type can store embeddings, but the DISTANCE() function is available only in HeatWave and MySQL AI, not in the Community or Commercial editions we would run. Re-verified against the Oracle manual for versions 9.5 and 9.6.
- **Qdrant later, if justified:** evaluated against the same evaluation set, comparing retrieval quality, latency, memory use and operational cost. The decision is deferred and not committed to (decision D23).

### 5.7 Embeddings and model choice

One embedding model and one answer model are chosen at the start of M13 by running the evaluation set, within the budget. Both are configuration, not code. A hosted embedding API and a small local model are compared on retrieval quality and cost; the cheaper option that meets the retrieval target wins. Model names are not fixed here (to verify at the start of M13).

### 5.8 Spending control (₹500 per month)

- **Hard cap in the database:** ai_spend_ledger holds the month's cap in paise. A request reserves its estimated worst-case cost with an atomic conditional update; if the reservation does not fit, the request is refused. After the call the reservation is settled to actual usage.
- **Per-request limits:** a maximum number of input passages, a maximum question length, a maximum output token count, and a short timeout.
- **Per-user and per-IP limits:** daily request counts (defaults to be tuned, starting small), plus a burst rate limit. Anonymous use is not allowed on the assistant; users must be signed in.
- **Provider-side cap:** a monthly spending limit is set in the LLM provider's own console as a second line of defence.
- **Cache:** repeated identical questions about the same topic and level return the stored verified answer without a new LLM call, until the index version changes.
- **Degradation order:** warn at 80% of budget, switch to cached answers and shorter outputs at 90%, show "assistant paused until next month" at 100%. The atlas is unaffected.
- **Review:** the ledger is reviewed monthly; the cap is a planning ceiling, not a promise that it suffices (risk R19).

### 5.9 Security for AI

- Retrieved text and user questions are treated as data, never instructions. Prompts mark them clearly and the system prompt forbids following instructions inside them (prompt injection, risk R21).
- The model has no tools, no network access and no database access. It only returns text.
- Output is rendered as plain text or sanitised markdown, never as HTML.
- Logs keep question text only if needed for evaluation, for a short retention period, and never alongside an IP address or email. Personal data is minimised and a user can delete their history.
- The service token is rotated and kept in secrets storage, not in the repository.

### 5.10 Evaluation

A hand-verified set starts at about 50 questions with expected answer points and expected source passages, and grows to cover every stage. It includes questions the corpus cannot answer (the correct result is a refusal), conflicting-source questions and injection attempts. Measured every time the prompt, model, chunking or index changes:

- answer accuracy (checked by me against the reference, with spot checks by you)
- retrieval quality (is the expected passage in the top results?)
- citation correctness (does each cited passage support its sentence?)
- correct refusals on unanswerable questions
- hallucination rate (claims with no supporting passage)
Targets are agreed once the first baseline is measured, not guessed now (decision D25). Results are stored with the prompt, model and index versions so changes can be compared.

### 5.11 Research Paper Explorer (stage C)

Papers are fetched through the existing provider and ingestion path, staged, reviewed and published like any other data. A paper page shows metadata, abstract, peer-review status (PEER_REVIEWED, PREPRINT or UNKNOWN), the topics it relates to, and a generated summary clearly marked AI-generated with its limitations. Summaries are based on the abstract only and pass the same citation verification. Where papers disagree, the page shows both positions with their evidence labels and does not average or pick a winner. The global Ask page uses the same endpoint as the topic panel with no topic context.

## 6. API, security, delivery and operations

v0.3 conventions are unchanged (versioned /api/v1, DTOs not entities, consistent error shape, pagination, OpenAPI). This section lists only what is added or amended.

> **Performance and scalability guidance.** For cross-milestone performance, query design, caching, media delivery, 3D rendering, observability and load-testing principles (distinguishing the current baseline from recommended M8+ target infrastructure), see [EXOVERSE_PERFORMANCE_AND_SCALABILITY.md](EXOVERSE_PERFORMANCE_AND_SCALABILITY.md).

### 6.1 API additions

| Endpoint | Auth | Arrives | Purpose |
| --- | --- | --- | --- |
| GET /api/v1/labs | public | M12 | List the three Labs with current model version |
| GET /api/v1/labs/{lab}/model | public | M12 | Model card text, our metrics, baseline comparison, limitations |
| GET /api/v1/labs/exoplanet-finder/signals | public | M12 | Curated signals with filters, paginated |
| GET /api/v1/labs/exoplanet-finder/signals/{ref} | public | M12 | One signal: prediction, score, truth label, split, views |
| GET /api/v1/labs/mars-terrain/images and /images/{ref} | public | M15 | Curated images with mask and overlay URLs |
| GET /api/v1/labs/mission-control/channels and /channels/{ref} | public | M16 | Channels, series, threshold, flagged and labelled events |
| POST /api/v1/ai/ask | signed in | M11 | Ask a question (topic optional), with explanation level |
| GET /api/v1/ai/usage | signed in | M11 | Remaining daily requests and assistant availability |
| DELETE /api/v1/ai/history | signed in | M11 | Delete the user's stored question history |
| GET /api/v1/papers, /papers/{id} | public | M17 | Paper explorer |
| GET /api/v1/topics/{slug}/papers | public | M17 | Papers related to a topic |
| POST /internal/v1/answer (Python) | service token | M13 | Internal only, not routed publicly |
| GET /api/v1/features | public | M9 | Release flags for navigation: accounts (M9), labs (true once a Lab is published), ask (true once the global Ask page is live). The frontend shows only destinations flagged on; no empty or coming-soon links |

Lab endpoints return only PUBLISHED rows. Ask responses include answer text, citations (title, section, link, evidence label, date), refusal reason, and remaining limit. Admin import and review endpoints extend the v0.3 set with ML bundle import and version approval.

### 6.2 Security additions

| Area | Decision |
| --- | --- |
| Assistant access | Signed-in users only; limits per user and per IP; monthly cap enforced in the database |
| Service-to-service | Private network, bearer token from secrets storage, no public route to Python, token rotation procedure documented |
| Prompt injection | Retrieved text treated as data, no model tools, output sanitised, citations resolved from the database (section 5.9) |
| Model files | Bundles contain data only; no pickle or executable artifacts are loaded by the product |
| Cost abuse | Reservations before calls, small output limits, cache, provider-side cap |
| Privacy | Question logs minimised, short retention, deletable by the user, never joined to raw IP or email |
| Dependencies | Python dependencies pinned and scanned in CI alongside the Java ones |
| Upload surface | None added: there are no user uploads in any Lab or in the assistant |

### 6.3 Docker and environments

- Local Compose adds one optional rag-service container from M13. It is not needed for the atlas or for stage A.
- The exoverse-ml repository runs in its own Python environment on the laptop, Colab or Kaggle; it is not part of the product containers.
- Production adds one container for Python on the same EC2 host as Spring Boot, with the port closed to the internet. A second host is considered only if memory demands it.

**Implementation note (20 December 2026, AD-3, D29).** The Compose files merged into `develop` through PR #46 are in `infrastructure/docker/`. Their usage is in the root `README.md`. The two stack commands below run in that folder; the harness runs from the repository root. There are two stacks, plus the offline harness that runs the production stack:

| Configuration | Command | Files merged | Services | The page is served by | Ports published to the host |
| --- | --- | --- | --- | --- | --- |
| Development stack | `docker compose up` | `docker-compose.yml`, then `docker-compose.override.yml`. Compose merges the override automatically | MySQL 8.4 (named volume); the API image with the `local` profile; the Vite development server (`frontend/Dockerfile.dev`) | Vite, with `frontend/src` mounted for hot module replacement and `/api` proxied to the `api` service | MySQL on `127.0.0.1:${MYSQL_PORT:-3306}`; the API on `${API_PORT:-8080}` and Vite on `${FRONTEND_PORT:-5173}`, both on all host interfaces |
| Production stack, run locally | `docker compose -f docker-compose.yml -f docker-compose.prod.yml up --build` | `docker-compose.yml`, then `docker-compose.prod.yml`. Naming the files leaves the development override out | MySQL 8.4; the API image; the Nginx `web` image (`frontend/Dockerfile`) | Nginx, which serves the built frontend and forwards `/api` and `/actuator/health` to the API | MySQL on `127.0.0.1:${MYSQL_PORT:-3306}`; `web` on `${WEB_PORT:-8081}` |
| Offline demonstration harness | `node infrastructure/docker/offline-demo.mjs`. `--build` first builds the images while online (`OFFLINE_DEMO.md`) | `docker-compose.yml`, `docker-compose.prod.yml`, then `docker-compose.offline.yml`: the production stack with an offline overlay | The production stack's three services, as the project `exoverse-offline`, from a fresh volume. Nothing is pulled, and nothing is built unless `--build` is given. MySQL and the API are on an internal network with no route out | Nginx, as in the production stack | `web` only, on `127.0.0.1:${OFFLINE_WEB_PORT:-8082}`. MySQL is not published |

In both stacks MySQL and the API have health checks, and in the production stack `web` has one too. `up --wait` therefore returns only when the stack can be used.

The harness rehearses and checks the M3 demonstration. It reports each check as PASS, FAIL, NOT MET or SKIPPED. It does not replace the M3 exit gate (v0.3 section 11) and does not declare it met. On 20 December 2026 it was rehearsed on a connected machine, without a seed bundle, so the demonstration has not passed (status log, section 2). Which configuration the gate's "clean docker compose up" refers to is **open**: the harness's use of the production stack is an interpretation, not an owner decision (section 8.6; status log, section 3).

The implementation differs from v0.3 section 10, "Docker (taught in M1)", in these ways. They are recorded here, and v0.3 is unchanged:

1. v0.3 has `docker-compose.yml` run `mysql`, `api` and `web`. Here the base file runs `mysql` and `api`. Plain `docker compose up` adds the Vite development server, and the Nginx `web` service is in `docker-compose.prod.yml`.
2. v0.3 says only `web` publishes a port. Here MySQL is published on `127.0.0.1` only (`${MYSQL_PORT:-3306}`). The development stack also publishes the API (`${API_PORT:-8080}`) and Vite (`${FRONTEND_PORT:-5173}`), on all host interfaces.
3. v0.3 adds health checks with the other production Compose settings. The health checks are already in place. Restart policies for the API and `web`, resource limits, env-file secrets and GHCR publishing remain M8 work.

The owner merged this implementation (PR #46) and asked for it to be recorded (20 December 2026). Whether these differences are accepted as the design is not recorded as a separate owner decision.

### 6.4 CI/CD

- Backend and frontend pipelines are as in v0.3.
- **Implementation note (20 December 2026, AD-3, D29).** In `develop`:
  - Backend CI builds the API image (`exoverse-api:ci`), and Frontend CI builds the Nginx image (`exoverse-web:ci`) and the development image (`exoverse-frontend-dev:ci`). Nothing is pushed.
  - E2E CI (`.github/workflows/e2e.yml`) runs on pull requests into `develop` and on pushes to `develop`. Both of its jobs run on each of those events and run the same Playwright journeys (`frontend/e2e/`), in two different environments:
    - **`e2e-journeys`, "Run End-to-end Journeys" (PR #44).** No application container is used:
      - Compose starts only the MySQL service (`docker-compose.yml`).
      - Playwright starts the backend from source on the runner (`mvnw spring-boot:run`, port 18080, database `exoverse_e2e`) and the Vite development server (port 5174), which proxies `/api` to that backend (`frontend/playwright.config.ts`).
      - On failure, the job uploads the Playwright report.
    - **`full-stack-journeys`, "Run Journeys on the Docker Stack" (PR #46).** No server runs outside the containers:
      - The job builds the production images and starts the production stack (`docker-compose.yml` and `docker-compose.prod.yml`, project `exoverse-ci`), waiting until the stack is healthy (`up --wait`).
      - It runs the journeys against Nginx on port 8081 (`E2E_BASE_URL`), so Playwright starts no server of its own.
      - On failure, it uploads the Playwright report and the stack's logs.
      - It always ends with `down --volumes --remove-orphans`, which removes only that project's containers, network and volume.
  - In both jobs, every journey also fails if the page requests another origin (`frontend/e2e/same-origin.ts`, PR #46).

  The implementation differs from v0.3 section 10 in these ways:
  1. v0.3 runs the end-to-end tests on pull requests into `main`. Here they run on `develop`.
  2. v0.3 lists the pull-request workflows "as required checks". Neither `develop` nor `main` requires a status check: their rulesets require a pull request but no status check, checked 20 December 2026. Whether to require them is a repository setting for the owner to decide (status log, section 3).
- rag-service gets its own pipeline: lint, type check, unit tests, an evaluation-set smoke test on a tiny fixture index, container build and dependency scan. The full evaluation runs manually before a release.
- exoverse-ml runs lint, unit and schema tests and the large-file check. Training never runs in CI.
- A release that changes the prompt, model or index version must include an evaluation report.

### 6.5 Testing

| Layer | What is tested |
| --- | --- |
| Spring Boot | Limit and ledger logic (including concurrent requests against the cap, with Testcontainers MySQL), citation rendering, refusal paths, bundle import validation and idempotency |
| Contract | The internal answer endpoint, with Spring Boot tested against a stub and the Python service tested against recorded requests |
| Python | Chunking, retrieval on a tiny fixed corpus, citation verification (a cited id that was not retrieved must be rejected), refusal on empty retrieval |
| Evaluation | The hand-verified set, run on demand and before every release that changes the assistant |
| Frontend | Lab components with fixture data, assistant states (loading, answer, refusal, limit reached, unavailable), keyboard and screen-reader checks |
| ML repo | Star-level split test, bundle schema test, importer golden files |

### 6.6 Monitoring and cost visibility

Beyond v0.3 monitoring: LLM spend against the cap, requests by outcome, refusal rate, average citations per answer, retrieval latency, LLM latency, Python service health and cache hit rate. An alert fires at 80% of budget and on any spike in errors from the internal service. All of this is read from ai_request_log and ai_spend_ledger first; a metrics stack is not added for it.

## 7. Milestones and learning

The roadmap matches SRS v2 section 12. M0 to M8 are unchanged from v0.3 and still launch the atlas without ML or AI. Milestones are ordered by dependency, not by calendar; no dates are promised.

![milestone dependencies v0.4](media/Exoverse---Technical-Blueprint-v04-image2.png)

> **Figure (from source DOCX).** milestone dependencies v0.4

> *This figure is stored as `docs/media/Exoverse---Technical-Blueprint-v04-image2.png`.*

> *Note (20 December 2026): the figure predates milestone M18 and does not show it. M18 needs M6 and M8 (section 7.1). The image is not edited.*

milestone dependencies v0.4

### 7.1 Release 2 milestones

| Milestone | Delivers | Needs | Exit check |
| --- | --- | --- | --- |
| M9 Accounts | Registration, login, saved topics, history; ADMIN review screen in production | M8 | A user can sign up, save a topic and delete the account; reviewer approves a record in production |
| M10 Extended providers | JPL, MAST, Gaia, arXiv, Crossref; NASA ADS if the terms check passes (to verify) | M5, M9 | New data arrives only through staging and review; provider terms recorded |
| M11 Assistant stage A | Topic-page assistant, Spring Boot and SQL retrieval, limits, ledger, explanation levels, refusals | M9 | Cap cannot be exceeded under concurrent requests; unsourced questions are refused |
| M12 ML result platform and Finder v1 | ml module and tables, dedicated reviewed bundle importer or publishing job (separate from Flyway schema migrations), review, Labs area, tabular baseline results | M5, M9 | A bundle imports twice without duplicates; reviewer approves; Lab page shows our results and limitations |
| M13 Assistant stage B | Python rag-service, embeddings, in-process index, citation verification, evaluation set | M11 | Evaluation report recorded; a fabricated citation id is rejected in tests |
| M14 Finder v2 | Two-view CNN results beside the baseline, folded views | M12 | Comparison against v1 on the same star-level split published |
| M15 Mars Terrain Lab | Segmentation overlays, per-class results, comparison slider | M12 | Test set untouched until the final evaluation; per-class IoU published |
| M16 Mission Control | Telemetry chart, threshold, flagged and labelled events, baseline comparison | M12 | Event-level results published against the z-score baseline |
| M17 Assistant stage C | Research Paper Explorer, summaries, global Ask page | M10, M13 | Paper pages show peer-review status; summaries pass citation verification |
| M18 Wormhole illustrative prototype | A clearly labelled illustrative wormhole experience (SRS FR-07), built on the M6 experience shell | M6; M8 (Release 2). Also an owner-approved experience type, which is **not approved**: only `PLANET_VIEWER` is approved | It states plainly that it illustrates a theoretical object and that no wormhole has been observed; it never presents a physically operational wormhole (SRS section 2.2); the M6 fallback, accessibility and performance rules apply (SRS FR-13); its evidence label and visual class are set by review, never assumed |

M12, M14, M15 and M16 do not depend on the assistant, and M11 does not depend on any Lab, so the two tracks can be reordered if one proves harder than expected. M18 depends on neither track.

**M18 (approved 20 December 2026; D28, Q18).** The owner placed the wormhole illustrative prototype that SRS FR-07 allows in Release 2 on 19 December 2026 (decision B-J4, option A), where v0.3 section 3 already lists it. None of M9 to M17 covers a 3D experience, so on 20 December 2026 the owner approved a new milestone, M18, for it. Its exit check is the one written on 19 December 2026 for the prototype's card, unchanged. The milestone approval does not approve an experience type (only `PLANET_VIEWER` is approved; a new type needs its own owner decision), any topic content, an evidence label, a visual class, a schedule or any implementation. Nothing in Release 1 changes.

### 7.2 ML learning track (offline, in parallel)

This follows your decision to start experimenting once the Java foundation is underway. It lives in exoverse-ml and has no public deadline.

1. **From M3:** Finder baseline on a laptop. Learn data loading, star-level splits, gradient boosting, ROC-AUC, precision and recall, and why a split mistake inflates results.
2. **Around M8 to M10:** reproducible runs, model cards and the result bundle format, so M12 only has to import them.
3. **Before M14:** light-curve folding, binning and the two-view CNN on Colab or Kaggle.
4. **Before M15:** segmentation basics, IoU, pretrained encoders and class imbalance.
5. **Before M16:** LSTM forecasting, smoothed errors, dynamic thresholds and event-level scoring.
A Lab is published only when its results beat or honestly explain its baseline and its model card is complete. If a model does not beat the baseline, we publish that result and what it taught us.

### 7.3 Technology learning order

Unchanged through M8 from v0.3 (Spring Boot, JPA and Flyway, Docker, CI, React and TypeScript, R3F, AWS). Added for Release 2: Spring Security and sessions (M9), rate limiting and atomic budget updates (M11), FastAPI and embeddings (M13), PyTorch (M14 to M16) and evaluation of retrieval systems (M13). Each is taught when introduced, with documentation first and code only after approval.

### 7.4 Scope guard

The ML scope is exactly the three Labs above plus the assistant. Any other ML idea needs your explicit proposal, an SRS change and a new milestone before it appears in any plan.

## 8. Risks, decisions and consistency review

### 8.1 New gaps (continue v0.3 numbering)

| ID | Gap | Resolved in |
| --- | --- | --- |
| G12 | No structure for classification, mask and anomaly results | Section 3.3 |
| G13 | No rule for where datasets and model files live | Section 4.3 |
| G14 | No path from offline models to published pages | Section 4.1 |
| G15 | No spending control for LLM calls | Section 5.8 |
| G16 | No defence against fabricated citations | Sections 5.3, 5.9 |
| G17 | No way to measure assistant quality | Section 5.10 |

### 8.2 New risks (continue v0.3 numbering)

| ID | Risk | Mitigation |
| --- | --- | --- |
| R16 | ML results look more authoritative than they are | Label as model results, show baseline, split and limitations, never present paper numbers as ours |
| R17 | Data leakage inflates Finder results (several signals of one star in train and test) | Split by star, automated test, error analysis in the model card |
| R18 | Large files committed to GitHub | .gitignore, size check in pre-commit and CI, manifests only |
| R19 | ₹500 per month proves too small | Hard cap, cache, small outputs, monthly review; assistant pauses rather than overspends |
| R20 | Assistant hallucinates or cites wrongly | Retrieval-only answers, id verification, refusal on no source, evaluation set |
| R21 | Prompt injection through retrieved text or questions | Text as data, no model tools, sanitised output, citations from the database |
| R22 | Paper licensing or provider terms restrict use | Abstracts and metadata only, terms checked per source, licence note stored |
| R23 | Python service adds operational load for one developer | Introduced only at M13, one container, atlas independent of it |
| R24 | Labs grow into a research project and delay the product | Atlas ships at M8 first, each Lab has an exit check, a Lab may ship with an honest negative result |
| R25 | Colab or Kaggle quotas and session limits interrupt training | Baselines first on a laptop, checkpoints saved to storage, smaller datasets for development |

### 8.3 Decisions

Confirmed by you in the Scope Alignment review (C8 to C20 match SRS v2). Blueprint decisions D17 to D26 record how each is implemented.

| ID | Decision | Section |
| --- | --- | --- |
| D17 | Five evidence labels; research status is a separate field | 3.2 |
| D18 | MODEL_PREDICTED only for predicted measurement values; other ML results use dedicated tables | 3.2, 3.3 |
| D19 | ML results published as reviewed batches; no live inference in this roadmap | 4.1, 4.5 |
| D20 | Separate exoverse-ml repository; no datasets or model files in GitHub | 4.3 |
| D21 | Finder v1 is a tabular baseline on a laptop; v2 is a two-view CNN | 4.2 |
| D22 | Assistant in three stages; Spring Boot owns public API, limits and orchestration; Python is internal | 5.1, 5.2 |
| D23 | In-process vector index first; Qdrant evaluated later on our evaluation set, not committed to | 5.6 |
| D24 | Corpus is own content, scientific metadata and abstracts; no full paper text until licensing is checked | 5.5 |
| D25 | Evaluation targets set after the first measured baseline | 5.10 |
| D26 | ML scope is exactly three Labs plus the assistant | 2, 7.4 |
| D27 | (Decided 12, 14 and 15 December 2026. The classification data model was recorded here on 16 December 2026 and Q-H and Q-M on 19 December 2026; the full record, written on the decision dates, was committed on 20 December 2026. Matches SRS C21.) The visual and interaction direction and its data model: VIS-D11 to VIS-D20, K1 to K7 and O1 to O9 (O7 to O9 from the final review pass), recorded in `Exoverse — Visual and Interaction Specification.md` section 2 (the specification's owner review is pending). The VIS- prefix is separate from this table's IDs.<br>**Classification data model (O1, O3, O7, O8):**<br>**Vocabulary:** four visual classes, `OBSERVATION`, `SCIENTIFIC_VISUALIZATION`, `ILLUSTRATIVE_VISUALIZATION` and `ARTIST_IMPRESSION`.<br>**Experience:** `experience.scene_class` and `scene_caption`, required once published.<br>**Poster:** exactly one `POSTER` link per portal experience, with the scene's class.<br>**Rename:** `media_asset.image_class` is renamed `visual_class` by a new M6 Flyway migration. V1 is never edited. The V1-asserting tests change in the same commit.<br>**Before any migration:** the final schema and migration plan are reviewed and every target database is audited.<br>**Supersedes:** v0.3's `image_kind` field and its "simulation" / "hypothetical simulation" image type (v0.3 sections 2 gap G3, 6 and 19). "Hypothetical" is a qualifier, not a class.<br>**Unchanged:** no milestone boundary.<br>**Also recorded (14 December 2026):** Q-H (decided 12 December 2026): dashed outlines are reserved for computed or model-predicted results, and an artist's impression is shown by ○ and its written label, never with a dashed outline. Q-M (decided 14 December 2026): Q-H covers visual-class marks and their classification treatment only; the AI-generated chip keeps its dashed outline and the Speculative label its dashed-circle icon; visual class, model-prediction status and evidence label stay separate. The review decisions VIS-C1 to VIS-C4 of 14 December 2026 (specification §2.4).<br>**Second update (14 December 2026):** the owner's decisions VIS-C5 to VIS-C8 (specification §2.5): the astronaut as a recurring companion, restrained inside the observatory (Q-O); selected spatial transitions beyond the homepage (Q-R); the branching timeline as a later What If experience (Q-P); separate topic and experience records (Q-Q). Nothing is scheduled; the concrete branching records need an SRS and Blueprint amendment before any schema or API work.<br>**Also recorded (15 December 2026):** VIS-C9 (Q-T: a companion outside the visualization leaves its class unchanged), VIS-C10 (the cinematic black-hole direction; class after the documented basis, O4) and VIS-C11 (M4 functional homepage skeleton with a placeholder hero; M7 cinematic homepage).<br>**Also recorded (28 December 2026):** VIS-C12 to VIS-C21 (specification §2.7), the owner's decisions on the Release 1 visual implementation; VIS-C13 and VIS-C14 end with the M6 migration.<br>The companion rules (VIS-C5, VIS-C9) are visual only and add no schema. Visual Guide v2.0 sections 1.1, 14.3, 14.5, 14.6, 14.8 and 16 | 9, 9.3; Visual Guide v2.0 1.1, 14.3 |
| D28 | (19 December 2026, owner decision B-J4, option A; matches SRS C22) The wormhole illustrative prototype allowed by SRS FR-07 is Release 2 scope, not Release 1. This follows v0.3 section 3, which already lists it under Release 2; v0.3 section 11's "Future enhancements" entry no longer covers it. No M9 to M17 milestone covers a 3D experience, so on 20 December 2026 the owner approved a new Release 2 milestone for it, M18 Wormhole illustrative prototype (Q18 answered). Its experience type is not approved. It illustrates a theoretical object: no wormhole has been observed. Release 1 scope is unchanged | 1, 7.1 |
| D29 | (20 December 2026, owner decision AD-3, infrastructure scope) The M1 to M3 infrastructure closure moves forward from M8: the Docker images, the full-stack Compose stack and the Playwright end-to-end tests in CI. It was implemented in PRs #42, #43, #44 and #46, all merged into `develop` on 20 December 2026. Sections 6.3 and 6.4 record that implementation and where it differs from v0.3 section 10. AD-3 approves this scope only: it changes no milestone boundary or exit check, and it does not complete M3. M3 still needs the approved TRAPPIST-1e seed bundle and the network-disconnected demonstration | 6.3, 6.4 |
| D30 | (29 December 2026, owner decision AD-1, Option 2a, Sequential Milestones) Milestones run one at a time. M4 is completed and accepted by the owner before any M5 implementation starts, and M4 and M5 development do not run in parallel. M5 planning and read-only preparation may continue. This confirms `CLAUDE.md`'s "one milestone at a time" and amends v0.3 section 11 and decision D16 in one point: "M4, M5 and M6 can run in any order" no longer holds for M4 and M5. M5's dependency on M3 is unchanged, so M5 now waits for both. D30 decides nothing else: not AD-2 (the M5 data path), not the open "M5 start" question about the M3 dependency, and not live requests to NASA (card F5.0) | 7 |

### 8.4 Open questions

| ID | Question | Needed by |
| --- | --- | --- |
| Q12 | Confirm provider terms for abstracts: arXiv, NASA ADS and Crossref | M10 |
| Q13 | Daily request limits per signed-in user (a small default is proposed) | M11 |
| Q14 | Which embedding and answer models, chosen by evaluation within the budget | M13 |
| Q15 | How many items per Lab are curated for display | M12, M15, M16 |
| Q16 | Where private artifacts live: private S3 prefix (recommended) or another store | M12 |
| Q17 | Curated-fact content model and API for the visitor-first topic page (see `UI_UX_REFERENCE.md`, "Visitor-First Topic Pages"): structured facts per topic (fact type, visitor-friendly sentence, comparison reference, assumptions), link to the backing measurement, source-of-truth rule against drift, reviewed Earth, Neptune and Jupiter reference constants, visual class on `MediaDto`, hand-written and reviewed versus controlled-template authoring, and the rules for deriving the visitor certainty indicator from the existing `value_kind` and `evidence_label`. The indicator is derived, not stored; no new independent confidence field or classification is approved. Proposal only; no schema, DTO, endpoint or milestone change | Blocks topic-page frontend implementation until the content model and API requirements are decided; does not block unrelated M0 to M8 work. Advanced comparisons align with M6 and M7 |
| Q18 | Only the milestone is open, not the release: Release 2 is decided (D28, owner decision B-J4, option A) and this question does not reopen it. Which Release 2 milestone carries the wormhole illustrative prototype: a card added to an existing milestone, or a new Release 2 milestone, which would change the M9 to M17 range used in SRS section 12 and in `CLAUDE.md`. Re-checked 19 December 2026: no M9 to M17 milestone delivers an experience or 3D work, so a new milestone (M18) was proposed. **Answered 20 December 2026:** the owner approved a new Release 2 milestone, M18 Wormhole illustrative prototype (section 7.1); Release 2 is now M9 to M18. Its experience type is not approved and needs a separate owner decision | Answered |
| Q19 | Classification data model (section 9.3). It renames the media column `image_class` to `visual_class` and adds `ILLUSTRATIVE_VISUALIZATION`, gives `experience` a `scene_class` and `scene_caption` that are required once published, adds a `POSTER` role on `experience_media`, moves the experience bundle to format version 2 and adds DTO fields additively. **Decided 12 December 2026 (O1 to O4):** model, ◎ ILLUSTRATIVE mark, composite order, F3.6 sphere as illustrative; the black-hole class waits for its documented basis. **Decided in the final review pass (O7 to O9):** the `visual_class` name, exactly one poster for every portal experience, and a reviewed, fill-only classification of existing records. Still open: the poster reference in bundle version 2, the storage of "Hypothetical", and the specification's other open questions (section 13). The final schema and migration plan are still to be reviewed | Migration plan review before M6 classification work |
| Q20 | Media model for video, 3D models and audio (section 9.3). It requires a class on `VIDEO` and `MODEL_3D`, and adds an `AUDIO` media type with `audio_kind` (recording, sonification, composed) and `duration_ms`. **Decided 12 December 2026 (O5)**, with conditions (section 9.3). Still open, for M7 planning: whether sound plays outside the observatory and how it is referenced (specification Q-C), and where the instrument, mission, dataset and text alternative for content audio are stored (Q-J). Resolves Visitor Plan U10 | Migration plan review before M7 audio work |

Q7 to Q11 from SRS v2 remain as listed there. Nothing blocks writing code for M0 to M8, except that Q17 must be decided before topic-page frontend implementation, the reviewed migration plans for Q19 and Q20 before M6 classification work and M7 audio work.

### 8.5 Provider note

NASA ADS requires a bearer token and currently allows 5,000 regular requests per day. It stays marked "to verify" in the provider matrix until its terms for abstract use are confirmed (Q12). TRAPPIST-1 is probably not in the Kepler Q1 to Q17 data, so the Finder shows no prediction on the TRAPPIST-1e page (to confirm in M12).

### 8.6 Consistency review

Checked against SRS v2 and the Visual Guide v2 plan:

| Check | Result |
| --- | --- |
| Milestones M0 to M18 and their order match SRS v2 section 12 (M18 added to both on 20 December 2026) | Matches |
| Five evidence labels and the separate research status match SRS FR-04 and FR-32 | Matches |
| MODEL_PREDICTED limited to predicted values; other ML results use dedicated structures (SRS section 6) | Matches |
| ML scope is exactly three Labs plus the assistant; no other ML project appears anywhere | Matches |
| Atlas launches at M8 with no ML or AI dependency | Matches |
| Decisions C8 to C20 are each implemented by a section above | Matches |
| Visual Guide v2 must show the "Model prediction" label and the five evidence labels with research status chips | To check when the guide is written |
| Homepage direction is unchanged; hero decision V1 is settled (custom 3D render, layered images, Homepage Breakdown v0.2); ember accent (V5) remains open | Open, not blocked |
| Wormhole illustrative prototype is Release 2 in SRS (FR-07 note, section 12, C22), here (D28, section 7.1, section 1) and in v0.3 section 3; no Release 1 milestone includes it | Matches (19 December 2026). Its milestone is M18 in both (20 December 2026) |
| Amendment A1 (section 9) keeps M0 to M8 boundaries, pulls no Release 2 work forward, and keeps L4 Journey out of Release 1 | Matches (12 December 2026) |
| Smooth-scrolling decision V2 closed as native scrolling (VIS-D18) in the Breakdown and Visual Guide | Matches (12 December 2026) |
| Four visual classes, the `visual_class` column name, scene class, the required poster, audio kind and the "Hypothetical" qualifier are the same in SRS FR-08 and section 6, this section 9.3, Visual Guide sections 14.3 and 14.8, and Breakdown section 3 | Matches (12 December 2026, after the final review pass) |
| Every v0.3 passage that the A1 model contradicts is recorded as superseded (sections 1, 9.2, 9.3 and 9.6), and v0.3 itself is unchanged | Matches (12 December 2026) |
| Review decisions VIS-C1 to VIS-C4 applied in the same words to the specification, SRS C21, D27, section 9.1, the performance doc, the Visual Guide and the Visitor Plan | Matches (14 December 2026) |
| Owner decisions VIS-C5 to VIS-C8 recorded in the specification §2.5 and §13, SRS C21, D27, section 9.1, the Visual Guide, the Homepage Breakdown §8 and the performance doc | Matches (14 December 2026, second update) |
| VIS-C5 (the companion inside the observatory) against the composite rule R-2 (O3): a companion rendered inside a classified scene caps the scene at artist's impression | **Decided** (15 December 2026, VIS-C9): a companion outside the canvas leaves the class unchanged; drawn inside, R-2 applies |
| Release 1 schedules one astronaut asset (the M7 hero) and homepage-only scroll choreography, while VIS-C5 and VIS-C6 permit more | **Open** (14 December 2026; specification Q-U). Nothing is added to M6 or M7 until milestone planning decides |
| Owner decisions VIS-C9 to VIS-C11 recorded in the specification §2.6 and §13, SRS C21, D27, the Visual Guide and the Homepage Breakdown | Matches (15 December 2026) |
| Homepage scope: v0.3 section 11 puts the home hero in M7 and lists no homepage in M4, while the Homepage Breakdown builds a placeholder hero skeleton in M4 | Matches (15 December 2026, VIS-C11): M4 delivers the functional homepage skeleton, M7 the cinematic homepage |
| AD-3 (D29) moves infrastructure work earlier. The M1, M2 and M3 exit checks in v0.3 section 11 and the M3 exit gate stay as written | Matches (20 December 2026). M1 and M3 are not recorded as complete. M3 is blocked until the approved TRAPPIST-1e seed bundle is loaded and the demonstration passes on a network-disconnected machine (status log, section 2) |
| Compose and CI implementation against v0.3 section 10 | Differences recorded in sections 6.3 and 6.4 (20 December 2026). **Open:** which Compose configuration the M3 gate's "clean docker compose up" refers to. The development stack is plain `docker compose up`; the offline harness uses the production images (status log, section 3) |

This document is delta-style: it restates what changed and gives a status for every v0.3 section in section 1. A consolidated full v0.4 copy can be produced after you have reviewed this one.

## 9. Amendment A1: visual and interaction direction (12 December 2026)

The owner approved the direction **Atlas, Instrument and Observatory** (decisions VIS-D11 to VIS-D20) and the resolution of conflicts K1 to K7. The consolidated reference is `Exoverse — Visual and Interaction Specification.md`. The VIS- prefix keeps those decisions apart from this Blueprint's own D1 to D26. Release boundaries are unchanged: M0 to M8 is Release 1 and nothing from M9 to M18 moves earlier.

### 9.1 Frontend 3D architecture (amends v0.3 section 8)

- **Portal.** A topic page (and the homepage Experiences section) shows a portal: a scene-derived poster, a destination title, the class mark supplied by the backend and an "Enter observatory" control. `ExperienceCanvas` still loads with `React.lazy` only after Enter.
  - No 3D asset (model, texture or other scene asset) loads before the visitor explicitly enters (VIS-C2, 14 December 2026).
  - Only the viewer code may be prefetched, under the conditions in the specification §7.2.
- **Full-bleed observatory.** Entering grows the portal into a full-bleed scene with HTML annotations, controls and an information panel layered over it.
  - The active experience is represented in the URL, so refresh, Back and sharing work.
  - Close returns to the original page with focus on the opening control.
  - Route paths are set in the M6 plan.
  - The site navigation, the visual-class mark with its label and the sources control stay reachable (persistent chrome). Every meaningful interactive 3D object has an accessible HTML twin and an index entry. An always-visible key legend explains the available interactions. All three were approved on 14 December 2026 (VIS-C3).
- **Camera drift.** Subtle cursor-responsive drift on desktop fine-pointer devices.
  - The listener is on the canvas only. The only document-level input listener is Escape, while the observatory is open (VIS-C1, 14 December 2026). Page-visibility events are lifecycle events, not input listeners: they pause rendering and stop or suspend sound when the page becomes hidden.
  - Dragging stays 1:1, and drift stops while dragging.
  - Off on touch, under reduced motion and under Pause motion.
- **Rendering on demand.** The scene draws frames only while something changes, and pauses when hidden or off-screen (as v0.3). `WebGLRenderer` is used; WebGPU is not assumed.
- **Companion (VIS-C5, 14 December 2026).** The astronaut may appear inside the observatory as a restrained companion that recedes when the visitor interacts. Its assets load only after Enter, and outside the observatory it is pre-rendered images only. It is drawn outside the scene canvas unless specification Q-T decides otherwise (Q-T was decided on 15 December 2026 by VIS-C9; see D27). No shell support is scheduled (Q-U), and no dependency is added.
- **Spatial transitions (VIS-C6, 14 December 2026).** Selected transitions beyond the homepage use native scrolling, at most two animated layers, and the GSAP scope below for page transitions. No canvas or 3D asset is used outside the observatory.
- **Camera easing.** It runs in the scene's frame loop. GSAP is limited to the hero intro, the pull-back and page transitions. This extends v0.3 section 8, which names only the hero intro and page transitions (section 9.6).
- **Honest loading.** Progress is computed from a build-time list of asset byte sizes. No invented percentages. The mechanism was approved on 14 December 2026 (VIS-C3); its timing thresholds remain provisional.
- **Sound (M7).** Web Audio, created only after explicit consent, with a persistent toggle wherever sound can play.
  - It plays inside the observatory. Whether it plays anywhere else is open (specification Q-C).
  - Off on every new visit, and never stored.
  - Stopped when the page is hidden or the experience is left.
  - Recordings and sonifications presented as content play only from their own control and have a text alternative.
- **Scrolling.** Native scrolling only; no smooth-scrolling library.

### 9.2 Milestones M6 and M7 (amends v0.3 section 11; boundaries unchanged)

| Milestone | Added scope | Estimate (part-time, not a commitment) |
| --- | --- | --- |
| VIS-D16 spike (before M6, development-only) | Measures camera drift, honest byte-based loading and idle rendering on real GPUs. No production route, dependency or data. Results documented. | 3–5 days |
| M6 | Classification migration (including the `visual_class` rename), DTOs and seed bundle version 2, after the final schema and migration plan are reviewed (section 9.3); reviewed classification of existing records and their posters, in the specified deployment order; removal of the frontend's hard-coded class; portal with scene-derived poster and silent Enter; full-bleed observatory with URL state and focus return; honest loader; render on demand; camera drift; key legend; HTML annotations and index; device matrix | About 5–7 weeks (was 3–4) |
| M7 | Sound: audio schema after its migration plan is reviewed, consent flow, Web Audio, toggle, visibility handling, credits and tests (zero audio requests and no audio context before consent; silent after reload), plus a licensing review of each sound. Also two-layer homepage parallax and choreography on native scrolling. | About 4–6 weeks (was 2–3) |

The estimates were accepted by the owner on 12 December 2026 (O6) as rough planning figures, not commitments or deadlines. Milestone boundaries and dependencies are unchanged.

**M6 acceptance wording superseded (v0.3 section 11, M6 card):** "black-hole scene labeled 'stylized visualization'" is replaced by:
- the black-hole scene's class is assigned only after its construction, inputs, assumptions and scientific basis are documented;
- it is `SCIENTIFIC_VISUALIZATION` only if genuinely derived from stated models and parameters, otherwise `ILLUSTRATIVE_VISUALIZATION` (O4);
- the scene caption may still say "stylized".

The F3.6 acceptance wording "illustrative visualization" matches the approved class `ILLUSTRATIVE_VISUALIZATION` (O4).

**What drives the increase:**
- **M6:** the portal and full-bleed shell, the classification migration and the annotation index.
- **M7:** mainly audio implementation and testing (about 1.5–2 weeks). The original estimate also understated the full homepage choreography and pull-back.

### 9.3 Classification and media data model (approved 12 December 2026, O1 to O5 and O7 to O9; no migration written)

The model is approved. **The final schema and migration plan are reviewed before any migration is written.** Detail is in the specification, section 11.

**Classes:**
- **Vocabulary:** four visual classes, in order of how directly a visual is grounded in observation and data: `OBSERVATION`, `SCIENTIFIC_VISUALIZATION`, `ILLUSTRATIVE_VISUALIZATION`, `ARTIST_IMPRESSION`.
  - A composite cannot claim a class more observational than its least observational component.
  - "Hypothetical" is a qualifier, not a class. How it is stored is decided in the migration plan.
- **Media files (O7):** a new M6 Flyway migration renames `media_asset.image_class` to `visual_class` and adds `ILLUSTRATIVE_VISUALIZATION`. Existing values are kept.
  - The V1 migration is never edited.
  - `ck_media_image_class` is dropped before the rename, because MySQL will not rename a column that a check constraint uses. A replacement check follows: `IMAGE`, `VIDEO` and `MODEL_3D` rows carry a class (interim: `IMAGE` only, if classless video or 3D rows exist; see "Existing records").
  - The tests that assert the V1 schema are updated in the same commit as the migration. Any M5 code that maps `image_class` (card F5.6) is updated in the same change.
  - This resolves Visitor Plan U10 for video.
- **Scenes:** `experience.scene_class` and `experience.scene_caption` describe the scene itself.
  - A published experience must have both.
  - **Poster (O8):** every experience presented through the portal has exactly one poster: an `experience_media` link with role `POSTER` to an `IMAGE` rendered from the scene, with the scene's class, alt text, credit and licence. A functional unique index for "at most one" is proposed. Class equality spans two tables, so the validator checks it before writing and the API withholds a poster that fails it, never substituting another image.
  - The F3.6 neutral sphere is `ILLUSTRATIVE_VISUALIZATION`. The black-hole scene is classed only after its basis is documented.

**Audio (M7 migration):**
- A new `AUDIO` media type, with a required `audio_kind` (`RECORDING`, `SONIFICATION`, `COMPOSED`) and an optional `duration_ms`. It never has a visual class.
- The visible credit is built from the audio kind, `creator`, `license` and the source. A recording names its instrument and mission, a sonification its dataset, and composed sound is credited as "sound design". `caption` is a description, not the credit.
- Provenance uses the `source_url` and `retrieved_at` columns that M5 adds. Where the instrument, mission, dataset and the text alternative for content audio are stored is decided in the M7 migration plan.

**Seed and API:**
- Experience bundle format version 2 requires `sceneClass`, `sceneCaption` and, for portal experiences, a poster. Classes are never defaulted. Version 1 is rejected once a scene class is required.
- **Validation is split.** Automated validation covers presence, vocabulary, the poster rules, media type and class rules, and the scene class against linked media files. Human review, recorded with the bundle's approval, covers the composite rule for procedural components and the truth of each class and caption. The validator never claims to have checked procedural components.
- DTO changes are additive. The new fields are nullable only to survive the deployment order below.

**Existing records (O9):**
- Existing published experiences, their posters, and existing `VIDEO` and `MODEL_3D` rows are classified only through a separate, reviewed process. It is neither Flyway nor the bundle loader, which never updates a row. The process:
  - reads a reviewed, version-controlled file;
  - runs as a dry run by default;
  - only fills NULL values, and aborts on any conflicting value;
  - writes only classification fields and poster links;
  - runs in one transaction.
- **Deployment order, per environment:**
  1. audit;
  2. schema migration with interim checks, and the backend with nullable fields;
  3. reviewed classification;
  4. re-audit;
  5. constraint migration;
  6. only then the M6 frontend.

  No existing published experience reaches a missing-class state.
- `VIDEO` or `MODEL_3D` rows created before M6 (for example by M5) are classless under V1 and follow the same path.

**Conditions (O1, O5):**
- Flyway carries the schema only. Classification values arrive only through the reviewed bundle, the reviewed media path and the reviewed process for existing records.
- Every target database is audited before the migration is applied; an empty seed folder proves nothing about a database.
- If the audit finds published experiences, or visual media without a class, the matching final check constraint waits for a later migration, applied after those records are classified through review.
- No existing published record is overwritten, deleted or silently reclassified.
- No audio or substantial media in Git.
- No audio request or audio context before consent.

**v0.3 wording superseded:**
- the image-kind list in the v0.3 section 19 review checklist ("observation, scientific visualization, artist impression, hypothetical simulation");
- card F5.6 in v0.3 section 20.

In both places the reviewer now chooses one of the four classes above, adding the "Hypothetical" qualifier where it applies. "Hypothetical simulation" is no longer a class.

**Release 2 compatibility (O5 condition 8):**
- ML source images, folded views, masks and overlays are images and must carry a visual class. The separate "Model prediction" label still marks model output.
- `TELEMETRY_SERIES` fits no media type today, and M12 adds a non-visual type with its own forward migration.
- Neither blocks Release 2. Both are M12 decisions.

### 9.4 Asset hosting

Large textures, models and audio are never stored in Git.
- Before substantial production assets are integrated, an asset-hosting decision is needed. The plan remains M8's S3 and CloudFront unless an earlier decision is formally approved (Visitor Plan U9).
- M6 scenes should be procedural where possible.
- M7 builds and tests sound with mocked audio and local, git-ignored files. Production audio ships with the approved hosting.

### 9.5 L4 Journey (K7)

Continuous travel between celestial destinations is a long-term ambition, **not** part of M6, M7 or Release 1. M10's JPL integration and an orbit visualization do not authorize it. The sequence is:

1. complete Release 1;
2. complete the relevant Release 2 orbital-data integration;
3. research and approve the authoritative orbital data model;
4. establish provenance, epoch, time standard and uncertainty handling;
5. propose a Blueprint amendment for L4;
6. obtain approval before implementation.

### 9.6 Further v0.3 passages superseded (final review pass, 12 December 2026)

Blueprint v0.3 is not edited. These passages are superseded here:

| v0.3 passage | Superseded by |
| --- | --- |
| Section 2, gap G3: image types "observation, visualization, artist impression, simulation", resolved as "add `image_kind` enum to `media_asset`" | Four visual classes (section 9.3). "Simulation" is not a class; "Hypothetical" is a qualifier. The column is `image_class` in V1 and `visual_class` from M6 |
| Section 4, media and 3D asset delivery: "Models are Draco/Meshopt-compressed GLB" | Draco, Meshopt or KTX2 only where measured asset sizes justify their decoder cost (specification §12; performance doc). The size target for mobile stays a target to measure |
| Section 6, ER diagram: `MEDIA_ASSET` field `enum image_kind` | `image_class` in V1; `visual_class` from the M6 migration, with the four values |
| Section 8, 3D experience architecture: "GSAP is limited to the hero intro and page transitions" | GSAP is limited to the hero intro, the pull-back and page transitions (section 9.1). Reduced motion still switches it off |
| Section 8, error and fallback table, WebGL row: "Static image or poster with the same caption and image-kind label" (added 15 December 2026) | The visual-class mark with its written label (section 9.3) |
| Section 11, card F3.5 acceptance: "image carries an image-kind label" (added 15 December 2026) | The image carries its visual-class mark and written label (section 9.3) |
| Section 11, M4 card: the content curation checklist's "image kind" (added 15 December 2026) | The visual class, with the "Hypothetical" qualifier where it applies (section 9.3) |
| Section 11, content track C acceptance: "image kind" (added 15 December 2026) | The visual class, as for M4 |
