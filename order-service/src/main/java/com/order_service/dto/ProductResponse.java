package com.order_service.dto;

import lombok.Data;

@Data
public class ProductResponse {
    // WHY duplicate DTO in order-service?
    // Services should be INDEPENDENT!
    // Don't share classes between services!
    // Each service has its own copy!
    // Loose coupling!
    private Long id;
    private String name;
    private Double price;
    private Integer stockQuantity;
    private Boolean active;
}