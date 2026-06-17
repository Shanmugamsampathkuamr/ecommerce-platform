package com.order_service.client;

import com.order_service.dto.ProductResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ProductClientFallback
        implements ProductClient {
    // WHY fallback class?
    // If Product Service is DOWN →
    // don't crash Order Service!
    // Return sensible default or throw business exception!

    @Override
    public ProductResponse getProductById(Long id) {
        log.error("Product service is DOWN! " +
                "Cannot get product: {}", id);
        throw new RuntimeException(
                "Product service unavailable! " +
                        "Please try again later!");
    }

    @Override
    public void updateStock(Long id, Integer quantity) {
        log.error("Product service is DOWN! " +
                "Cannot update stock for: {}", id);
    }
}