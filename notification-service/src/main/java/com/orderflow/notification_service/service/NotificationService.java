package com.orderflow.notification_service.service;

import com.orderflow.notification_service.dto.NotificationResponse;
import com.orderflow.notification_service.entity.Notification;
import com.orderflow.notification_service.entity.NotificationType;
import com.orderflow.notification_service.entity.OrderUser;
import com.orderflow.notification_service.repository.NotificationRepository;
import com.orderflow.notification_service.repository.OrderUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final OrderUserRepository orderUserRepository;

    public void rememberOrderOwner(Long orderId, Long userId) {
        orderUserRepository.save(new OrderUser(orderId, userId));
    }

    public void orderFailed(Long orderId, String reason) {
        notify(orderId, NotificationType.ORDER_FAILED,
                "Sorry, your order #" + orderId + " could not be placed: " + reason);
    }

    public void paymentSucceeded(Long orderId) {
        notify(orderId, NotificationType.PAYMENT_SUCCESS,
                "Your order #" + orderId + " is confirmed. Payment received.");
    }

    public void paymentFailed(Long orderId, String reason) {
        notify(orderId, NotificationType.PAYMENT_FAILED,
                "Payment failed for order #" + orderId + " (" + reason
                        + "). Your items have been released.");
    }

    public List<NotificationResponse> getForUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(n -> new NotificationResponse(
                        n.getId(), n.getOrderId(), n.getType(), n.getMessage(), n.getCreatedAt()))
                .toList();
    }

    private void notify(Long orderId, NotificationType type, String message) {
        // Idempotency: never send the same kind of notification twice for one order
        if (notificationRepository.existsByOrderIdAndType(orderId, type)) {
            log.info("Notification {} for order {} already exists, skipping", type, orderId);
            return;
        }

        Long userId = orderUserRepository.findById(orderId)
                .map(OrderUser::getUserId)
                .orElse(null);

        Notification notification = new Notification();
        notification.setOrderId(orderId);
        notification.setUserId(userId);
        notification.setType(type);
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);

        log.info("[NOTIFICATION] to user {}: {}", userId, message);
    }
}
