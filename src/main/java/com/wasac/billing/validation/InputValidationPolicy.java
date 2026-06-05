package com.wasac.billing.validation;

public final class InputValidationPolicy {
    private InputValidationPolicy() {}

    public static final String RW_PHONE_REGEX = "^\\+250\\d{9}$";
    public static final String RW_PHONE_MESSAGE =
            "Phone number must be in format +250788457394 (exactly +250 followed by 9 digits)";

    public static final String NAME_REGEX = "^[A-Za-z][A-Za-z'\\- ]*$";
    public static final String NAME_MESSAGE =
            "Name must start with a letter and contain only letters, spaces, apostrophes, or hyphens";

    public static final String NATIONAL_ID_REGEX = "^\\d{16}$";
    public static final String NATIONAL_ID_MESSAGE = "National ID must be exactly 16 digits";
}
