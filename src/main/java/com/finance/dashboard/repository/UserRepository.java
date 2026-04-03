package com.finance.dashboard.repository;


import com.finance.dashboard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User database operations.
 * Extends JpaRepository for built in CRUD operations automatically.
 */
    @Repository
    public interface UserRepository extends JpaRepository<User,Long>{
    /**
     * Find a user by their email address
     *  Used during login and user lookup.
     *  */

    Optional<User> findByEmail(String email);
    /**
     * Checks if a user with given email already exists.
     * Used during registration to prevent duplicates.
     */
    boolean existsByEmail(String email);


    }


