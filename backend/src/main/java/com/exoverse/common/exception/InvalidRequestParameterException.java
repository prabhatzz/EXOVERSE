package com.exoverse.common.exception;

/**
 * A request parameter is well formed but does not name anything that exists, which only the service
 * can tell (for example a collection slug that no collection has). The global handler answers it with
 * the same 400 validation problem as a malformed parameter (Blueprint v0.3 section 7: "category and
 * evidence must be known codes (else 400)"), so the handler never has to know a feature module.
 */
public class InvalidRequestParameterException extends RuntimeException {

    private final String field;

    public InvalidRequestParameterException(String field, String message) {
        super(message);
        this.field = field;
    }

    /** The request parameter's name, reported as the error's {@code field}. */
    public String getField() {
        return field;
    }
}
