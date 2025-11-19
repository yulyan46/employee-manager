package com.company.employeeprofile.service.impl;

import com.company.employeeprofile.dto.request.LoginRequest;
import com.company.employeeprofile.dto.request.RegisterRequest;
import com.company.employeeprofile.dto.response.AuthResponse;
import com.company.employeeprofile.dto.response.UserResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import com.company.employeeprofile.entity.User;
import com.company.employeeprofile.exception.DuplicateResourceException;
import com.company.employeeprofile.exception.EntityNotFoundException;
import com.company.employeeprofile.mapper.UserMapper;
import com.company.employeeprofile.repository.EmployeeRepository;
import com.company.employeeprofile.repository.RoleRepository;
import com.company.employeeprofile.repository.UserRepository;
import com.company.employeeprofile.security.JwtTokenProvider;
import com.company.employeeprofile.security.SecurityUtils;
import com.company.employeeprofile.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of AuthService for authentication operations.
 * 
 * @author Employee Profile Team
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    public AuthServiceImpl(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            AuthenticationManager authenticationManager,
            UserMapper userMapper) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
        this.userMapper = userMapper;
    }

    /**
     * Register a new user and create associated employee profile.
     *
     * @param registerRequest the registration details
     * @return AuthResponse containing JWT token and user info
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        logger.info("Registering new user: {}", registerRequest.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new DuplicateResourceException("User", "username", registerRequest.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("User", "email", registerRequest.getEmail());
        }

        if (employeeRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Employee", "email", registerRequest.getEmail());
        }

        // Create user
        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .roles(new HashSet<>())
                .build();

        // Assign default ROLE_EMPLOYEE
        Role employeeRole = roleRepository.findByName(RoleName.ROLE_EMPLOYEE)
                .orElseThrow(() -> new EntityNotFoundException("Role", "name", RoleName.ROLE_EMPLOYEE));
        user.addRole(employeeRole);

        // Save user
        user = userRepository.save(user);
        logger.debug("User created with ID: {}", user.getId());

        // Create employee profile
        Employee employee = Employee.builder()
                .user(user)
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .email(registerRequest.getEmail())
                .phoneNumber(registerRequest.getPhoneNumber())
                .department(registerRequest.getDepartment())
                .jobTitle(registerRequest.getJobTitle())
                .hireDate(registerRequest.getHireDate())
                .build();

        // Set manager if provided
        if (registerRequest.getManagerId() != null) {
            Employee manager = employeeRepository.findById(registerRequest.getManagerId())
                    .orElseThrow(() -> new EntityNotFoundException("Employee", registerRequest.getManagerId()));
            employee.setManager(manager);
        }

        employee = employeeRepository.save(employee);
        logger.info("Employee profile created with ID: {}", employee.getId());

        // Generate JWT token
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        registerRequest.getUsername(),
                        registerRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generateToken(authentication);

        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                roles,
                employee.getId(),
                employee.getFullName()
        );
    }

    /**
     * Authenticate user and generate JWT token.
     *
     * @param loginRequest the login credentials
     * @return AuthResponse containing JWT token and user info
     */
    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        logger.info("User login attempt: {}", loginRequest.getUsername());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generateToken(authentication);

        User user = userRepository.findByUsernameWithRoles(loginRequest.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("User", "username", loginRequest.getUsername()));

        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        Employee employee = user.getEmployee();
        Long employeeId = employee != null ? employee.getId() : null;
        String fullName = employee != null ? employee.getFullName() : null;

        logger.info("User logged in successfully: {}", loginRequest.getUsername());

        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                roles,
                employeeId,
                fullName
        );
    }

    /**
     * Get current authenticated user.
     *
     * @return UserResponse of the current user
     */
    @Override
    public UserResponse getCurrentUser() {
        String username = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new EntityNotFoundException("Current user not found"));

        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new EntityNotFoundException("User", "username", username));

        return userMapper.toResponse(user);
    }
}
