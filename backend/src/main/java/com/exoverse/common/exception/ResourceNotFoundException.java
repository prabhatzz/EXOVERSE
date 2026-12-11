package com.exoverse.common.exception;

import java.net.URI;

/**
 * Base of every "no published resource with this identifier" failure. It carries what the global
 * handler needs to build the 404 problem response, so the handler never has to know a feature
 * module's exception class.
 */
public abstract class ResourceNotFoundException extends RuntimeException {

    private final URI problemType;
    private final String problemTitle;
    private final String code;

    protected ResourceNotFoundException(String message, URI problemType, String problemTitle, String code) {
        super(message);
        this.problemType = problemType;
        this.problemTitle = problemTitle;
        this.code = code;
    }

    public URI getProblemType() {
        return problemType;
    }

    public String getProblemTitle() {
        return problemTitle;
    }

    /** The machine-readable {@code code} property of the problem response. */
    public String getCode() {
        return code;
    }
}
