package com.company.employeeprofile.controller;

import com.company.employeeprofile.dto.request.AssignRolesRequest;
import com.company.employeeprofile.dto.response.ApiResponse;
import com.company.employeeprofile.dto.response.UserResponse;
import com.company.employeeprofile.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for user management operations.
 * Only accessible by administrators.
 * 
 * @author Employee Profile Team
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "User management operations (Admin only)")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get user by ID.
     * 
     * @param userId the user ID
     * @return UserResponse
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by ID", description = "Retrieve user details by ID (Admin only)")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
        logger.info("Getting user by ID: {}", userId);
        UserResponse user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    /**
     * Get user by username.
     * 
     * @param username the username
     * @return UserResponse
     */
    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by username", description = "Retrieve user details by username (Admin only)")
    public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
        logger.info("Getting user by username: {}", username);
        UserResponse user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    /**
     * Assign roles to a user.
     * 
     * @param request the assign roles request
     * @return UserResponse with updated roles
     */
    @PostMapping("/assign-roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign roles to user", description = "Assign one or more roles to a user (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> assignRoles(@Valid @RequestBody AssignRolesRequest request) {
        logger.info("Assigning roles {} to user ID: {}", request.getRoleNames(), request.getUserId());
        UserResponse user = userService.assignRoles(request.getUserId(), request.getRoleNames());
        return ResponseEntity.ok(
            ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Roles assigned successfully")
                .data(user)
                .build()
        );
    }

    /**
     * Remove a role from a user.
     * 
     * @param userId the user ID
     * @param roleName the role name to remove
     * @return UserResponse with updated roles
     */
    @DeleteMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove role from user", description = "Remove a specific role from a user (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> removeRole(
            @PathVariable Long userId,
            @PathVariable String roleName) {
        logger.info("Removing role {} from user ID: {}", roleName, userId);
        UserResponse user = userService.removeRole(userId, roleName);
        return ResponseEntity.ok(
            ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Role removed successfully")
                .data(user)
                .build()
        );
    }
}
