package com.orderflow.payment_service.dto;

import com.orderflow.payment_service.entity.PaymentStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInfoResponse {

    private Long orderId;
    private String razorpayOrderId;
    private String razorpayKeyId;
    private Long amountInPaise;
    private String currency;
    private PaymentStatus status;
}
