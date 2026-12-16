package com.orderflow.order_service.event;

import com.orderflow.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventConsumer {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @KafkaListener(topics = "stock-reserved", groupId = "order-service")
    public void onStockReserved(String message) throws Exception {
        StockReservedEvent event = objectMapper.readValue(message, StockReservedEvent.class);
        log.info("Received StockReserved for order {}", event.getOrderId());
        orderService.markStockReserved(event.getOrderId());
    }

    @KafkaListener(topics = "stock-failed", groupId = "order-service")
    public void onStockFailed(String message) throws Exception {
        StockFailedEvent event = objectMapper.readValue(message, StockFailedEvent.class);
        log.info("Received StockFailed for order {}: {}", event.getOrderId(), event.getReason());
        orderService.markStockFailed(event.getOrderId(), event.getReason());
    }
}
