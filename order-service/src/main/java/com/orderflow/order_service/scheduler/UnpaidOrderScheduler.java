package com.orderflow.order_service.scheduler;


import com.orderflow.order_service.entity.Order;
import com.orderflow.order_service.entity.OrderStatus;
import com.orderflow.order_service.event.PaymentFailedEvent;
import com.orderflow.order_service.messaging.OrderEventProducer;
import com.orderflow.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UnpaidOrderScheduler {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Value("${order.payment-timeout-minutes:10}")
    private long timeoutMinutes;

    @Scheduled(fixedDelay = 60000)
    public void cancelUnpaidOrders() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeoutMinutes);
        List<Order> stale = orderRepository
                .findByStatusAndCreatedAtBefore(OrderStatus.STOCK_RESERVED, cutoff);

        for (Order order : stale) {
            log.warn("Order {} unpaid for {} min, publishing payment-failed",
                    order.getId(), timeoutMinutes);
            orderEventProducer.publishPaymentFailed(
                    new PaymentFailedEvent(order.getId(), "Payment timed out"));
        }
    }

}
