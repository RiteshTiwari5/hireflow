package com.ritesh.hireflow.service.impl;

import com.ritesh.hireflow.entity.enums.Role;
import com.ritesh.hireflow.exception.ResourceNotFoundException;
import com.ritesh.hireflow.repository.UserRepository;
import com.ritesh.hireflow.dto.LoginRequest;
import com.ritesh.hireflow.dto.LoginResponse;
import com.ritesh.hireflow.dto.RegisterRequest;
import com.ritesh.hireflow.entity.User;
import com.ritesh.hireflow.service.EmailService;
import com.ritesh.hireflow.service.UserService;
import com.ritesh.hireflow.service.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    @Override
    public String register(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already registered");
        }
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.CANDIDATE)
                .build();
        userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());
        try {
            emailService.sendWelcomeEmail(user.getEmail(), user.getFullName());
        } catch (Exception e) {
            log.error("Failed to send welcome email", e);
        }

        return "User registered successfully";
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());
        if(optionalUser.isEmpty()){
            throw new ResourceNotFoundException("User not found");
        }
        User user = optionalUser.get();
        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            throw new RuntimeException("Invalid password");
        }
        String token= jwtService.generateToken(user);
        return LoginResponse.builder()
                .message("Successfully logged in")
                .email(user.getEmail())
                .role(user.getRole())
                .token(token)
                .build();
    }

}
