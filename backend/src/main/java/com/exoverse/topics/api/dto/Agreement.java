package com.exoverse.topics.api.dto;

/**
 * Whether several measurements of one property agree (v0.3 section 23). In M3 the only value is
 * SINGLE, for exactly one current published measurement. For more than one, the API reports no
 * agreement (null) until M5 implements the comparison and adds its classifications.
 */
public enum Agreement {
    SINGLE
}
