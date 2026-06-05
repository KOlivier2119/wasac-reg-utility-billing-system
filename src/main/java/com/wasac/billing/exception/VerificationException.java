package com.wasac.billing.exception;

/** Thrown when an email-verification token is missing, expired, or already used. */
public class VerificationException extends RuntimeException {
    public VerificationException(String message) {
        super(message);
    }
}
