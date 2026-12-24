package com.orderflow.payment_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFailureRequest {


    @NotBlank(message = "Razorpay order id is required")
    private String razorpayOrderId;

    private String reason;
}
