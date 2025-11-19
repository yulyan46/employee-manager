package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.request.LoginRequest;
import com.company.employeeprofile.dto.request.RegisterRequest;
import com.company.employeeprofile.dto.response.AuthResponse;
import com.company.employeeprofile.dto.response.UserResponse;

/**
 * Service interface for authentication operations.
 * 
 * @author Employee Profile Team
 */
public interface AuthService {

    /**
     * Register a new user and create associated employee profile.
     *
     * @param registerRequest the registration details
     * @return AuthResponse containing JWT token and user info
     */
    AuthResponse register(RegisterRequest registerRequest);

    /**
     * Authenticate user and generate JWT token.
     *
     * @param loginRequest the login credentials
     * @return AuthResponse containing JWT token and user info
     */
    AuthResponse login(LoginRequest loginRequest);

    /**
     * Get current authenticated user.
     *
     * @return UserResponse of the current user
     */
    UserResponse getCurrentUser();
}
