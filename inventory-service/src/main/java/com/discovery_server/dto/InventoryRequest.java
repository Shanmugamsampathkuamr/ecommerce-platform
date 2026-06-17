package com.discovery_server.dto;


import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class InventoryRequest {

    @NotNull(message = "Product ID is required!")
    private Long productId;

    @NotBlank(message = "Product name is required!")
    private String productName;

    @NotNull(message = "Quantity is required!")
    @Min(value = 0,
            message = "Quantity cannot be negative!")
    private Integer availableQuantity;

    @Min(value = 0,
            message = "Reorder level cannot be negative!")
    private Integer reorderLevel;

    private String warehouseLocation;
}