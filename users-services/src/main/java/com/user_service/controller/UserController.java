package com.user_service.controller;

import com.user_service.dto.AuthResponse;
import com.user_service.dto.LoginRequest;
import com.user_service.dto.RegisterRequest;
import com.user_service.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserProfileService userProfileService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request){
            log.info("Register request: {}",request.getEmail());
            AuthResponse response = userProfileService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
           log.info("Login request: {}", request.getEmail());
           AuthResponse response = userProfileService.login(request);
           return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health(){
        return ResponseEntity.ok("User service is running!");
    }

    }

