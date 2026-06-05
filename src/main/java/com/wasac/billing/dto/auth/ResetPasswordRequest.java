package com.wasac.billing.dto.auth;

import static com.wasac.billing.validation.PasswordPolicy.MESSAGE;
import static com.wasac.billing.validation.PasswordPolicy.OWASP_BASIC_REGEX;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Payload for {@code POST /api/auth/reset-password}. */
public record ResetPasswordRequest(

        @NotBlank(message = "Token is required")
        String token,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Pattern(regexp = OWASP_BASIC_REGEX, message = MESSAGE)
        String newPassword
) {}
