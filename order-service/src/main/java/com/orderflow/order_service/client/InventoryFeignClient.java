package com.orderflow.order_service.client;


import com.orderflow.order_service.dto.ProductDetails;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service", url = "${inventory.base-url}")
public interface InventoryFeignClient {

    @GetMapping("/api/products/{id}")
    ProductDetails getProduct(@PathVariable("id") Long id);
}
