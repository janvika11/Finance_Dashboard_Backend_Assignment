package com.finance.dashboard.dto;

import com.finance.dashboard.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for user registration request.
 * Contains all fields required to create a new user.
 */

@Data
public class RegisterRequest {
  /**
   * Full name of the user.
   */
  @NotBlank(message="name is required")
    private String name;
  /**
   * Email address - must be valid format.
   */
  @NotBlank(message="Email is required")
    @Email(message="Must be valid format")
    private String email;
  /**
   * Password for the account.
   */
  @NotBlank(message="password is required")
    private String password;
  /**
   * Role to assign to the user.
   */
  @NotNull(message="Role is required")
    private Role role;
}
/**
**The validation flow:**

Request comes in with missing name
        ↓
Spring sees @NotBlank
        ↓
Automatically returns:
        {
        "error": "Name is required"
        }
        ↓
Never even reaches our controller logic
*/