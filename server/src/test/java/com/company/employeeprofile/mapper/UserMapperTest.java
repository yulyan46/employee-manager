package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.response.UserResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import com.company.employeeprofile.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnableAutoConfiguration(exclude = FlywayAutoConfiguration.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver"
})
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    private User user;
    private Employee employee;
    private Role employeeRole;
    private Role managerRole;

    @BeforeEach
    void setUp() {
        employeeRole = Role.builder()
                .id(1L)
                .name(RoleName.ROLE_EMPLOYEE)
                .build();

        managerRole = Role.builder()
                .id(2L)
                .name(RoleName.ROLE_MANAGER)
                .build();

        employee = Employee.builder()
                .id(100L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .build();

        user = User.builder()
                .id(1L)
                .username("johndoe")
                .email("john.doe@example.com")
                .password("encodedPassword")
                .roles(Set.of(employeeRole, managerRole))
                .employee(employee)
                .build();
    }

    @Test
    void toResponse_ShouldMapUserToUserResponse() {
        UserResponse response = userMapper.toResponse(user);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("johndoe");
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getEnabled()).isTrue();
        assertThat(response.getEmployeeId()).isEqualTo(100L);
    }

    @Test
    void toResponse_ShouldMapRolesToStringSet() {
        UserResponse response = userMapper.toResponse(user);

        assertThat(response.getRoles()).isNotNull();
        assertThat(response.getRoles()).hasSize(2);
        assertThat(response.getRoles()).contains("ROLE_EMPLOYEE", "ROLE_MANAGER");
    }

    @Test
    void toResponse_ShouldHandleNullEmployee() {
        user.setEmployee(null);

        UserResponse response = userMapper.toResponse(user);

        assertThat(response).isNotNull();
        assertThat(response.getEmployeeId()).isNull();
    }

    @Test
    void toResponse_ShouldHandleNullRoles() {
        user.setRoles(null);

        UserResponse response = userMapper.toResponse(user);

        assertThat(response).isNotNull();
        assertThat(response.getRoles()).isNull();
    }

    @Test
    void toResponse_ShouldHandleEmptyRoles() {
        user.setRoles(Set.of());

        UserResponse response = userMapper.toResponse(user);

        assertThat(response).isNotNull();
        assertThat(response.getRoles()).isEmpty();
    }

    @Test
    void toResponse_ShouldMapSingleRole() {
        user.setRoles(Set.of(employeeRole));

        UserResponse response = userMapper.toResponse(user);

        assertThat(response.getRoles()).isNotNull();
        assertThat(response.getRoles()).hasSize(1);
        assertThat(response.getRoles()).contains("ROLE_EMPLOYEE");
    }

    @Test
    void rolesToStringSet_ShouldHandleNullInput() {
        Set<String> result = userMapper.rolesToStringSet(null);

        assertThat(result).isNull();
    }

    @Test
    void rolesToStringSet_ShouldHandleEmptySet() {
        Set<String> result = userMapper.rolesToStringSet(Set.of());

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    void rolesToStringSet_ShouldConvertRolesToStrings() {
        Set<Role> roles = Set.of(employeeRole, managerRole);

        Set<String> result = userMapper.rolesToStringSet(roles);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).contains("ROLE_EMPLOYEE", "ROLE_MANAGER");
    }

    @Test
    void toResponse_ShouldHandleAllUserFlags() {

        UserResponse response = userMapper.toResponse(user);

        assertThat(response).isNotNull();
        assertThat(response.getEnabled()).isFalse();
    }

    @Test
    void toResponse_ShouldNotIncludePassword() {
        UserResponse response = userMapper.toResponse(user);

        assertThat(response).isNotNull();
        assertThat(response.toString()).doesNotContain("password");
        assertThat(response.toString()).doesNotContain("encodedPassword");
    }
}
