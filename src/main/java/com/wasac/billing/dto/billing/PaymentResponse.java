package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        Long billId,
        BigDecimal amountPaid,
        PaymentMethod paymentMethod,
        LocalDate paymentDate
) {}
