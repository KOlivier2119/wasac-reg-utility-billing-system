package com.wasac.billing.exception;

public class InsufficientPaymentException extends RuntimeException {

    public InsufficientPaymentException(String message) {
        super(message);
    }
}
