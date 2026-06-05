package com.wasac.billing.dto.common;

import com.wasac.billing.enums.Role;

/** Returned from login and OTP verify (LOGIN purpose) on success. */
public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        String email,
        Role role
) {}
