package com.user_service.service;

import com.user_service.config.JwtConfig;
import com.user_service.dto.AuthResponse;
import com.user_service.dto.LoginRequest;
import com.user_service.dto.RegisterRequest;
import com.user_service.exception.ResourceNotFountException;
import com.user_service.model.User;
import com.user_service.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;
    private final UserMapper userMapper;


    public AuthResponse register(RegisterRequest request){
        log.info("Register user: {}" , request.getEmail());
        if (userProfileRepository.existsByEmail(request.getEmail())){
            log.warn("Email already registered:{}",request.getEmail());

            throw new IllegalArgumentException("Email already registered:"+request.getEmail());
        }

        User user = userMapper.toEntity(request , passwordEncoder);
        User savedUser = userProfileRepository.save(user);

        log.info("User registered successfully: {}",savedUser.getEmail());

        String token = jwtConfig.generateToken(savedUser.getEmail() , savedUser.getRole().name());

        return userMapper.toAuthResponse(savedUser,token,"Registration successful");

    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request){
        log.info("Login attempt: {}" , request.getEmail());

        User user = userProfileRepository.findByEmail(request.getEmail())
                .orElseThrow(()->{
                    log.warn("User not fount: {}",request.getEmail());
                    return new IllegalArgumentException("Invalid email or password!");
                });

        if (!user.isActive()){
            throw new IllegalArgumentException("Account is deactivated!");
        }

        if (!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            log.warn("Invalid password for: {}",request.getEmail());
            throw new IllegalArgumentException("Invalid email or password!");
        }

        String token = jwtConfig.generateToken(user.getEmail(),user.getRole().name());

        log.info("Login successful:{}",user.getEmail());

        return userMapper.toAuthResponse(user,token,"Login successful!");
    }

}
