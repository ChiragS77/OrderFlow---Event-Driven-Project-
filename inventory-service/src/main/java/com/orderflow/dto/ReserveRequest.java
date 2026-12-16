package com.orderflow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReserveRequest {

    @NotNull(message = "Order id is required")
    private Long orderId;

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<ReserveItem> items;
}
