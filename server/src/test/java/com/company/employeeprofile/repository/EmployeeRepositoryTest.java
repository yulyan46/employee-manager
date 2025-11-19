package com.company.employeeprofile.repository;

import com.company.employeeprofile.config.TestJpaAuditingConfig;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import com.company.employeeprofile.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestJpaAuditingConfig.class)
@DisplayName("EmployeeRepository Tests")
class EmployeeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User user1;
    private User user2;
    private Employee employee1;
    private Employee employee2;
    private Employee manager;
    private Role employeeRole;

    @BeforeEach
    void setUp() {
        // Check if role already exists to avoid duplicate key violations across test methods
        Optional<Role> existingRole = roleRepository.findByName(RoleName.ROLE_EMPLOYEE);
        if (existingRole.isPresent()) {
            employeeRole = existingRole.get();
        } else {
            employeeRole = Role.builder()
                    .name(RoleName.ROLE_EMPLOYEE)
                    .build();
            entityManager.persist(employeeRole);
        }

        Set<Role> roles = new HashSet<>();
        roles.add(employeeRole);

        user1 = User.builder()
                .username("testuser1")
                .email("test1@example.com")
                .password("password")
                .roles(roles)
                .build();
        entityManager.persist(user1);

        user2 = User.builder()
                .username("testuser2")
                .email("test2@example.com")
                .password("password")
                .roles(roles)
                .build();
        entityManager.persist(user2);

        // Create user for manager
        User managerUser = User.builder()
                .username("manager")
                .email("manager@example.com")
                .password("password")
                .roles(roles)
                .build();
        entityManager.persist(managerUser);

        manager = Employee.builder()
                .user(managerUser)
                .firstName("Jane")
                .lastName("Manager")
                .email("manager@example.com")
                .department("IT")
                .jobTitle("Manager")
                .hireDate(LocalDate.now().minusYears(5))
                .build();
        entityManager.persist(manager);

        employee1 = Employee.builder()
                .user(user1)
                .firstName("John")
                .lastName("Doe")
                .email("test1@example.com")
                .department("IT")
                .jobTitle("Developer")
                .hireDate(LocalDate.now())
                .manager(manager)
                .build();
        entityManager.persist(employee1);

        employee2 = Employee.builder()
                .user(user2)
                .firstName("Alice")
                .lastName("Smith")
                .email("test2@example.com")
                .department("HR")
                .jobTitle("HR Specialist")
                .hireDate(LocalDate.now().minusYears(1))
                .manager(manager)
                .build();
        entityManager.persist(employee2);

        entityManager.flush();
    }

    @Nested
    @DisplayName("Find By User ID Tests")
    class FindByUserIdTests {

        @Test
        @DisplayName("Should find employee by user ID")
        void shouldFindEmployeeByUserId() {
            Optional<Employee> found = employeeRepository.findByUserId(user1.getId());

            assertThat(found).isPresent();
            assertThat(found.get().getFirstName()).isEqualTo("John");
            assertThat(found.get().getUser().getUsername()).isEqualTo("testuser1");
        }

        @Test
        @DisplayName("Should return empty when user ID not found")
        void shouldReturnEmptyWhenUserIdNotFound() {
            Optional<Employee> found = employeeRepository.findByUserId(999L);

            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find By Email Tests")
    class FindByEmailTests {

        @Test
        @DisplayName("Should find employee by email")
        void shouldFindEmployeeByEmail() {
            Optional<Employee> found = employeeRepository.findByEmail("test1@example.com");

            assertThat(found).isPresent();
            assertThat(found.get().getFirstName()).isEqualTo("John");
        }

        @Test
        @DisplayName("Should return empty when email not found")
        void shouldReturnEmptyWhenEmailNotFound() {
            Optional<Employee> found = employeeRepository.findByEmail("notfound@example.com");

            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("Exists By Email Tests")
    class ExistsByEmailTests {

        @Test
        @DisplayName("Should return true when email exists")
        void shouldReturnTrueWhenEmailExists() {
            Boolean exists = employeeRepository.existsByEmail("test1@example.com");

            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("Should return false when email does not exist")
        void shouldReturnFalseWhenEmailDoesNotExist() {
            Boolean exists = employeeRepository.existsByEmail("notfound@example.com");

            assertThat(exists).isFalse();
        }
    }

    @Nested
    @DisplayName("Find By Manager ID Tests")
    class FindByManagerIdTests {

        @Test
        @DisplayName("Should find subordinates by manager ID")
        void shouldFindSubordinatesByManagerId() {
            List<Employee> subordinates = employeeRepository.findByManagerId(manager.getId());

            assertThat(subordinates).hasSize(2);
            assertThat(subordinates).extracting(Employee::getFirstName)
                    .containsExactlyInAnyOrder("John", "Alice");
        }

        @Test
        @DisplayName("Should return empty list when manager has no subordinates")
        void shouldReturnEmptyListWhenNoSubordinates() {
            List<Employee> subordinates = employeeRepository.findByManagerId(employee1.getId());

            assertThat(subordinates).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find By Department Tests")
    class FindByDepartmentTests {

        @Test
        @DisplayName("Should find employees by department")
        void shouldFindEmployeesByDepartment() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.findByDepartment("IT", pageable);

            assertThat(page.getContent()).hasSize(2);
            assertThat(page.getTotalElements()).isEqualTo(2);
            assertThat(page.getContent()).extracting(Employee::getDepartment)
                    .containsOnly("IT");
        }

        @Test
        @DisplayName("Should return empty page when department not found")
        void shouldReturnEmptyPageWhenDepartmentNotFound() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.findByDepartment("Finance", pageable);

            assertThat(page.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Search Employees Tests")
    class SearchEmployeesTests {

        @Test
        @DisplayName("Should search employees by first name")
        void shouldSearchByFirstName() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.searchEmployees("John", pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getFirstName()).isEqualTo("John");
        }

        @Test
        @DisplayName("Should search employees by last name")
        void shouldSearchByLastName() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.searchEmployees("Smith", pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getLastName()).isEqualTo("Smith");
        }

        @Test
        @DisplayName("Should search employees by email")
        void shouldSearchByEmail() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.searchEmployees("test1", pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getEmail()).contains("test1");
        }

        @Test
        @DisplayName("Should search employees by department")
        void shouldSearchByDepartment() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.searchEmployees("IT", pageable);

            assertThat(page.getContent()).hasSize(2);
        }

        @Test
        @DisplayName("Should search employees by job title")
        void shouldSearchByJobTitle() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.searchEmployees("Developer", pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getJobTitle()).isEqualTo("Developer");
        }

        @Test
        @DisplayName("Should be case insensitive")
        void shouldBeCaseInsensitive() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.searchEmployees("JOHN", pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getFirstName()).isEqualTo("John");
        }

        @Test
        @DisplayName("Should return empty page when no match")
        void shouldReturnEmptyPageWhenNoMatch() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = employeeRepository.searchEmployees("NonExistent", pageable);

            assertThat(page.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find By ID With Details Tests")
    class FindByIdWithDetailsTests {

        @Test
        @DisplayName("Should find employee with user and roles")
        void shouldFindEmployeeWithDetails() {
            Optional<Employee> found = employeeRepository.findByIdWithDetails(employee1.getId());

            assertThat(found).isPresent();
            assertThat(found.get().getUser()).isNotNull();
            assertThat(found.get().getUser().getRoles()).isNotEmpty();
            assertThat(found.get().getManager()).isNotNull();
        }

        @Test
        @DisplayName("Should return empty when ID not found")
        void shouldReturnEmptyWhenIdNotFound() {
            Optional<Employee> found = employeeRepository.findByIdWithDetails(999L);

            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("CRUD Operations Tests")
    class CrudOperationsTests {

        @Test
        @DisplayName("Should save new employee")
        void shouldSaveNewEmployee() {
            Employee newEmployee = Employee.builder()
                    .firstName("Bob")
                    .lastName("Brown")
                    .email("bob@example.com")
                    .department("Finance")
                    .jobTitle("Analyst")
                    .hireDate(LocalDate.now())
                    .build();

            Employee saved = employeeRepository.save(newEmployee);

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getFirstName()).isEqualTo("Bob");
        }

        @Test
        @DisplayName("Should update existing employee")
        void shouldUpdateExistingEmployee() {
            employee1.setJobTitle("Senior Developer");
            Employee updated = employeeRepository.save(employee1);

            assertThat(updated.getJobTitle()).isEqualTo("Senior Developer");
        }

        @Test
        @DisplayName("Should delete employee")
        void shouldDeleteEmployee() {
            Long id = employee1.getId();
            employeeRepository.delete(employee1);
            entityManager.flush();

            Optional<Employee> found = employeeRepository.findById(id);
            assertThat(found).isEmpty();
        }
    }
}
