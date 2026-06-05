package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.EntityStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 200) String fullNames,
        @NotBlank @Size(max = 50) String nationalId,
        @NotBlank @Email String email,
        @NotBlank @Size(max = 20) String phoneNumber,
        @NotBlank @Size(max = 500) String address,
        EntityStatus status,
        Long userId
) {}
