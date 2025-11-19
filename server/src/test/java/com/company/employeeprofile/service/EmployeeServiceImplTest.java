package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.request.EmployeeCreateRequest;
import com.company.employeeprofile.dto.request.EmployeeUpdateRequest;
import com.company.employeeprofile.dto.response.EmployeeDetailResponse;
import com.company.employeeprofile.dto.response.EmployeeResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import com.company.employeeprofile.entity.User;
import com.company.employeeprofile.exception.AccessDeniedException;
import com.company.employeeprofile.exception.DuplicateResourceException;
import com.company.employeeprofile.exception.EntityNotFoundException;
import com.company.employeeprofile.mapper.EmployeeMapper;
import com.company.employeeprofile.repository.EmployeeRepository;
import com.company.employeeprofile.repository.UserRepository;
import com.company.employeeprofile.security.SecurityUtils;
import com.company.employeeprofile.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Tests")
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private User user;
    private Employee employee;
    private Employee manager;
    private EmployeeCreateRequest createRequest;
    private EmployeeUpdateRequest updateRequest;
    private EmployeeDetailResponse detailResponse;
    private EmployeeResponse employeeResponse;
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
                .password("password")
                .roles(roles)
                .build();

        employee = Employee.builder()
                .id(1L)
                .user(user)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .department("IT")
                .jobTitle("Developer")
                .hireDate(LocalDate.now())
                .build();

        user.setEmployee(employee);

        manager = Employee.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Manager")
                .email("manager@example.com")
                .build();

        createRequest = EmployeeCreateRequest.builder()
                .userId(1L)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .department("IT")
                .jobTitle("Developer")
                .hireDate(LocalDate.now())
                .build();

        updateRequest = EmployeeUpdateRequest.builder()
                .firstName("John")
                .lastName("Doe Updated")
                .email("test@example.com")
                .department("IT")
                .build();

        detailResponse = EmployeeDetailResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .build();

        employeeResponse = EmployeeResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .build();
    }

    @Nested
    @DisplayName("Get Employee By ID Tests")
    class GetEmployeeByIdTests {

        @Test
        @DisplayName("Should get employee as admin")
        void shouldGetEmployeeAsAdmin() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("admin"));
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(true);
                
                User adminUser = User.builder()
                        .id(2L)
                        .username("admin")
                        .email("admin@example.com")
                        .build();
                
                when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
                when(employeeRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(employee));
                when(employeeMapper.toDetailResponse(any())).thenReturn(detailResponse);

                EmployeeDetailResponse response = employeeService.getEmployeeById(1L);

                assertThat(response).isNotNull();
                assertThat(response.getId()).isEqualTo(1L);
            }
        }

        @Test
        @DisplayName("Should get own employee profile")
        void shouldGetOwnProfile() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(false);
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(employeeRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(employee));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
                when(employeeMapper.toDetailResponse(any())).thenReturn(detailResponse);

                EmployeeDetailResponse response = employeeService.getEmployeeById(1L);

                assertThat(response).isNotNull();
            }
        }

        @Test
        @DisplayName("Should throw exception when employee not found")
        void shouldThrowExceptionWhenNotFound() {
            when(employeeRepository.findByIdWithDetails(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.getEmployeeById(999L))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Employee");
        }

        @Test
        @DisplayName("Should throw exception when access denied")
        void shouldThrowExceptionWhenAccessDenied() {
            Employee otherEmployee = Employee.builder()
                    .id(3L)
                    .firstName("Other")
                    .lastName("Employee")
                    .build();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(false);
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_MANAGER")).thenReturn(false);
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_COWORKER")).thenReturn(false);
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(employeeRepository.findByIdWithDetails(3L)).thenReturn(Optional.of(otherEmployee));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

                assertThatThrownBy(() -> employeeService.getEmployeeById(3L))
                        .isInstanceOf(AccessDeniedException.class);
            }
        }
    }

    @Nested
    @DisplayName("Update Employee Tests")
    class UpdateEmployeeTests {

        @Test
        @DisplayName("Should update employee as admin")
        void shouldUpdateEmployeeAsAdmin() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("admin"));
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(true);
                
                User adminUser = User.builder()
                        .id(2L)
                        .username("admin")
                        .email("admin@example.com")
                        .build();
                
                when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
                when(employeeRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(employee));
                when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
                when(employeeMapper.toDetailResponse(any())).thenReturn(detailResponse);
                doNothing().when(employeeMapper).updateEntityFromRequest(any(), any());

                EmployeeDetailResponse response = employeeService.updateEmployee(1L, updateRequest);

                assertThat(response).isNotNull();
                verify(employeeRepository).save(any(Employee.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when updating with duplicate email")
        void shouldThrowExceptionWhenDuplicateEmail() {
            updateRequest.setEmail("other@example.com");

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(true);
                when(employeeRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(employee));
                when(employeeRepository.existsByEmail("other@example.com")).thenReturn(true);

                assertThatThrownBy(() -> employeeService.updateEmployee(1L, updateRequest))
                        .isInstanceOf(DuplicateResourceException.class)
                        .hasMessageContaining("email");
            }
        }

        @Test
        @DisplayName("Should throw exception when employee is own manager")
        void shouldThrowExceptionWhenSelfManager() {
            updateRequest.setManagerId(1L);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(true);
                when(employeeRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(employee));
                doNothing().when(employeeMapper).updateEntityFromRequest(any(), any());

                assertThatThrownBy(() -> employeeService.updateEmployee(1L, updateRequest))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessageContaining("cannot be their own manager");
            }
        }

        @Test
        @DisplayName("Should update employee with new manager")
        void shouldUpdateEmployeeWithManager() {
            updateRequest.setManagerId(2L);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("admin"));
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(true);
                
                User adminUser = User.builder()
                        .id(3L)
                        .username("admin")
                        .email("admin@example.com")
                        .build();
                
                when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
                when(employeeRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(employee));
                when(employeeRepository.findById(2L)).thenReturn(Optional.of(manager));
                when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
                when(employeeMapper.toDetailResponse(any())).thenReturn(detailResponse);
                doNothing().when(employeeMapper).updateEntityFromRequest(any(), any());

                employeeService.updateEmployee(1L, updateRequest);

                verify(employeeRepository).findById(2L);
                verify(employeeRepository).save(any(Employee.class));
            }
        }
    }

    @Nested
    @DisplayName("Delete Employee Tests")
    class DeleteEmployeeTests {

        @Test
        @DisplayName("Should delete employee as manager")
        void shouldDeleteEmployeeAsManager() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_MANAGER")).thenReturn(true);
                when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
                when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

                employeeService.deleteEmployee(1L);

                verify(employeeRepository).save(any(Employee.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when not manager or admin")
        void shouldThrowExceptionWhenNotAuthorized() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_MANAGER")).thenReturn(false);
                mockedSecurityUtils.when(() -> SecurityUtils.hasRole("ROLE_ADMIN")).thenReturn(false);
                when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

                assertThatThrownBy(() -> employeeService.deleteEmployee(1L))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("Only managers");
            }
        }
    }

    @Nested
    @DisplayName("Get All Employees Tests")
    class GetAllEmployeesTests {

        @Test
        @DisplayName("Should get all employees with pagination")
        void shouldGetAllEmployees() {
            Page<Employee> employeePage = new PageImpl<>(List.of(employee));
            when(employeeRepository.findAll(any(Pageable.class))).thenReturn(employeePage);
            when(employeeMapper.toResponse(any(Employee.class))).thenReturn(employeeResponse);

            PagedResponse<EmployeeResponse> response = employeeService.getAllEmployees(0, 10);

            assertThat(response).isNotNull();
            assertThat(response.getContent()).hasSize(1);
            assertThat(response.getTotalElements()).isEqualTo(1L);
            assertThat(response.getPage()).isZero();
        }
    }

    @Nested
    @DisplayName("Search Employees Tests")
    class SearchEmployeesTests {

        @Test
        @DisplayName("Should search employees by keyword")
        void shouldSearchEmployees() {
            Page<Employee> employeePage = new PageImpl<>(List.of(employee));
            when(employeeRepository.searchEmployees(eq("John"), any(Pageable.class))).thenReturn(employeePage);
            when(employeeMapper.toResponse(any(Employee.class))).thenReturn(employeeResponse);

            PagedResponse<EmployeeResponse> response = employeeService.searchEmployees("John", 0, 10);

            assertThat(response).isNotNull();
            assertThat(response.getContent()).hasSize(1);
            verify(employeeRepository).searchEmployees(eq("John"), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("Get Employees By Department Tests")
    class GetEmployeesByDepartmentTests {

        @Test
        @DisplayName("Should get employees by department")
        void shouldGetEmployeesByDepartment() {
            Page<Employee> employeePage = new PageImpl<>(List.of(employee));
            when(employeeRepository.findByDepartment(eq("IT"), any(Pageable.class))).thenReturn(employeePage);
            when(employeeMapper.toResponse(any(Employee.class))).thenReturn(employeeResponse);

            PagedResponse<EmployeeResponse> response = employeeService.getEmployeesByDepartment("IT", 0, 10);

            assertThat(response).isNotNull();
            assertThat(response.getContent()).hasSize(1);
            verify(employeeRepository).findByDepartment(eq("IT"), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("Get Subordinates Tests")
    class GetSubordinatesTests {

        @Test
        @DisplayName("Should get subordinates for manager")
        void shouldGetSubordinates() {
            when(employeeRepository.findById(2L)).thenReturn(Optional.of(manager));
            when(employeeRepository.findByManagerId(2L)).thenReturn(List.of(employee));
            when(employeeMapper.toResponse(any(Employee.class))).thenReturn(employeeResponse);

            List<EmployeeResponse> subordinates = employeeService.getSubordinates(2L);

            assertThat(subordinates).hasSize(1);
            verify(employeeRepository).findByManagerId(2L);
        }

        @Test
        @DisplayName("Should throw exception when manager not found")
        void shouldThrowExceptionWhenManagerNotFound() {
            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.getSubordinates(999L))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Manager");
        }
    }
}
