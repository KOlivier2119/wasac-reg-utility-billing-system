package com.wasac.billing.dto.billing;

import com.wasac.billing.enums.NotificationType;
import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long customerId,
        Long billId,
        String message,
        NotificationType notificationType,
        LocalDateTime createdAt
) {}
