package com.orderflow.order_service.client;

import com.orderflow.order_service.dto.ProductDetails;
import com.orderflow.order_service.exception.ResourceNotFoundException;
import com.orderflow.order_service.exception.ServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;

@Component
public class InventoryClient {

    private final InventoryFeignClient feignClient;
    private final CircuitBreaker circuitBreaker;

    public InventoryClient(InventoryFeignClient feignClient,
                           CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.feignClient = feignClient;
        this.circuitBreaker = circuitBreakerFactory.create("inventory");
    }
//
//    public ProductDetails getProduct(Long productId) {
//        try {
//            return inventoryFeignClient.getProduct(productId);
//        } catch (FeignException.NotFound e) {
//            throw new ResourceNotFoundException("Product not found with id " + productId);
//        } catch (FeignException e) {
//            throw new ServiceUnavailableException("Inventory service is unavailable");
//        }
//    }
//
    public ProductDetails getProduct(Long productId) {
        return circuitBreaker.run(
                () -> callInventory(productId),
                throwable -> {
                    // a real "product not found" must reach the user as 404
                    if (throwable instanceof ResourceNotFoundException notFound) {
                        throw notFound;
                    }
                    // timeout, connection refused, or circuit open
                    throw new ServiceUnavailableException(
                            "Inventory service is unavailable, please try again shortly");
                });
    }

    private ProductDetails callInventory(Long productId) {
        try {
            return this.feignClient.getProduct(productId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        } catch (FeignException e) {
            throw new ServiceUnavailableException("Inventory service error");
        }
    }



}
