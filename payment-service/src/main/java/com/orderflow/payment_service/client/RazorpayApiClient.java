package com.orderflow.payment_service.client;


import com.orderflow.payment_service.dto.RazorpayOrderResponse;
import com.orderflow.payment_service.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class RazorpayApiClient {

    private final RestClient razorpayRestClient;

    public RazorpayOrderResponse createOrder(long amountInPaise, String receipt) {
        Map<String, Object> body = Map.of(
                "amount", amountInPaise,
                "currency", "INR",
                "receipt", receipt);
        try {
            return razorpayRestClient.post()
                    .uri("/v1/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(RazorpayOrderResponse.class);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Could not create Razorpay order: " + e.getMessage());
        }
    }
}
