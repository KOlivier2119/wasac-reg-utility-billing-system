package com.wasac.billing.exception;

/** Thrown when an OTP is invalid, expired, or already used. */
public class InvalidOtpException extends RuntimeException {

    public InvalidOtpException(String message) {
        super(message);
    }
}
