package com.wasac.billing.dto.billing;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CaptureReadingRequest(
        @NotNull Long meterId,
        @NotNull @DecimalMin("0") BigDecimal currentReading,
        @NotNull LocalDate readingDate
) {}
