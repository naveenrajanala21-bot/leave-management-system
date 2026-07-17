package com.enterprise.lms.service;

import com.enterprise.lms.dto.request.LoginRequest;
import com.enterprise.lms.dto.request.RegisterRequest;
import com.enterprise.lms.dto.response.LoginResponse;
import com.enterprise.lms.dto.response.RegisterResponse;

/**
 * Service handling authentication operations, like login and self-registration.
 */
public interface AuthService {

    LoginResponse login(LoginRequest request);

    RegisterResponse register(RegisterRequest request);
}
