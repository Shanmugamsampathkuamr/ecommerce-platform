package com.order_service.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {

    @NotBlank(message = "Customer name is required!")
    private String customerName;

    @NotBlank(message = "Delivery address is required!")
    private String deliveryAddress;

    @NotEmpty(message = "Order must have at least one item!")
    @Valid
    // WHY @Valid on list?
    // Validates each OrderItemRequest inside!
    private List<OrderItemRequest> items;
}
