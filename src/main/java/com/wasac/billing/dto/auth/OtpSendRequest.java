package com.wasac.billing.dto.auth;

import com.wasac.billing.enums.OtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Payload for {@code POST /api/auth/otp/send}. */
public record OtpSendRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        String email,

        @NotNull(message = "Purpose is required")
        OtpPurpose purpose
) {}
