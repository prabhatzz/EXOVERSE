package com.exoverse.topics.domain;

/** How strongly a claim is supported (SRS v2 FR-04, Blueprint v0.4 section 3.2). Not the same as research status or value kind. */
public enum EvidenceLabel {
    OBSERVED,
    ESTABLISHED,
    THEORETICAL,
    HYPOTHESIS,
    SPECULATIVE
}
