package com.wasac.billing.exception;

/** Thrown when an account is created with a national ID that already exists. */
public class NationalIdAlreadyUsedException extends RuntimeException {
    public NationalIdAlreadyUsedException(String nationalId) {
        super("An account with national ID '" + nationalId + "' already exists");
    }
}
