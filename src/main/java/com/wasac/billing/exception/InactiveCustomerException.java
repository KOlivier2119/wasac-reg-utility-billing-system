package com.wasac.billing.exception;

public class InactiveCustomerException extends RuntimeException {

    public InactiveCustomerException(String message) {
        super(message);
    }
}
