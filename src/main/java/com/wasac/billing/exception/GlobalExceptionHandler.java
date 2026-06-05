package com.wasac.billing.exception;

import com.wasac.billing.dto.common.ErrorResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.exc.InvalidFormatException;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates exceptions into consistent JSON {@link ErrorResponse} bodies. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "Validation failed",
                fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJson(HttpMessageNotReadableException ex) {
        String message = "Request body is invalid. Please check JSON syntax and value types.";
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        Throwable cause = ex.getMostSpecificCause();
        if (cause instanceof InvalidFormatException ife) {
            String field = "requestBody";
            if (!ife.getPath().isEmpty()) {
                String rawField = ife.getPath().get(ife.getPath().size() - 1).getDescription();
                field = normalizePathField(rawField);
            }
            String expected = ife.getTargetType() != null ? ife.getTargetType().getSimpleName() : "valid type";
            fieldErrors.put(field, "Invalid value type. Expected " + expected + ".");
            message = "One or more fields have invalid types.";
        }

        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                message,
                fieldErrors.isEmpty() ? null : fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler({EmailAlreadyUsedException.class, NationalIdAlreadyUsedException.class})
    public ResponseEntity<ErrorResponse> handleAccountConflict(RuntimeException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({
            DuplicateCustomerException.class,
            DuplicateMeterException.class,
            DuplicateReadingException.class
    })
    public ResponseEntity<ErrorResponse> handleDuplicate(RuntimeException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({
            InactiveCustomerException.class,
            InactiveMeterException.class,
            InvalidReadingException.class,
            BillNotApprovableException.class,
            InsufficientPaymentException.class
    })
    public ResponseEntity<ErrorResponse> handleBusinessRule(RuntimeException ex) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(VerificationException.class)
    public ResponseEntity<ErrorResponse> handleVerification(VerificationException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(InvalidOtpException.class)
    public ResponseEntity<ErrorResponse> handleInvalidOtp(InvalidOtpException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(TokenExpiredException.class)
    public ResponseEntity<ErrorResponse> handleTokenExpired(TokenExpiredException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentials(Exception ex) {
        return build(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabled(DisabledException ex) {
        return build(HttpStatus.FORBIDDEN, "Account is inactive or not verified. Please contact support.");
    }

    @ExceptionHandler({MailException.class, MailAuthenticationException.class})
    public ResponseEntity<ErrorResponse> handleMail(MailException ex) {
        log.error("Mail delivery failed", ex);
        return build(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Failed to send email. Set MAIL_USERNAME and MAIL_PASSWORD for SMTP, "
                        + "or use app.mail.mode=console (or auto without MAIL_PASSWORD) for local development.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), status.getReasonPhrase(), message));
    }

    private String normalizePathField(String rawField) {
        if (rawField == null || rawField.isBlank()) {
            return "requestBody";
        }
        String normalized = rawField.replace("\"", "");
        int start = normalized.indexOf('[');
        int end = normalized.indexOf(']');
        if (start >= 0 && end > start) {
            return normalized.substring(start + 1, end);
        }
        return normalized;
    }
}
