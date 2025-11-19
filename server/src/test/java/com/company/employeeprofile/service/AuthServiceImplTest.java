package com.company.employeeprofile.service;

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
import com.company.employeeprofile.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserMapper userMapper;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    private Employee employee;
    private Role employeeRole;

    @BeforeEach
    void setUp() {
        employeeRole = new Role();
        employeeRole.setId(1L);
        employeeRole.setName(RoleName.ROLE_EMPLOYEE);

        registerRequest = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("1234567890")
                .department("IT")
                .jobTitle("Developer")
                .birthDate(LocalDate.of(1990, 1, 1))
                .hireDate(LocalDate.now())
                .build();

        loginRequest = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .roles(new HashSet<>())
                .build();
        user.addRole(employeeRole);

        employee = Employee.builder()
                .id(1L)
                .user(user)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .build();

        user.setEmployee(employee);
    }

    @Nested
    @DisplayName("Register Tests")
    class RegisterTests {

        @Test
        @DisplayName("Should successfully register new user")
        void shouldRegisterNewUser() {
            when(userRepository.existsByUsername(anyString())).thenReturn(false);
            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_EMPLOYEE)).thenReturn(Optional.of(employeeRole));
            when(userRepository.save(any(User.class))).thenReturn(user);
            when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtTokenProvider.generateToken(any())).thenReturn("test-token");

            AuthResponse response = authService.register(registerRequest);

            assertThat(response).isNotNull();
            assertThat(response.getToken()).isEqualTo("test-token");
            assertThat(response.getUsername()).isEqualTo("testuser");
            assertThat(response.getEmail()).isEqualTo("test@example.com");

            verify(userRepository).save(any(User.class));
            verify(employeeRepository).save(any(Employee.class));
        }

        @Test
        @DisplayName("Should throw exception when username already exists")
        void shouldThrowExceptionWhenUsernameExists() {
            when(userRepository.existsByUsername("testuser")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("username");

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when email already exists in users")
        void shouldThrowExceptionWhenEmailExistsInUsers() {
            when(userRepository.existsByUsername(anyString())).thenReturn(false);
            when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("email");

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when email already exists in employees")
        void shouldThrowExceptionWhenEmailExistsInEmployees() {
            when(userRepository.existsByUsername(anyString())).thenReturn(false);
            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(employeeRepository.existsByEmail("test@example.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("email");

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when role not found")
        void shouldThrowExceptionWhenRoleNotFound() {
            when(userRepository.existsByUsername(anyString())).thenReturn(false);
            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_EMPLOYEE)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Role");

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should register with manager when manager ID provided")
        void shouldRegisterWithManager() {
            Employee manager = Employee.builder().id(2L).firstName("Manager").lastName("Boss").build();
            registerRequest.setManagerId(2L);

            when(userRepository.existsByUsername(anyString())).thenReturn(false);
            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_EMPLOYEE)).thenReturn(Optional.of(employeeRole));
            when(userRepository.save(any(User.class))).thenReturn(user);
            when(employeeRepository.findById(2L)).thenReturn(Optional.of(manager));
            when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtTokenProvider.generateToken(any())).thenReturn("test-token");

            authService.register(registerRequest);

            ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);
            verify(employeeRepository).save(employeeCaptor.capture());
            assertThat(employeeCaptor.getValue().getManager()).isEqualTo(manager);
        }

        @Test
        @DisplayName("Should throw exception when manager not found")
        void shouldThrowExceptionWhenManagerNotFound() {
            registerRequest.setManagerId(999L);

            when(userRepository.existsByUsername(anyString())).thenReturn(false);
            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_EMPLOYEE)).thenReturn(Optional.of(employeeRole));
            when(userRepository.save(any(User.class))).thenReturn(user);
            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Employee");
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should successfully login user")
        void shouldLoginUser() {
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtTokenProvider.generateToken(authentication)).thenReturn("test-token");
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));

            AuthResponse response = authService.login(loginRequest);

            assertThat(response).isNotNull();
            assertThat(response.getToken()).isEqualTo("test-token");
            assertThat(response.getUsername()).isEqualTo("testuser");
            assertThat(response.getEmail()).isEqualTo("test@example.com");
            assertThat(response.getEmployeeId()).isEqualTo(1L);
            assertThat(response.getFullName()).isEqualTo("John Doe");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtTokenProvider.generateToken(authentication)).thenReturn("test-token");
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("User");
        }

        @Test
        @DisplayName("Should handle user without employee profile")
        void shouldHandleUserWithoutEmployeeProfile() {
            user.setEmployee(null);

            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtTokenProvider.generateToken(authentication)).thenReturn("test-token");
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));

            AuthResponse response = authService.login(loginRequest);

            assertThat(response).isNotNull();
            assertThat(response.getEmployeeId()).isNull();
            assertThat(response.getFullName()).isNull();
        }

        @Test
        @DisplayName("Should include roles in auth response")
        void shouldIncludeRolesInAuthResponse() {
            Role managerRole = new Role();
            managerRole.setName(RoleName.ROLE_MANAGER);
            user.addRole(managerRole);

            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtTokenProvider.generateToken(authentication)).thenReturn("test-token");
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));

            AuthResponse response = authService.login(loginRequest);

            assertThat(response.getRoles()).hasSize(2);
            assertThat(response.getRoles()).contains("ROLE_EMPLOYEE", "ROLE_MANAGER");
        }
    }

    @Nested
    @DisplayName("Get Current User Tests")
    class GetCurrentUserTests {

        @Test
        @DisplayName("Should return current user")
        void shouldReturnCurrentUser() {
            UserResponse userResponse = UserResponse.builder()
                    .id(1L)
                    .username("testuser")
                    .email("test@example.com")
                    .build();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername)
                        .thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));
                when(userMapper.toResponse(user)).thenReturn(userResponse);

                UserResponse response = authService.getCurrentUser();

                assertThat(response).isNotNull();
                assertThat(response.getUsername()).isEqualTo("testuser");
                verify(userMapper).toResponse(user);
            }
        }

        @Test
        @DisplayName("Should throw exception when no authenticated user")
        void shouldThrowExceptionWhenNoAuthenticatedUser() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername)
                        .thenReturn(Optional.empty());

                assertThatThrownBy(() -> authService.getCurrentUser())
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessageContaining("Current user not found");
            }
        }

        @Test
        @DisplayName("Should throw exception when user not found in database")
        void shouldThrowExceptionWhenUserNotFoundInDatabase() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername)
                        .thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.empty());

                assertThatThrownBy(() -> authService.getCurrentUser())
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessageContaining("User");
            }
        }
    }
}
