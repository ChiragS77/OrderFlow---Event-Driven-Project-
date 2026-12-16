package com.orderflow.order_service.messaging;

import com.orderflow.order_service.event.OrderCreatedEvent;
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

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishOrderCreated(OrderCreatedEvent event) {
        String json = objectMapper.writeValueAsString(event);
        kafkaTemplate.send(ORDER_CREATED_TOPIC, String.valueOf(event.getOrderId()), json)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish OrderCreated for order {}",
                                event.getOrderId(), ex);
                    } else {
                        log.info("Published OrderCreated for order {} (partition {}, offset {})",
                                event.getOrderId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
