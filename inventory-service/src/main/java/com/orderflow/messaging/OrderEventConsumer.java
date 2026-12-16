package com.orderflow.messaging;

import com.orderflow.dto.ReserveItem;
import com.orderflow.dto.ReserveRequest;
import com.orderflow.event.OrderCreatedEvent;
import com.orderflow.event.StockFailedEvent;
import com.orderflow.event.StockReservedEvent;
import com.orderflow.exception.InsufficientStockException;
import com.orderflow.exception.ResourceNotFoundException;
import com.orderflow.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;
    private final StockService stockService;
    private final InventoryEventProducer inventoryEventProducer;

    @KafkaListener(topics = "order-created", groupId = "inventory-service")
    public void onOrderCreated(String message) throws Exception {
        OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
        log.info("Received OrderCreated for order {}", event.getOrderId());

        List<ReserveItem> items = event.getItems().stream()
                .map(i -> new ReserveItem(i.getProductId(), i.getQuantity()))
                .toList();
        ReserveRequest request = new ReserveRequest(event.getOrderId(), items);

        try {
            stockService.reserve(request);
            inventoryEventProducer.publishStockReserved(new StockReservedEvent(event.getOrderId()));
        } catch (InsufficientStockException | ResourceNotFoundException e) {
            log.warn("Could not reserve stock for order {}: {}", event.getOrderId(), e.getMessage());
            inventoryEventProducer.publishStockFailed(
                    new StockFailedEvent(event.getOrderId(), e.getMessage()));
        }
    }
}
