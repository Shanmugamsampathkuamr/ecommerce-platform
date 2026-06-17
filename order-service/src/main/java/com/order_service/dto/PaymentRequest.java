package com.order_service.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest {
    private String orderId;
    private String customerEmail;
    private Double amount;
    private String paymentMethod;
}