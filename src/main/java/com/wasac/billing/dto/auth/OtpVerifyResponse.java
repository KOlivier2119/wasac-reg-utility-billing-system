package com.wasac.billing.dto.auth;

import com.wasac.billing.dto.common.AuthResponse;
import com.wasac.billing.dto.common.MessageResponse;

/**
 * Result of OTP verification. For {@code LOGIN}, returns a JWT; for other
 * purposes, returns a message and optional reset token.
 */
public record OtpVerifyResponse(
        String message,
        AuthResponse auth,
        String resetToken
) {
    public static OtpVerifyResponse login(AuthResponse auth) {
        return new OtpVerifyResponse("Login successful", auth, null);
    }

    public static OtpVerifyResponse message(String message) {
        return new OtpVerifyResponse(message, null, null);
    }

    public static OtpVerifyResponse passwordReset(String resetToken) {
        return new OtpVerifyResponse(
                "OTP verified. Use the reset token to set a new password.",
                null,
                resetToken);
    }
}
