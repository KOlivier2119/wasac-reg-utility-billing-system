package com.wasac.billing.exception;

public class BillNotApprovableException extends RuntimeException {

    public BillNotApprovableException(String message) {
        super(message);
    }
}
