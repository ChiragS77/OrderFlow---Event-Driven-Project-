package com.orderflow.payment_service.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayOrderResponse {


    private String id;
    private Long amount;
    private String currency;
    private String status;

}
