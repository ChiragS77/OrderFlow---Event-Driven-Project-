package com.orderflow.order_service.service;


import com.orderflow.order_service.client.InventoryClient;
import com.orderflow.order_service.dto.*;
import com.orderflow.order_service.entity.Order;
import com.orderflow.order_service.entity.OrderItem;
import com.orderflow.order_service.entity.OrderStatus;
import com.orderflow.order_service.event.OrderCreatedEvent;
import com.orderflow.order_service.event.OrderItemEvent;
import com.orderflow.order_service.event.PaymentRequestedEvent;
import com.orderflow.order_service.exception.ResourceNotFoundException;
import com.orderflow.order_service.messaging.OrderEventProducer;
import com.orderflow.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final OrderEventProducer orderEventProducer;   // change 1: new field

    public OrderResponse placeOrder(Long userId, OrderRequest request) {
        LocalDateTime now = LocalDateTime.now();

        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            ProductDetails product = inventoryClient.getProduct(itemRequest.getProductId());

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(itemRequest.getQuantity());
            order.addItem(item);

            total = total.add(product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);                              // change 2
        orderEventProducer.publishOrderCreated(toOrderCreatedEvent(saved));     // change 2
        return toResponse(saved);                                               // change 2
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + id));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    // change 3: new method that builds the note
    private OrderCreatedEvent toOrderCreatedEvent(Order order) {
        List<OrderItemEvent> items = order.getItems().stream()
                .map(i -> new OrderItemEvent(i.getProductId(), i.getQuantity()))
                .toList();
        return new OrderCreatedEvent(order.getId(), order.getUserId(), items);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProductId(), i.getProductName(), i.getUnitPrice(), i.getQuantity()))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getFailureReason(),
                order.getCreatedAt(),
                items);
    }


    @Transactional
    public PaymentRequestedEvent markStockReserved(Long orderId) {
        Order order = updateIfStatus(orderId, OrderStatus.PENDING, OrderStatus.STOCK_RESERVED, null);
        if (order == null) {
            return null;
        }
        return new PaymentRequestedEvent(order.getId(), order.getUserId(), order.getTotalAmount());
    }

    @Transactional
    public void markStockFailed(Long orderId, String reason) {
        updateIfStatus(orderId, OrderStatus.PENDING, OrderStatus.FAILED, reason);
    }

    @Transactional
    public void markPaymentSuccess(Long orderId) {
        updateIfStatus(orderId, OrderStatus.STOCK_RESERVED, OrderStatus.CONFIRMED, null);
    }

    @Transactional
    public void markPaymentFailed(Long orderId, String reason) {
        updateIfStatus(orderId, OrderStatus.STOCK_RESERVED, OrderStatus.CANCELLED,
                "Payment failed: " + reason);
    }

    private Order updateIfStatus(Long orderId, OrderStatus expected, OrderStatus newStatus,
                                 String reason) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Order {} not found, ignoring event", orderId);
            return null;
        }
        if (order.getStatus() != expected) {
            log.info("Order {} is {} (expected {}), ignoring event", orderId, order.getStatus(), expected);
            return null;
        }
        order.setStatus(newStatus);
        order.setFailureReason(reason);
        order.setUpdatedAt(LocalDateTime.now());
        return order;
    }
}