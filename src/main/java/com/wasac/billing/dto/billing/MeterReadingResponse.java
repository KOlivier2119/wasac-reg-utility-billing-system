package com.wasac.billing.dto.billing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MeterReadingResponse(
        Long id,
        Long meterId,
        BigDecimal previousReading,
        BigDecimal currentReading,
        LocalDate readingDate,
        int billingMonth,
        int billingYear
) {}
