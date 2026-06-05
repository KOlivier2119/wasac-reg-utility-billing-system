package com.wasac.billing.dto.billing;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TariffTierRequest(
        @NotNull @DecimalMin("0") BigDecimal minUnits,
        BigDecimal maxUnits,
        @NotNull @DecimalMin("0") BigDecimal pricePerUnit
) {}
