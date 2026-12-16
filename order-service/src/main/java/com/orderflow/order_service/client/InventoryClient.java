package com.orderflow.order_service.client;

import com.orderflow.order_service.dto.ProductDetails;
import com.orderflow.order_service.exception.ResourceNotFoundException;
import com.orderflow.order_service.exception.ServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final InventoryFeignClient inventoryFeignClient;

    public ProductDetails getProduct(Long productId) {
        try {
            return inventoryFeignClient.getProduct(productId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Product not found with id " + productId);
        } catch (FeignException e) {
            throw new ServiceUnavailableException("Inventory service is unavailable");
        }
    }
}
