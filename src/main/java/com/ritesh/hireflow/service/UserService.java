package com.ritesh.hireflow.service;

import com.ritesh.hireflow.dto.LoginRequest;
import com.ritesh.hireflow.dto.LoginResponse;
import com.ritesh.hireflow.dto.RegisterRequest;

public interface UserService {
    String register(RegisterRequest request );
    LoginResponse login(LoginRequest request);
}
