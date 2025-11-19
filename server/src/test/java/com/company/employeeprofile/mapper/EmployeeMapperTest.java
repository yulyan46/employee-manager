package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.request.EmployeeCreateRequest;
import com.company.employeeprofile.dto.request.EmployeeUpdateRequest;
import com.company.employeeprofile.dto.response.EmployeeDetailResponse;
import com.company.employeeprofile.dto.response.EmployeeResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnableAutoConfiguration(exclude = FlywayAutoConfiguration.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver"
})
class EmployeeMapperTest {

    @Autowired
    private EmployeeMapper employeeMapper;

    private Employee employee;
    private Employee manager;
    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("johndoe")
                .email("john.doe@example.com")
                .build();

        manager = Employee.builder()
                .id(100L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .build();

        employee = Employee.builder()
                .id(1L)
                .user(user)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .department("Engineering")
                .jobTitle("Software Engineer")
                .hireDate(LocalDate.of(2020, 1, 1))
                .manager(manager)
                .build();
    }

    @Test
    void toResponse_ShouldMapEmployeeToEmployeeResponse() {
        EmployeeResponse response = employeeMapper.toResponse(employee);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("John");
        assertThat(response.getLastName()).isEqualTo("Doe");
        assertThat(response.getFullName()).isEqualTo("John Doe");
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getPhoneNumber()).isEqualTo("+1234567890");
        assertThat(response.getDepartment()).isEqualTo("Engineering");
        assertThat(response.getJobTitle()).isEqualTo("Software Engineer");
        assertThat(response.getHireDate()).isEqualTo(LocalDate.of(2020, 1, 1));
        assertThat(response.getManagerId()).isEqualTo(100L);
        assertThat(response.getManagerName()).isEqualTo("Jane Smith");
    }

    @Test
    void toResponse_ShouldHandleNullManager() {
        employee.setManager(null);

        EmployeeResponse response = employeeMapper.toResponse(employee);

        assertThat(response).isNotNull();
        assertThat(response.getManagerId()).isNull();
        assertThat(response.getManagerName()).isNull();
    }

    @Test
    void toDetailResponse_ShouldMapEmployeeToEmployeeDetailResponse() {
        EmployeeDetailResponse response = employeeMapper.toDetailResponse(employee);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("John");
        assertThat(response.getLastName()).isEqualTo("Doe");
        assertThat(response.getFullName()).isEqualTo("John Doe");
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getPhoneNumber()).isEqualTo("+1234567890");
        assertThat(response.getDepartment()).isEqualTo("Engineering");
        assertThat(response.getJobTitle()).isEqualTo("Software Engineer");
        assertThat(response.getHireDate()).isEqualTo(LocalDate.of(2020, 1, 1));
        assertThat(response.getManagerId()).isEqualTo(100L);
        assertThat(response.getManagerName()).isEqualTo("Jane Smith");
    }

    @Test
    void toDetailResponse_ShouldHandleNullManager() {
        employee.setManager(null);

        EmployeeDetailResponse response = employeeMapper.toDetailResponse(employee);

        assertThat(response).isNotNull();
        assertThat(response.getManagerId()).isNull();
        assertThat(response.getManagerName()).isNull();
    }

    @Test
    void toDetailResponse_ShouldHandleNullUser() {
        employee.setUser(null);

        EmployeeDetailResponse response = employeeMapper.toDetailResponse(employee);

        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isNull();
    }

    @Test
    void toEntity_ShouldMapEmployeeCreateRequestToEmployee() {
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .firstName("Alice")
                .lastName("Johnson")
                .email("alice.johnson@example.com")
                .phoneNumber("+9876543210")
                .department("HR")
                .jobTitle("HR Manager")
                .hireDate(LocalDate.of(2021, 6, 1))
                .build();

        Employee entity = employeeMapper.toEntity(request);

        assertThat(entity).isNotNull();
        assertThat(entity.getFirstName()).isEqualTo("Alice");
        assertThat(entity.getLastName()).isEqualTo("Johnson");
        assertThat(entity.getEmail()).isEqualTo("alice.johnson@example.com");
        assertThat(entity.getPhoneNumber()).isEqualTo("+9876543210");
        assertThat(entity.getDepartment()).isEqualTo("HR");
        assertThat(entity.getJobTitle()).isEqualTo("HR Manager");
        assertThat(entity.getHireDate()).isEqualTo(LocalDate.of(2021, 6, 1));
        assertThat(entity.getId()).isNull();
        assertThat(entity.getUser()).isNull();
        assertThat(entity.getManager()).isNull();
    }

    @Test
    void updateEntityFromRequest_ShouldUpdateEmployeeFields() {
        EmployeeUpdateRequest request = EmployeeUpdateRequest.builder()
                .firstName("Johnny")
                .phoneNumber("+1111111111")
                .department("Product")
                .jobTitle("Senior Software Engineer")
                .build();

        employeeMapper.updateEntityFromRequest(request, employee);

        assertThat(employee.getFirstName()).isEqualTo("Johnny");
        assertThat(employee.getPhoneNumber()).isEqualTo("+1111111111");
        assertThat(employee.getDepartment()).isEqualTo("Product");
        assertThat(employee.getJobTitle()).isEqualTo("Senior Software Engineer");
        assertThat(employee.getLastName()).isEqualTo("Doe");
        assertThat(employee.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void updateEntityFromRequest_ShouldIgnoreNullFields() {
        EmployeeUpdateRequest request = EmployeeUpdateRequest.builder()
                .firstName("Johnny")
                .phoneNumber(null)
                .build();

        String originalPhoneNumber = employee.getPhoneNumber();
        employeeMapper.updateEntityFromRequest(request, employee);

        assertThat(employee.getFirstName()).isEqualTo("Johnny");
        assertThat(employee.getPhoneNumber()).isEqualTo(originalPhoneNumber);
    }

    @Test
    void getFullName_ShouldCombineFirstAndLastName() {
        Employee emp = Employee.builder()
                .firstName("Test")
                .lastName("User")
                .build();

        assertThat(emp.getFullName()).isEqualTo("Test User");
    }
}
