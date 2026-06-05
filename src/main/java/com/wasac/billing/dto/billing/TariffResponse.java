package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.MeterType;
import com.wasac.billing.enums.TariffType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TariffResponse(
        Long id,
        String name,
        MeterType meterType,
        TariffType tariffType,
        int version,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        BigDecimal flatRate,
        BigDecimal fixedCharge,
        BigDecimal vatRate,
        BigDecimal penaltyRate,
        int penaltyGraceDays,
        List<TariffTierResponse> tiers
) {}
