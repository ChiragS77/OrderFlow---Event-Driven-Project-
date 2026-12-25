package com.orderflow.notification_service.messaging;


import com.orderflow.notification_service.event.OrderCreatedEvent;
import com.orderflow.notification_service.event.PaymentFailedEvent;
import com.orderflow.notification_service.event.PaymentSuccessEvent;
import com.orderflow.notification_service.event.StockFailedEvent;
import com.orderflow.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    @KafkaListener(topics = "order-created", groupId = "notification-service")
    public void onOrderCreated(String message) throws Exception {
        OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
        notificationService.rememberOrderOwner(event.getOrderId(), event.getUserId());
    }

    @KafkaListener(topics = "stock-failed", groupId = "notification-service")
    public void onStockFailed(String message) throws Exception {
        StockFailedEvent event = objectMapper.readValue(message, StockFailedEvent.class);
        notificationService.orderFailed(event.getOrderId(), event.getReason());
    }

    @KafkaListener(topics = "payment-success", groupId = "notification-service")
    public void onPaymentSuccess(String message) throws Exception {
        PaymentSuccessEvent event = objectMapper.readValue(message, PaymentSuccessEvent.class);
        notificationService.paymentSucceeded(event.getOrderId());
    }

    @KafkaListener(topics = "payment-failed", groupId = "notification-service")
    public void onPaymentFailed(String message) throws Exception {
        PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
        notificationService.paymentFailed(event.getOrderId(), event.getReason());
    }
}
