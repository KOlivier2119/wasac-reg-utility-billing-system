package com.wasac.billing.dto.billing;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GenerateBillRequest(
        @NotNull Long customerId,
        @NotNull @Min(1) @Max(12) int billingMonth,
        @NotNull @Min(2000) int billingYear
) {}
