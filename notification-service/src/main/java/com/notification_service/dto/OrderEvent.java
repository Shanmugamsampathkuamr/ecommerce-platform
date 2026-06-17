package com.notification_service.dto;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderEvent implements Serializable {

    private String eventType;
    private String orderId;
    private String customerEmail;
    private String customerName;
    private Double totalAmount;
    private String status;
    private String deliveryAddress;
    private List<OrderItemEvent> items;
    private LocalDateTime eventTime;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderItemEvent
            implements Serializable {
        private Long productId;
        private String productName;
        private Integer quantity;
        private Double unitPrice;
        private Double totalPrice;
    }
}
