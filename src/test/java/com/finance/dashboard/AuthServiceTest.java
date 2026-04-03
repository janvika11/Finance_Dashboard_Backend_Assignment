package com.finance.dashboard;

import com.finance.dashboard.dto.AuthResponse;
import com.finance.dashboard.dto.RegisterRequest;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.Role;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.security.JwtService;
import com.finance.dashboard.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 * Tests registration and duplicate email handling.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    /**
     * Tests that a new user can register successfully.
     * Verifies token is returned in response.
     */
    @Test
    void register_ShouldReturnToken_WhenValidRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Janvika");
        request.setEmail("janvika@gmail.com");
        request.setPassword("password123");
        request.setRole(Role.ADMIN);

        User savedUser = User.builder()
                .id(1L)
                .name("Janvika")
                .email("janvika@gmail.com")
                .password("encodedPassword")
                .role(Role.ADMIN)
                .active(true)
                .build();

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");
        when(userRepository.save(any())).thenReturn(savedUser);
        when(jwtService.generateToken(any())).thenReturn("jwt_token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt_token", response.getToken());
        assertEquals("janvika@gmail.com", response.getEmail());
        assertEquals(Role.ADMIN, response.getRole());
    }

    /**
     * Tests that registration fails when email already exists.
     * Verifies RuntimeException is thrown.
     */
    @Test
    void register_ShouldThrowException_WhenEmailExists() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Janvika");
        request.setEmail("janvika@gmail.com");
        request.setPassword("password123");
        request.setRole(Role.ADMIN);

        when(userRepository.existsByEmail(any())).thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.register(request)
        );

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any());
    }
}