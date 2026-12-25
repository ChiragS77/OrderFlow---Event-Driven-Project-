package com.orderflow.order_service.messaging;

import com.orderflow.order_service.event.OrderCreatedEvent;
import com.orderflow.order_service.event.PaymentFailedEvent;
import com.orderflow.order_service.event.PaymentRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventProducer {

    private static final String ORDER_CREATED_TOPIC = "order-created";
    private static final String PAYMENT_REQUESTED_TOPIC = "payment-requested";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishOrderCreated(OrderCreatedEvent event) {
        send(ORDER_CREATED_TOPIC, event.getOrderId(), event);
    }

    public void publishPaymentRequested(PaymentRequestedEvent event) {
        send(PAYMENT_REQUESTED_TOPIC, event.getOrderId(), event);
    }

    private void send(String topic, Long orderId, Object event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, String.valueOf(orderId), json)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish to {} for order {}", topic, orderId, ex);
                        } else {
                            log.info("Published to {} for order {}", topic, orderId);
                        }
                    });
        } catch (Exception e) {
            throw new IllegalStateException("Could not publish event to " + topic, e);
        }
    }

    public void publishPaymentFailed(PaymentFailedEvent event) {
        send("payment-failed", Long.valueOf(String.valueOf(event.getOrderId())), event);
    }

}