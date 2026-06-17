package com.order_service.client;
import com.order_service.dto.PaymentRequest;
import com.order_service.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "payment-service",
        fallback = PaymentClientFallback.class
)
public interface PaymentClient {

    @PostMapping("/api/payments/process")
    PaymentResponse processPayment(
            @RequestBody PaymentRequest request);
}