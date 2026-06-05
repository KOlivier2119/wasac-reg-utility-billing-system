package com.wasac.billing.dto.auth;

import com.wasac.billing.enums.OtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Payload for {@code POST /api/auth/otp/verify}. */
public record OtpVerifyRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        String email,

        @NotBlank(message = "Code is required")
        @Size(min = 4, max = 10, message = "Code must be between 4 and 10 characters")
        String code,

        @NotNull(message = "Purpose is required")
        OtpPurpose purpose
) {}
