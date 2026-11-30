package com.exoverse.topics.domain;

/**
 * Thrown when a source has no usable stable identity (DOI, arXiv id or canonical URL), or when
 * one it does carry is malformed. A measurement from such a source cannot be hashed, so it
 * cannot be published idempotently.
 */
public class UnidentifiableSourceException extends IllegalArgumentException {

    public UnidentifiableSourceException(String message) {
        super(message);
    }
}
