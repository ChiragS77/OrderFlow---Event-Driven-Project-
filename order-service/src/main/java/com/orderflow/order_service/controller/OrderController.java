package com.orderflow.order_service.controller;


import com.orderflow.order_service.dto.OrderRequest;
import com.orderflow.order_service.dto.OrderResponse;
import com.orderflow.order_service.exception.ResourceNotFoundException;
import com.orderflow.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@RequestHeader("X-User-Id") Long userId,
                                    @Valid @RequestBody OrderRequest request) {
        return orderService.placeOrder(userId, request);
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id,
                                 @RequestHeader("X-User-Id") Long userId,
                                 @RequestHeader("X-User-Role") String role) {
        OrderResponse order = orderService.getById(id);

        boolean isAdmin = "ADMIN".equals(role);
        if (!isAdmin && !userId.equals(order.getUserId())) {
            // 404, not 403, so we don't reveal that the order exists
            throw new ResourceNotFoundException("Order not found: " + id);
        }
        return order;
    }

    @GetMapping
    public List<OrderResponse> getMyOrders(@RequestHeader("X-User-Id") Long userId) {
        return orderService.getByUser(userId);
    }
}