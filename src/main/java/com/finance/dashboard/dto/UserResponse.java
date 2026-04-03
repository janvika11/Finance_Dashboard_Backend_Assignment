package com.finance.dashboard.dto;

import com.finance.dashboard.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    /**
     * Unique identifier of the user.
     */
    private Long id;
    /**
     * Full name of the user.
     */
    private String name;
    /**
     * Email address of the user.
     */
    private String email;
    /**
     * Role assigned to the user.
     */
    private Role role;
    /**
     * Whether the user account is active.
     */
    private boolean active;
    /**
     * Timestamp when user was created.
     */
    private LocalDateTime createdAt;

}
