package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.enums.MeterType;
import java.time.LocalDate;

public record MeterResponse(
        Long id,
        String meterNumber,
        MeterType meterType,
        LocalDate installationDate,
        EntityStatus status,
        Long customerId
) {}
