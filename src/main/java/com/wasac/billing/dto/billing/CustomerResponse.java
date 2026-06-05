package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.EntityStatus;

public record CustomerResponse(
        Long id,
        String fullNames,
        String nationalId,
        String email,
        String phoneNumber,
        String address,
        EntityStatus status,
        Long userId
) {}
