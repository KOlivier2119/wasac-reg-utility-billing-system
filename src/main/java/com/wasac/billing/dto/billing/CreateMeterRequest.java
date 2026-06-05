package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.enums.MeterType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateMeterRequest(
        @NotBlank @Size(max = 50) String meterNumber,
        @NotNull MeterType meterType,
        @NotNull LocalDate installationDate,
        EntityStatus status,
        @NotNull @Positive Long customerId
) {}
