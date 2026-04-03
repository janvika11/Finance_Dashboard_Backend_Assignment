package com.finance.dashboard.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    /**
     * Registered email address of the user.
     */
    @NotBlank(message="Email is required")
    @Email(message="Email must be valid")
    private String email;
    /**
     * Password of the user.
     */
    @NotBlank(message="Password is required")
    private String password;
}
