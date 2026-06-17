package com.order_service.dto;

import com.order_service.model.Order;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {

    private Long id;
    private String orderId;
    private String customerEmail;
    private String customerName;
    private Double totalAmount;
    private Order.OrderStatus status;
    private String deliveryAddress;
    private String paymentId;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;


}