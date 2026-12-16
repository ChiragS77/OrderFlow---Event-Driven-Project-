package com.orderflow.controller;

import com.orderflow.dto.ReserveRequest;
import com.orderflow.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @PostMapping("/reserve")
    public void reserve(@Valid @RequestBody ReserveRequest request) {
        stockService.reserve(request);
    }

    @PostMapping("/release/{orderId}")
    public void release(@PathVariable Long orderId) {
        stockService.release(orderId);
    }

    @PostMapping("/confirm/{orderId}")
    public void confirm(@PathVariable Long orderId) {
        stockService.confirm(orderId);
    }
}
