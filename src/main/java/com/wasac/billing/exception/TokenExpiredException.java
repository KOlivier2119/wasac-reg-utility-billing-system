package com.wasac.billing.exception;

/** Thrown when a password-reset or verification token is no longer valid. */
public class TokenExpiredException extends RuntimeException {

    public TokenExpiredException(String message) {
        super(message);
    }
}
