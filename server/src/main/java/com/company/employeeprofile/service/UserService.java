package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.response.UserResponse;
import com.company.employeeprofile.entity.User;

import java.util.Set;

/**
 * Service interface for user operations.
 * 
 * @author Employee Profile Team
 */
public interface UserService {

    /**
     * Get user by ID.
     *
     * @param userId the user ID
     * @return UserResponse
     */
    UserResponse getUserById(Long userId);

    /**
     * Get user by username.
     *
     * @param username the username
     * @return UserResponse
     */
    UserResponse getUserByUsername(String username);

    /**
     * Find user entity by username.
     *
     * @param username the username
     * @return User entity
     */
    User findByUsername(String username);

    /**
     * Check if username exists.
     *
     * @param username the username
     * @return true if exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists.
     *
     * @param email the email
     * @return true if exists
     */
    boolean existsByEmail(String email);

    /**
     * Assign roles to a user.
     *
     * @param userId the user ID
     * @param roleNames the set of role names to assign
     * @return UserResponse with updated roles
     */
    UserResponse assignRoles(Long userId, Set<String> roleNames);

    /**
     * Remove a role from a user.
     *
     * @param userId the user ID
     * @param roleName the role name to remove
     * @return UserResponse with updated roles
     */
    UserResponse removeRole(Long userId, String roleName);
}
