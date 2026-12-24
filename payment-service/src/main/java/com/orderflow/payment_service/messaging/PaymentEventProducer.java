package com.orderflow.payment_service.messaging;

import com.orderflow.payment_service.event.PaymentFailedEvent;
import com.orderflow.payment_service.event.PaymentSuccessEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventProducer {



    private static final String PAYMENT_SUCCESS_TOPIC = "payment-success";
    private static final String PAYMENT_FAILED_TOPIC = "payment-failed";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishPaymentSuccess(PaymentSuccessEvent event) {
        send(PAYMENT_SUCCESS_TOPIC, event.getOrderId(), event);
    }

    public void publishPaymentFailed(PaymentFailedEvent event) {
        send(PAYMENT_FAILED_TOPIC, event.getOrderId(), event);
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
}
