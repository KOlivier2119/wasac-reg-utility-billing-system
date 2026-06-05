package com.wasac.billing.dto.billing;

import java.math.BigDecimal;

public record BillLineItemResponse(
        Long id,
        Long meterId,
        String meterNumber,
        BigDecimal consumption,
        BigDecimal lineAmount
) {}
