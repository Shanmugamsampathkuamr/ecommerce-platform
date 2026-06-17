package com.user_service.service;


import com.user_service.dto.AuthResponse;
import com.user_service.dto.ErrorResponse;
import com.user_service.dto.RegisterRequest;
import com.user_service.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(RegisterRequest request , PasswordEncoder passwordEncoder){
        if (request == null){
            return null;
        }

        return User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.USER)
                .active(true)
                .build();
    }

    public AuthResponse toAuthResponse(User user , String token , String successMessage){
        if (user==null){
            return null;
        }

        return AuthResponse.builder()
                .token(token)
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .message(successMessage)
                .build();
    }




}
