package com.wasac.billing.dto.billing;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record GenerateBillRequest(
        @NotNull @Positive Long customerId,
        @NotNull @Min(1) @Max(12) int billingMonth,
        @NotNull @Min(2000) int billingYear
) {}
