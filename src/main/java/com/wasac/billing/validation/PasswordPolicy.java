package com.wasac.billing.validation;

public final class PasswordPolicy {

    private PasswordPolicy() {}

    // OWASP-basic policy:
    // - At least one lowercase letter
    // - At least one uppercase letter
    // - At least one digit
    // - At least one special character
    // - Total length enforced separately via @Size(min=8, max=72)
    public static final String OWASP_BASIC_REGEX =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).+$";

    public static final String MESSAGE =
            "Password must contain at least one uppercase letter, one lowercase letter, "
                    + "one digit, and one special character";
}
