package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.EntityStatus;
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

public record CreateCustomerRequest(
        @NotBlank
        @Size(min = 2, max = 200, message = "Full names must be between 2 and 200 characters")
        @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
                String fullNames,
        @NotBlank @Pattern(regexp = NATIONAL_ID_REGEX, message = NATIONAL_ID_MESSAGE) String nationalId,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = RW_PHONE_REGEX, message = RW_PHONE_MESSAGE) String phoneNumber,
        @NotBlank @Size(min = 5, max = 500, message = "Address must be between 5 and 500 characters") String address,
        EntityStatus status,
        Long userId
) {}
