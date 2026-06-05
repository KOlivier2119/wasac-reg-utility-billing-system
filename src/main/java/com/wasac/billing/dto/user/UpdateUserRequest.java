package com.wasac.billing.dto.user;

import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import static com.wasac.billing.validation.InputValidationPolicy.RW_PHONE_MESSAGE;
import static com.wasac.billing.validation.InputValidationPolicy.RW_PHONE_REGEX;

import jakarta.validation.constraints.Pattern;

public record UpdateUserRequest(
        Role role,
        UserStatus status,
        @Pattern(regexp = RW_PHONE_REGEX, message = RW_PHONE_MESSAGE) String phoneNumber
) {}
