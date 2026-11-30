package com.exoverse.topics.domain;

/** What kind of number a measurement is. MODEL_PREDICTED is reserved for predicted measurement values and is never used by M3 data. */
public enum ValueKind {
    MEASURED,
    DERIVED,
    ESTIMATED,
    THEORETICAL,
    MODEL_PREDICTED
}
