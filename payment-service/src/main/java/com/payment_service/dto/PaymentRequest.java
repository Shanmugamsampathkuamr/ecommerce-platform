package com.payment_service.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {

    @NotBlank(message = "Order ID is required!")
    private String orderId;

    @NotBlank(message = "Customer email is required!")
    @Email(message = "Invalid email!")
    private String customerEmail;

    @NotNull(message = "Amount is required!")
    @DecimalMin(
            value = "0.1",
            message = "Amount must be greater than 0!")
    private Double amount;

    @NotBlank(message = "Payment method is required!")
    private String paymentMethod;
}
