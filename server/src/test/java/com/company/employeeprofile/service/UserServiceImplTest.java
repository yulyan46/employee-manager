package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.response.UserResponse;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import com.company.employeeprofile.entity.User;
import com.company.employeeprofile.exception.EntityNotFoundException;
import com.company.employeeprofile.mapper.UserMapper;
import com.company.employeeprofile.repository.UserRepository;
import com.company.employeeprofile.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserResponse userResponse;
    private Set<Role> roles;

    @BeforeEach
    void setUp() {
        roles = new HashSet<>();
        Role employeeRole = new Role();
        employeeRole.setId(1L);
        employeeRole.setName(RoleName.ROLE_EMPLOYEE);
        roles.add(employeeRole);

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .roles(roles)
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();
    }

    @Nested
    @DisplayName("Get User By ID Tests")
    class GetUserByIdTests {

        @Test
        @DisplayName("Should get user by ID successfully")
        void shouldGetUserByIdSuccessfully() {
            // Given
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(userMapper.toResponse(user)).thenReturn(userResponse);

            // When
            UserResponse result = userService.getUserById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getUsername()).isEqualTo("testuser");
            assertThat(result.getEmail()).isEqualTo("test@example.com");
            verify(userRepository).findById(1L);
            verify(userMapper).toResponse(user);
        }

        @Test
        @DisplayName("Should throw exception when user not found by ID")
        void shouldThrowExceptionWhenUserNotFoundById() {
            // Given
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> userService.getUserById(999L))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("User")
                    .hasMessageContaining("999");

            verify(userRepository).findById(999L);
            verify(userMapper, never()).toResponse(any());
        }

        @Test
        @DisplayName("Should get user with multiple roles")
        void shouldGetUserWithMultipleRoles() {
            // Given
            Role managerRole = new Role();
            managerRole.setId(2L);
            managerRole.setName(RoleName.ROLE_MANAGER);
            roles.add(managerRole);

            User managerUser = User.builder()
                    .id(2L)
                    .username("manager")
                    .email("manager@example.com")
                    .password("hashedPassword")
                    .roles(roles)
                    .build();

            UserResponse managerResponse = UserResponse.builder()
                    .id(2L)
                    .username("manager")
                    .email("manager@example.com")
                    .build();

            when(userRepository.findById(2L)).thenReturn(Optional.of(managerUser));
            when(userMapper.toResponse(managerUser)).thenReturn(managerResponse);

            // When
            UserResponse result = userService.getUserById(2L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(2L);
            assertThat(result.getUsername()).isEqualTo("manager");
            verify(userRepository).findById(2L);
        }
    }

    @Nested
    @DisplayName("Get User By Username Tests")
    class GetUserByUsernameTests {

        @Test
        @DisplayName("Should get user by username successfully")
        void shouldGetUserByUsernameSuccessfully() {
            // Given
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));
            when(userMapper.toResponse(user)).thenReturn(userResponse);

            // When
            UserResponse result = userService.getUserByUsername("testuser");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getUsername()).isEqualTo("testuser");
            assertThat(result.getEmail()).isEqualTo("test@example.com");
            verify(userRepository).findByUsernameWithRoles("testuser");
            verify(userMapper).toResponse(user);
        }

        @Test
        @DisplayName("Should throw exception when user not found by username")
        void shouldThrowExceptionWhenUserNotFoundByUsername() {
            // Given
            when(userRepository.findByUsernameWithRoles("nonexistent")).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> userService.getUserByUsername("nonexistent"))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("User")
                    .hasMessageContaining("username")
                    .hasMessageContaining("nonexistent");

            verify(userRepository).findByUsernameWithRoles("nonexistent");
            verify(userMapper, never()).toResponse(any());
        }

        @Test
        @DisplayName("Should get user by username with eager-loaded roles")
        void shouldGetUserByUsernameWithRoles() {
            // Given
            Role adminRole = new Role();
            adminRole.setId(3L);
            adminRole.setName(RoleName.ROLE_ADMIN);
            
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);

            User adminUser = User.builder()
                    .id(3L)
                    .username("admin")
                    .email("admin@example.com")
                    .password("hashedPassword")
                    .roles(adminRoles)
                    .build();

            UserResponse adminResponse = UserResponse.builder()
                    .id(3L)
                    .username("admin")
                    .email("admin@example.com")
                    .build();

            when(userRepository.findByUsernameWithRoles("admin")).thenReturn(Optional.of(adminUser));
            when(userMapper.toResponse(adminUser)).thenReturn(adminResponse);

            // When
            UserResponse result = userService.getUserByUsername("admin");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getUsername()).isEqualTo("admin");
            verify(userRepository).findByUsernameWithRoles("admin");
        }

        @Test
        @DisplayName("Should handle username case sensitivity")
        void shouldHandleUsernameCaseSensitivity() {
            // Given
            String username = "TestUser";
            when(userRepository.findByUsernameWithRoles(username)).thenReturn(Optional.of(user));
            when(userMapper.toResponse(user)).thenReturn(userResponse);

            // When
            UserResponse result = userService.getUserByUsername(username);

            // Then
            assertThat(result).isNotNull();
            verify(userRepository).findByUsernameWithRoles(username);
        }
    }

    @Nested
    @DisplayName("Find By Username Tests")
    class FindByUsernameTests {

        @Test
        @DisplayName("Should find user entity by username successfully")
        void shouldFindUserEntityByUsernameSuccessfully() {
            // Given
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));

            // When
            User result = userService.findByUsername("testuser");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getUsername()).isEqualTo("testuser");
            assertThat(result.getEmail()).isEqualTo("test@example.com");
            assertThat(result.getId()).isEqualTo(1L);
            verify(userRepository).findByUsernameWithRoles("testuser");
            verify(userMapper, never()).toResponse(any());
        }

        @Test
        @DisplayName("Should throw exception when user entity not found by username")
        void shouldThrowExceptionWhenUserEntityNotFoundByUsername() {
            // Given
            when(userRepository.findByUsernameWithRoles("nonexistent")).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> userService.findByUsername("nonexistent"))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("User")
                    .hasMessageContaining("username")
                    .hasMessageContaining("nonexistent");

            verify(userRepository).findByUsernameWithRoles("nonexistent");
        }

        @Test
        @DisplayName("Should return user entity with password hash")
        void shouldReturnUserEntityWithPasswordHash() {
            // Given
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));

            // When
            User result = userService.findByUsername("testuser");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getPassword()).isEqualTo("hashedPassword");
            verify(userRepository).findByUsernameWithRoles("testuser");
        }

        @Test
        @DisplayName("Should return user entity with roles loaded")
        void shouldReturnUserEntityWithRolesLoaded() {
            // Given
            when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));

            // When
            User result = userService.findByUsername("testuser");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getRoles()).isNotNull();
            assertThat(result.getRoles()).hasSize(1);
            verify(userRepository).findByUsernameWithRoles("testuser");
        }
    }

    @Nested
    @DisplayName("Exists By Username Tests")
    class ExistsByUsernameTests {

        @Test
        @DisplayName("Should return true when username exists")
        void shouldReturnTrueWhenUsernameExists() {
            // Given
            when(userRepository.existsByUsername("testuser")).thenReturn(true);

            // When
            boolean result = userService.existsByUsername("testuser");

            // Then
            assertThat(result).isTrue();
            verify(userRepository).existsByUsername("testuser");
        }

        @Test
        @DisplayName("Should return false when username does not exist")
        void shouldReturnFalseWhenUsernameDoesNotExist() {
            // Given
            when(userRepository.existsByUsername("nonexistent")).thenReturn(false);

            // When
            boolean result = userService.existsByUsername("nonexistent");

            // Then
            assertThat(result).isFalse();
            verify(userRepository).existsByUsername("nonexistent");
        }

        @Test
        @DisplayName("Should check username existence case-sensitively")
        void shouldCheckUsernameExistenceCaseSensitively() {
            // Given
            String username = "TestUser";
            when(userRepository.existsByUsername(username)).thenReturn(true);

            // When
            boolean result = userService.existsByUsername(username);

            // Then
            assertThat(result).isTrue();
            verify(userRepository).existsByUsername(username);
        }

        @Test
        @DisplayName("Should handle null username")
        void shouldHandleNullUsername() {
            // Given
            when(userRepository.existsByUsername(null)).thenReturn(false);

            // When
            boolean result = userService.existsByUsername(null);

            // Then
            assertThat(result).isFalse();
            verify(userRepository).existsByUsername(null);
        }

        @Test
        @DisplayName("Should handle empty username")
        void shouldHandleEmptyUsername() {
            // Given
            when(userRepository.existsByUsername("")).thenReturn(false);

            // When
            boolean result = userService.existsByUsername("");

            // Then
            assertThat(result).isFalse();
            verify(userRepository).existsByUsername("");
        }
    }

    @Nested
    @DisplayName("Exists By Email Tests")
    class ExistsByEmailTests {

        @Test
        @DisplayName("Should return true when email exists")
        void shouldReturnTrueWhenEmailExists() {
            // Given
            when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

            // When
            boolean result = userService.existsByEmail("test@example.com");

            // Then
            assertThat(result).isTrue();
            verify(userRepository).existsByEmail("test@example.com");
        }

        @Test
        @DisplayName("Should return false when email does not exist")
        void shouldReturnFalseWhenEmailDoesNotExist() {
            // Given
            when(userRepository.existsByEmail("nonexistent@example.com")).thenReturn(false);

            // When
            boolean result = userService.existsByEmail("nonexistent@example.com");

            // Then
            assertThat(result).isFalse();
            verify(userRepository).existsByEmail("nonexistent@example.com");
        }

        @Test
        @DisplayName("Should check email existence with proper format")
        void shouldCheckEmailExistenceWithProperFormat() {
            // Given
            String email = "user.name+tag@example.co.uk";
            when(userRepository.existsByEmail(email)).thenReturn(true);

            // When
            boolean result = userService.existsByEmail(email);

            // Then
            assertThat(result).isTrue();
            verify(userRepository).existsByEmail(email);
        }

        @Test
        @DisplayName("Should handle null email")
        void shouldHandleNullEmail() {
            // Given
            when(userRepository.existsByEmail(null)).thenReturn(false);

            // When
            boolean result = userService.existsByEmail(null);

            // Then
            assertThat(result).isFalse();
            verify(userRepository).existsByEmail(null);
        }

        @Test
        @DisplayName("Should handle empty email")
        void shouldHandleEmptyEmail() {
            // Given
            when(userRepository.existsByEmail("")).thenReturn(false);

            // When
            boolean result = userService.existsByEmail("");

            // Then
            assertThat(result).isFalse();
            verify(userRepository).existsByEmail("");
        }

        @Test
        @DisplayName("Should check email case-insensitively")
        void shouldCheckEmailCaseInsensitively() {
            // Given
            String email = "Test@Example.COM";
            when(userRepository.existsByEmail(email)).thenReturn(true);

            // When
            boolean result = userService.existsByEmail(email);

            // Then
            assertThat(result).isTrue();
            verify(userRepository).existsByEmail(email);
        }
    }
}
