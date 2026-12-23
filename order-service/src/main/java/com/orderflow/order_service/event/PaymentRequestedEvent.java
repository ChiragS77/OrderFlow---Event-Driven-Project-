package com.orderflow.order_service.event;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestedEvent {

    private Long orderId;
    private Long userId;
    private BigDecimal amount;
}
