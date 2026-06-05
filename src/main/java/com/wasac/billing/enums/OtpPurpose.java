package com.wasac.billing.enums;

/** Reason an OTP was issued; used to scope verification and rate limits. */
public enum OtpPurpose {
    LOGIN,
    PASSWORD_RESET,
    EMAIL_VERIFICATION
}
