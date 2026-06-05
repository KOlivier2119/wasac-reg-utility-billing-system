package com.wasac.billing.dto.auth;

import static com.wasac.billing.validation.PasswordPolicy.MESSAGE;
import static com.wasac.billing.validation.PasswordPolicy.OWASP_BASIC_REGEX;
import static com.wasac.billing.validation.InputValidationPolicy.NAME_MESSAGE;
import static com.wasac.billing.validation.InputValidationPolicy.NAME_REGEX;
import static com.wasac.billing.validation.InputValidationPolicy.NATIONAL_ID_MESSAGE;
import static com.wasac.billing.validation.InputValidationPolicy.NATIONAL_ID_REGEX;
import static com.wasac.billing.validation.InputValidationPolicy.RW_PHONE_MESSAGE;
import static com.wasac.billing.validation.InputValidationPolicy.RW_PHONE_REGEX;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Payload for {@code POST /api/auth/register}. */
public record RegisterRequest(

        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
        @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
        @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "National ID is required")
        @Pattern(regexp = NATIONAL_ID_REGEX, message = NATIONAL_ID_MESSAGE)
        String nationalId,

        @Pattern(regexp = RW_PHONE_REGEX, message = RW_PHONE_MESSAGE)
        String phoneNumber,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Pattern(regexp = OWASP_BASIC_REGEX, message = MESSAGE)
        String password
) {}
