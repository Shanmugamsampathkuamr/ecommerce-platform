package com.payment_service.dto;


import com.payment_service.entity.Payment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {

    private String paymentId;
    private String orderId;
    private String customerEmail;
    private Double amount;
    private String paymentMethod;
    private Payment.PaymentStatus status;
    private String message;
    private String transactionId;
    private  LocalDateTime createdAt;


}
