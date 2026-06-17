package com.user_service.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoginRequest {

    @NotNull(message = "Email is required!")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
