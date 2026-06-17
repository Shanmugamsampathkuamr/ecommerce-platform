package com.product_service.DTO;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class ProductRequest {
    @NotBlank(message = "Product name is required!")
    @Size(min = 2, max = 200,
            message = "Name must be 2-200 characters!")
    private String name;

    @Size(max = 1000,
            message = "Description max 1000 characters!")
    private String description;

    @NotNull(message = "Price is required!")
    @DecimalMin(value = "0.1",
            message = "Price must be greater than 0!")
    private Double price;

    @NotBlank(message = "Category is required!")
    private String category;

    @NotNull(message = "Stock quantity is required!")
    @Min(value = 0,
            message = "Stock cannot be negative!")
    private Integer stockQuantity;

    private String imageUrl;

}
