package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordPaymentRequest(
        @NotNull Long billId,
        @NotNull @DecimalMin("0.01") BigDecimal amountPaid,
        @NotNull PaymentMethod paymentMethod,
        @NotNull LocalDate paymentDate
) {}
