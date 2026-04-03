package com.finance.dashboard.service;

import com.finance.dashboard.dto.UserResponse;
import com.finance.dashboard.enums.Role;

import java.util.List;

/**
 * Service interface for user management operations.
 * Admin only operations for managing system users.
 */
public interface UserService {

    /**
     * Returns all users in the system.
     * @return list of all users as response DTOs
     */
    List<UserResponse> getAllUsers();

    /**
     * Returns a single user by ID.
     * @param id user ID
     * @return user response DTO
     */
    UserResponse getUserById(Long id);

    /**
     * Updates role of a user.
     * @param id user ID
     * @param role new role to assign
     * @return updated user response DTO
     */
    UserResponse updateUserRole(Long id, Role role);

    /**
     * Activates or deactivates a user account.
     * @param id user ID
     * @param active true to activate, false to deactivate
     * @return updated user response DTO
     */
    UserResponse updateUserStatus(Long id, boolean active);

    /**
     * Deletes a user from the system.
     * @param id user ID
     */
    void deleteUser(Long id);
}