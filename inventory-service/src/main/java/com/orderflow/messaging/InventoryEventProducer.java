package com.orderflow.messaging;

import com.orderflow.event.StockFailedEvent;
import com.orderflow.event.StockReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventProducer {

    private static final String STOCK_RESERVED_TOPIC = "stock-reserved";
    private static final String STOCK_FAILED_TOPIC = "stock-failed";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishStockReserved(StockReservedEvent event) {
        send(STOCK_RESERVED_TOPIC, event.getOrderId(), event);
    }

    public void publishStockFailed(StockFailedEvent event) {
        send(STOCK_FAILED_TOPIC, event.getOrderId(), event);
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
