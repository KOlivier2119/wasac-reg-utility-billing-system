package com.wasac.billing.dto.billing;

import java.math.BigDecimal;

public record TariffTierResponse(
        Long id,
        BigDecimal minUnits,
        BigDecimal maxUnits,
        BigDecimal pricePerUnit
) {}
