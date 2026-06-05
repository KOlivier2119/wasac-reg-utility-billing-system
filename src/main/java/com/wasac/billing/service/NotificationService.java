package com.wasac.billing.service;

import com.wasac.billing.dto.billing.NotificationResponse;
import com.wasac.billing.entity.Notification;
import com.wasac.billing.repository.NotificationRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public List<NotificationResponse> findAll() {
        return notificationRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<NotificationResponse> findByCustomer(Long customerId) {
        return notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::toResponse).toList();
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getCustomer().getId(),
                notification.getBill() != null ? notification.getBill().getId() : null,
                notification.getMessage(),
                notification.getNotificationType(),
                notification.getCreatedAt());
    }
}
