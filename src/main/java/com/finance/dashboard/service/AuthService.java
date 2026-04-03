package com.finance.dashboard.service;

import com.finance.dashboard.dto.AuthResponse;
import com.finance.dashboard.dto.LoginRequest;
import com.finance.dashboard.dto.RegisterRequest;

/**
 * Service interface for authentication operations.
 * Defines contract for register and login functionality.
 */
public interface AuthService {
/**
 * Registers a new user in the system.
 * @param request registration details
 * @return AuthResponse containing JWT token and user info
 */
AuthResponse register(RegisterRequest request);
/**
 * Authenticates a user and returns a JWT token.
 * @param request login credentials
 * @return AuthResponse containing JWT token and user info
 */
AuthResponse login(LoginRequest request);
}
