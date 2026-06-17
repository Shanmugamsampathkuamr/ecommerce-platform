package com.notification_service.dto;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentEvent implements Serializable {

    private String eventType;
    private String paymentId;
    private String orderId;
    private String customerEmail;
    private Double amount;
    private String paymentMethod;
    private String status;
    private String failureReason;
    private String transactionId;
    private LocalDateTime eventTime;
}