package com.orderflow.order_service.messaging;

import com.orderflow.order_service.event.PaymentFailedEvent;
import com.orderflow.order_service.event.PaymentSuccessEvent;
import com.orderflow.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @KafkaListener(topics = "payment-success", groupId = "order-service")
    public void onPaymentSuccess(String message) throws Exception {
        PaymentSuccessEvent event = objectMapper.readValue(message, PaymentSuccessEvent.class);
        log.info("Received PaymentSuccess for order {}", event.getOrderId());
        orderService.markPaymentSuccess(event.getOrderId());
    }

    @KafkaListener(topics = "payment-failed", groupId = "order-service")
    public void onPaymentFailed(String message) throws Exception {
        PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
        log.info("Received PaymentFailed for order {}: {}", event.getOrderId(), event.getReason());
        orderService.markPaymentFailed(event.getOrderId(), event.getReason());
    }
}
