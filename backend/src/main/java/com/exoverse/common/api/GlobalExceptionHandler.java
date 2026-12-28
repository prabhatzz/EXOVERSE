package com.exoverse.common.api;

import com.exoverse.common.exception.InvalidRequestParameterException;
import com.exoverse.common.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final URI VALIDATION_ERROR_TYPE = URI.create("urn:exoverse:error:validation-failed");
    private static final URI INTERNAL_ERROR_TYPE = URI.create("urn:exoverse:error:internal-error");

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<FieldValidationError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldValidationError(
                        error.getField(),
                        error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value"))
                .toList();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(headers).body(validationProblem("fields", errors));
    }

    /** Constraint annotations on controller parameters, such as the {@code @Pattern} on a path variable. */
    @Override
    protected @Nullable ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<FieldValidationError> errors = ex.getParameterValidationResults().stream()
                .flatMap(result -> {
                    String field = result.getMethodParameter().getParameterName() != null
                            ? result.getMethodParameter().getParameterName()
                            : "parameter";
                    return result.getResolvableErrors().stream()
                            .map(error -> new FieldValidationError(field,
                                    error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value"));
                })
                .toList();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(headers).body(validationProblem("parameters", errors));
    }

    /** A parameter whose text cannot become its type, such as {@code page=abc}. The value is never echoed back. */
    @Override
    protected @Nullable ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        String field = ex.getPropertyName() != null ? ex.getPropertyName() : "parameter";
        Class<?> type = ex.getRequiredType();
        boolean wholeNumber = type != null
                && (ClassUtils.resolvePrimitiveIfNecessary(type) == Integer.class
                || ClassUtils.resolvePrimitiveIfNecessary(type) == Long.class);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(headers).body(validationProblem("parameters",
                List.of(new FieldValidationError(field, wholeNumber ? "must be a whole number" : "has an invalid value"))));
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(headers).body(validationProblem("parameters",
                List.of(new FieldValidationError(ex.getParameterName(), "is required"))));
    }

    /** Every feature's "not found" exception extends {@link ResourceNotFoundException}, which supplies the problem fields. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setType(ex.getProblemType());
        problem.setTitle(ex.getProblemTitle());
        problem.setProperty("code", ex.getCode());
        return problem;
    }

    /** A well-formed parameter that names nothing that exists: the same 400 as a malformed one. */
    @ExceptionHandler(InvalidRequestParameterException.class)
    public ProblemDetail handleInvalidRequestParameter(InvalidRequestParameterException ex) {
        return validationProblem("parameters", List.of(new FieldValidationError(ex.getField(), ex.getMessage())));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<FieldValidationError> errors = ex.getConstraintViolations().stream()
                .map(violation -> new FieldValidationError(
                        violation.getPropertyPath().toString(),
                        violation.getMessage()))
                .toList();

        return validationProblem("parameters", errors);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception while processing request", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.");
        problem.setType(INTERNAL_ERROR_TYPE);
        problem.setTitle("Internal Server Error");
        return problem;
    }

    /** The one body of every 400: {@code what} is "fields" (a request body) or "parameters". */
    private static ProblemDetail validationProblem(String what, List<FieldValidationError> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more request " + what + " failed validation.");
        problem.setType(VALIDATION_ERROR_TYPE);
        problem.setTitle("Validation Failed");
        problem.setProperty("errors", errors);
        return problem;
    }

    public record FieldValidationError(String field, String message) {
    }
}
