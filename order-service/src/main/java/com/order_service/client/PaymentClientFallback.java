package com.order_service.client;


import com.order_service.dto.PaymentRequest;
import com.order_service.dto.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PaymentClientFallback
        implements PaymentClient {

    @Override
    public PaymentResponse processPayment(
            PaymentRequest request) {
        log.error("Payment service DOWN! " +
                        "Cannot process payment for order: {}",
                request.getOrderId());
        throw new RuntimeException(
                "Payment service unavailable!");
    }
}
