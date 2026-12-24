package com.orderflow.messaging;

import com.orderflow.event.PaymentFailedEvent;
import com.orderflow.event.PaymentSuccessEvent;
import com.orderflow.service.StockService;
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
    private final StockService stockService;

    @KafkaListener(topics = "payment-success", groupId = "inventory-service")
    public void onPaymentSuccess(String message) throws Exception {
        PaymentSuccessEvent event = objectMapper.readValue(message, PaymentSuccessEvent.class);
        log.info("Received PaymentSuccess for order {}, confirming stock", event.getOrderId());
        stockService.confirm(event.getOrderId());
    }

    @KafkaListener(topics = "payment-failed", groupId = "inventory-service")
    public void onPaymentFailed(String message) throws Exception {
        PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
        log.info("Received PaymentFailed for order {}, releasing stock", event.getOrderId());
        stockService.release(event.getOrderId());
    }
}
