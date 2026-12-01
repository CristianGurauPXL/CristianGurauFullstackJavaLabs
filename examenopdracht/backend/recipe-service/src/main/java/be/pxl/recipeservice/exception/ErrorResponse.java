package be.pxl.recipeservice.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/**
 * The error object every endpoint returns: a fixed code for the frontend, a readable message,
 * and per field what is wrong when validation fails. Never a stack trace.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String code,
        String message,
        int status,
        String path,
        Instant timestamp,
        List<FieldError> details) {

    public record FieldError(String field, String message) {
    }
}
