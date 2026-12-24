package com.orderflow.payment_service.service;


import com.orderflow.payment_service.client.RazorpayApiClient;
import com.orderflow.payment_service.dto.*;
import com.orderflow.payment_service.entity.Payment;
import com.orderflow.payment_service.entity.PaymentStatus;
import com.orderflow.payment_service.event.PaymentFailedEvent;
import com.orderflow.payment_service.event.PaymentRequestedEvent;
import com.orderflow.payment_service.event.PaymentSuccessEvent;
import com.orderflow.payment_service.exception.ResourceNotFoundException;
import com.orderflow.payment_service.messaging.PaymentEventProducer;
import com.orderflow.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final RazorpayApiClient razorpayApiClient;
    private final PaymentEventProducer paymentEventProducer;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    public void createPayment(PaymentRequestedEvent event) {
        if (paymentRepository.findByOrderId(event.getOrderId()).isPresent()) {
            log.info("Payment for order {} already exists, ignoring duplicate request",
                    event.getOrderId());
            return;
        }

        long amountInPaise = toPaise(event.getAmount());
        RazorpayOrderResponse razorpayOrder =
                razorpayApiClient.createOrder(amountInPaise, "order_" + event.getOrderId());

        LocalDateTime now = LocalDateTime.now();
        Payment payment = new Payment();
        payment.setOrderId(event.getOrderId());
        payment.setAmount(event.getAmount());
        payment.setCurrency("INR");
        payment.setRazorpayOrderId(razorpayOrder.getId());
        payment.setStatus(PaymentStatus.CREATED);
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);
        paymentRepository.save(payment);

        log.info("Created Razorpay order {} for order {}", razorpayOrder.getId(), event.getOrderId());
    }

    public PaymentInfoResponse getPaymentInfo(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for order " + orderId));
        return new PaymentInfoResponse(
                payment.getOrderId(),
                payment.getRazorpayOrderId(),
                keyId,
                toPaise(payment.getAmount()),
                payment.getCurrency(),
                payment.getStatus());
    }

    public PaymentResultResponse verifyPayment(VerifyPaymentRequest request) {
        Payment payment = findByRazorpayOrderId(request.getRazorpayOrderId());

        // Already handled (for example a repeated request): just report the current state
        if (payment.getStatus() != PaymentStatus.CREATED) {
            return toResult(payment);
        }

        String expectedSignature = hmacSha256(
                request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId(), keySecret);
        boolean valid = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                request.getRazorpaySignature().getBytes(StandardCharsets.UTF_8));

        if (valid) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            paymentEventProducer.publishPaymentSuccess(
                    new PaymentSuccessEvent(payment.getOrderId(), request.getRazorpayPaymentId()));
            log.info("Payment verified for order {}", payment.getOrderId());
        } else {
            markFailed(payment, "Invalid payment signature");
        }
        return toResult(payment);
    }

    public PaymentResultResponse failPayment(PaymentFailureRequest request) {
        Payment payment = findByRazorpayOrderId(request.getRazorpayOrderId());
        if (payment.getStatus() == PaymentStatus.CREATED) {
            String reason = (request.getReason() == null || request.getReason().isBlank())
                    ? "Payment failed" : request.getReason();
            markFailed(payment, reason);
        }
        return toResult(payment);
    }

    private void markFailed(Payment payment, String reason) {
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(reason);
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        paymentEventProducer.publishPaymentFailed(
                new PaymentFailedEvent(payment.getOrderId(), reason));
        log.warn("Payment failed for order {}: {}", payment.getOrderId(), reason);
    }

    private Payment findByRazorpayOrderId(String razorpayOrderId) {
        return paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for Razorpay order " + razorpayOrderId));
    }

    private PaymentResultResponse toResult(Payment payment) {
        return new PaymentResultResponse(payment.getOrderId(), payment.getStatus());
    }

    private long toPaise(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Could not compute payment signature", e);
        }
    }
}
