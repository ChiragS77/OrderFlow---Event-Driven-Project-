package com.orderflow.payment_service.controller;


import com.orderflow.payment_service.dto.PaymentFailureRequest;
import com.orderflow.payment_service.dto.PaymentInfoResponse;
import com.orderflow.payment_service.dto.PaymentResultResponse;
import com.orderflow.payment_service.dto.VerifyPaymentRequest;
import com.orderflow.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/order/{orderId}")
    public PaymentInfoResponse getByOrder(@PathVariable Long orderId) {
        return paymentService.getPaymentInfo(orderId);
    }

    @PostMapping("/verify")
    public PaymentResultResponse verify(@Valid @RequestBody VerifyPaymentRequest request) {
        return paymentService.verifyPayment(request);
    }

    @PostMapping("/fail")
    public PaymentResultResponse fail(@Valid @RequestBody PaymentFailureRequest request) {
        return paymentService.failPayment(request);
    }
}
