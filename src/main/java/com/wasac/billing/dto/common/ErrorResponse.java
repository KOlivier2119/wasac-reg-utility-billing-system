package com.wasac.billing.dto.common;

import java.time.LocalDateTime;
import java.util.Map;

/** Standard error body returned by {@link com.wasac.billing.exception.GlobalExceptionHandler}. */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors
) {
    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, null);
    }
}
