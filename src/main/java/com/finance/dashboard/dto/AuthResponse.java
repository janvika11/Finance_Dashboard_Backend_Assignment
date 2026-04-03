package com.finance.dashboard.dto;

import com.finance.dashboard.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;


    @Data
    @AllArgsConstructor
    public class AuthResponse{
        /**
         * JWT token to be used for subsequent requests.
         */
        private String token;
        /**
         * Email of the logged in user.
         */
        private String email;
        /**
         * Role of the logged in user so the frontend can show/hide features based on the role
         */

        private Role role;
    }

