package com.company.employeeprofile.service.impl;

import com.company.employeeprofile.dto.response.UserResponse;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import com.company.employeeprofile.entity.User;
import com.company.employeeprofile.exception.EntityNotFoundException;
import com.company.employeeprofile.mapper.UserMapper;
import com.company.employeeprofile.repository.RoleRepository;
import com.company.employeeprofile.repository.UserRepository;
import com.company.employeeprofile.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Implementation of UserService for user operations.
 * 
 * @author Employee Profile Team
 */
@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
    }

    /**
     * Get user by ID.
     *
     * @param userId the user ID
     * @return UserResponse
     */
    @Override
    public UserResponse getUserById(Long userId) {
        logger.debug("Getting user by ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));
        return userMapper.toResponse(user);
    }

    /**
     * Get user by username.
     *
     * @param username the username
     * @return UserResponse
     */
    @Override
    public UserResponse getUserByUsername(String username) {
        logger.debug("Getting user by username: {}", username);
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new EntityNotFoundException("User", "username", username));
        return userMapper.toResponse(user);
    }

    /**
     * Find user entity by username.
     *
     * @param username the username
     * @return User entity
     */
    @Override
    public User findByUsername(String username) {
        logger.debug("Finding user entity by username: {}", username);
        return userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new EntityNotFoundException("User", "username", username));
    }

    /**
     * Check if username exists.
     *
     * @param username the username
     * @return true if exists
     */
    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Check if email exists.
     *
     * @param email the email
     * @return true if exists
     */
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Assign roles to a user.
     *
     * @param userId the user ID
     * @param roleNames the set of role names to assign
     * @return UserResponse with updated roles
     */
    @Override
    @Transactional
    public UserResponse assignRoles(Long userId, Set<String> roleNames) {
        logger.debug("Assigning roles {} to user ID: {}", roleNames, userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));

        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            try {
                RoleName roleNameEnum = RoleName.valueOf(roleName);
                Role role = roleRepository.findByName(roleNameEnum)
                        .orElseThrow(() -> new EntityNotFoundException("Role", "name", roleName));
                roles.add(role);
            } catch (IllegalArgumentException e) {
                throw new EntityNotFoundException("Role", "name", roleName);
            }
        }

        user.setRoles(roles);
        User savedUser = userRepository.save(user);
        
        logger.info("Successfully assigned roles {} to user ID: {}", roleNames, userId);
        return userMapper.toResponse(savedUser);
    }

    /**
     * Remove a role from a user.
     *
     * @param userId the user ID
     * @param roleName the role name to remove
     * @return UserResponse with updated roles
     */
    @Override
    @Transactional
    public UserResponse removeRole(Long userId, String roleName) {
        logger.debug("Removing role {} from user ID: {}", roleName, userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));

        try {
            RoleName roleNameEnum = RoleName.valueOf(roleName);
            Role role = roleRepository.findByName(roleNameEnum)
                    .orElseThrow(() -> new EntityNotFoundException("Role", "name", roleName));
            
            user.removeRole(role);
            User savedUser = userRepository.save(user);
            
            logger.info("Successfully removed role {} from user ID: {}", roleName, userId);
            return userMapper.toResponse(savedUser);
        } catch (IllegalArgumentException e) {
            throw new EntityNotFoundException("Role", "name", roleName);
        }
    }
}
