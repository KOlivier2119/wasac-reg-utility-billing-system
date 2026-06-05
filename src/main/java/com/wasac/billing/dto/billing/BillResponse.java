package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.BillStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BillResponse(
        Long id,
        Long customerId,
        String customerName,
        int billingMonth,
        int billingYear,
        BillStatus status,
        BigDecimal totalAmount,
        BigDecimal amountPaid,
        BigDecimal outstandingBalance,
        LocalDateTime approvedAt,
        List<BillLineItemResponse> lineItems
) {}
