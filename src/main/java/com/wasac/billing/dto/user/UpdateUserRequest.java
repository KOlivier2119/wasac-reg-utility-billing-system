package com.wasac.billing.dto.user;

import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        Role role,
        UserStatus status,
        @Size(max = 20) String phoneNumber
) {}
