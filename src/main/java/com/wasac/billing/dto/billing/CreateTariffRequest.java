package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.MeterType;
import com.wasac.billing.enums.TariffType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateTariffRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull MeterType meterType,
        @NotNull TariffType tariffType,
        @NotNull LocalDate effectiveFrom,
        BigDecimal flatRate,
        @NotNull @DecimalMin("0") BigDecimal fixedCharge,
        @NotNull @DecimalMin("0") BigDecimal vatRate,
        @NotNull @DecimalMin("0") BigDecimal penaltyRate,
        @NotNull @PositiveOrZero Integer penaltyGraceDays,
        List<@Valid TariffTierRequest> tiers
) {}
