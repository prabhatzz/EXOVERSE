package com.exoverse.topics.domain;

/** Whether a record is visible on the site; only VERIFIED measurements may be PUBLISHED (v0.3 section 23). */
public enum PublicationStatus {
    DRAFT,
    PUBLISHED,
    RETIRED
}
