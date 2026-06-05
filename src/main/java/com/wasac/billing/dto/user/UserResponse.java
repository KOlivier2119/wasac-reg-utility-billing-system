package com.wasac.billing.dto.user;

import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String nationalId,
        String phoneNumber,
        Role role,
        UserStatus status
) {}
