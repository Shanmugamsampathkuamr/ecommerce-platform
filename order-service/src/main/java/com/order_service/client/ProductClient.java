package com.order_service.client;

import com.order_service.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "product-service",
        // WHY name = "product-service"?
        // Feign uses Eureka to find this service!
        // Matches spring.application.name in product-service!
        fallback = ProductClientFallback.class
        // WHY fallback?
        // If product-service is DOWN →
        // use fallback instead of crashing!
        // Circuit breaker pattern!
)
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductResponse getProductById(
            @PathVariable Long id);
    // WHY interface not class?
    // Feign generates implementation automatically!
    // Just define the contract!
    // Feign handles HTTP call internally!

    @PutMapping("/api/products/{id}/stock")
    void updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity);
}