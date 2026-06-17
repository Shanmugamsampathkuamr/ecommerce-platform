package com.order_service.Event;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderEvent implements Serializable {
    // WHY Serializable?
    // Kafka serializes this to JSON bytes!
    // Must be serializable!

    private String eventType;
    // WHY eventType?
    // ORDER_PLACED, ORDER_CANCELLED etc!
    // Consumer knows what happened!

    private String orderId;
    private String customerEmail;
    private String customerName;
    private Double totalAmount;
    private String status;
    private String deliveryAddress;
    private List<OrderItemEvent> items;
    private LocalDateTime eventTime;


}