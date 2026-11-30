package com.exoverse.topics.domain;

/**
 * Whether a stored number is an exact reported value or a limit (v0.3 section 23).
 * NASA's {@code *lim} columns map onto this: an upper limit such as "&lt;0.085" is UPPER.
 */
public enum LimitFlag {
    NONE,
    UPPER,
    LOWER
}
