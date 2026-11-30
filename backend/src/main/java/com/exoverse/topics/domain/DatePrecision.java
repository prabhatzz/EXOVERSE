package com.exoverse.topics.domain;

/** How much of a stored publication date is real: YEAR stores January 1, MONTH stores the first of the month. */
public enum DatePrecision {
    YEAR,
    MONTH,
    DAY
}
