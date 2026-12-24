package com.orderflow.payment_service.messaging;

import com.orderflow.payment_service.event.PaymentRequestedEvent;
import com.orderflow.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;
    private final PaymentService paymentService;

    @KafkaListener(topics = "payment-requested", groupId = "payment-service")
    public void onPaymentRequested(String message) throws Exception {
        PaymentRequestedEvent event = objectMapper.readValue(message, PaymentRequestedEvent.class);
        log.info("Received PaymentRequested for order {}", event.getOrderId());
        paymentService.createPayment(event);
    }
}
