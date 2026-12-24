package com.orderflow.payment_service.dto;


import com.orderflow.payment_service.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResultResponse {


    private Long orderId;
    private PaymentStatus status;
}
