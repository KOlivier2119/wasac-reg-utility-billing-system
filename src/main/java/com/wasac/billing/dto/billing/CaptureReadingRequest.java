package com.wasac.billing.dto.billing;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CaptureReadingRequest(
        @NotNull @Positive Long meterId,
        @NotNull @DecimalMin("0") BigDecimal currentReading,
        @NotNull LocalDate readingDate
) {}
