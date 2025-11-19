package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.request.AbsenceApprovalRequest;
import com.company.employeeprofile.dto.request.AbsenceCreateRequest;
import com.company.employeeprofile.dto.response.AbsenceResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.entity.*;
import com.company.employeeprofile.exception.AccessDeniedException;
import com.company.employeeprofile.exception.BusinessValidationException;
import com.company.employeeprofile.exception.EntityNotFoundException;
import com.company.employeeprofile.mapper.AbsenceMapper;
import com.company.employeeprofile.repository.AbsenceRepository;
import com.company.employeeprofile.repository.EmployeeRepository;
import com.company.employeeprofile.repository.UserRepository;
import com.company.employeeprofile.security.SecurityUtils;
import com.company.employeeprofile.service.impl.AbsenceServiceImpl;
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
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AbsenceService Tests")
class AbsenceServiceImplTest {

    @Mock
    private AbsenceRepository absenceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AbsenceMapper absenceMapper;

    @InjectMocks
    private AbsenceServiceImpl absenceService;

    private User currentUser;
    private Employee currentEmployee;
    private Employee subordinateEmployee;
    private Absence absence;
    private AbsenceCreateRequest createRequest;
    private AbsenceResponse absenceResponse;
    private Set<Role> employeeRoles;
    private Set<Role> managerRoles;

    @BeforeEach
    void setUp() {
        // Setup employee roles
        employeeRoles = new HashSet<>();
        Role employeeRole = new Role();
        employeeRole.setId(1L);
        employeeRole.setName(RoleName.ROLE_EMPLOYEE);
        employeeRoles.add(employeeRole);

        // Setup manager roles
        managerRoles = new HashSet<>();
        Role managerRole = new Role();
        managerRole.setId(2L);
        managerRole.setName(RoleName.ROLE_MANAGER);
        managerRoles.add(managerRole);
        managerRoles.add(employeeRole);

        // Setup current user and employee
        currentUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .roles(employeeRoles)
                .build();

        currentEmployee = Employee.builder()
                .id(1L)
                .user(currentUser)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .build();

        currentUser.setEmployee(currentEmployee);

        // Setup subordinate employee
        subordinateEmployee = Employee.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@example.com")
                .manager(currentEmployee)
                .build();

        // Setup absence
        absence = Absence.builder()
                .id(1L)
                .employee(currentEmployee)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(3))
                .absenceType(AbsenceType.VACATION)
                .reason("Family trip")
                .status(AbsenceStatus.PENDING)
                .build();

        // Setup create request
        createRequest = AbsenceCreateRequest.builder()
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(3))
                .absenceType(AbsenceType.VACATION)
                .reason("Family trip")
                .build();

        // Setup response
        absenceResponse = AbsenceResponse.builder()
                .id(1L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(3))
                .absenceType(AbsenceType.VACATION)
                .reason("Family trip")
                .status(AbsenceStatus.PENDING)
                .build();
    }

    @Nested
    @DisplayName("Create Absence Tests")
    class CreateAbsenceTests {

        @Test
        @DisplayName("Should create absence successfully")
        void shouldCreateAbsenceSuccessfully() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.findOverlappingAbsences(eq(1L), any(), any(), any())).thenReturn(List.of());
                when(absenceRepository.save(any(Absence.class))).thenReturn(absence);
                when(absenceMapper.toResponse(absence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.createAbsence(createRequest);

                // Then
                assertThat(result).isNotNull();
                assertThat(result.getId()).isEqualTo(1L);
                assertThat(result.getStatus()).isEqualTo(AbsenceStatus.PENDING);
                verify(absenceRepository).save(any(Absence.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when user not authenticated")
        void shouldThrowExceptionWhenUserNotAuthenticated() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.empty());

                // When/Then
                assertThatThrownBy(() -> absenceService.createAbsence(createRequest))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("User not authenticated");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());

                // When/Then
                assertThatThrownBy(() -> absenceService.createAbsence(createRequest))
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessage("User not found");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when employee profile not found")
        void shouldThrowExceptionWhenEmployeeProfileNotFound() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.empty());

                // When/Then
                assertThatThrownBy(() -> absenceService.createAbsence(createRequest))
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessage("Employee profile not found");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when start date is after end date")
        void shouldThrowExceptionWhenStartDateAfterEndDate() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                AbsenceCreateRequest invalidRequest = AbsenceCreateRequest.builder()
                        .startDate(LocalDate.now().plusDays(5))
                        .endDate(LocalDate.now().plusDays(1))
                        .absenceType(AbsenceType.VACATION)
                        .reason("Invalid dates")
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.createAbsence(invalidRequest))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessage("Start date must be before or equal to end date");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when absence overlaps with existing")
        void shouldThrowExceptionWhenAbsenceOverlaps() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Absence overlappingAbsence = Absence.builder()
                        .id(2L)
                        .employee(currentEmployee)
                        .startDate(LocalDate.now().plusDays(2))
                        .endDate(LocalDate.now().plusDays(4))
                        .status(AbsenceStatus.APPROVED)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.findOverlappingAbsences(eq(1L), any(), any(), any()))
                        .thenReturn(List.of(overlappingAbsence));

                // When/Then
                assertThatThrownBy(() -> absenceService.createAbsence(createRequest))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessage("Absence request overlaps with existing absence(s)");

                verify(absenceRepository, never()).save(any());
            }
        }
    }

    @Nested
    @DisplayName("Get Absence By ID Tests")
    class GetAbsenceByIdTests {

        @Test
        @DisplayName("Should get absence by ID as owner")
        void shouldGetAbsenceByIdAsOwner() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(absence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceMapper.toResponse(absence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.getAbsenceById(1L);

                // Then
                assertThat(result).isNotNull();
                assertThat(result.getId()).isEqualTo(1L);
                verify(absenceRepository).findById(1L);
            }
        }

        @Test
        @DisplayName("Should throw exception when absence not found")
        void shouldThrowExceptionWhenAbsenceNotFound() {
            // Given
            when(absenceRepository.findById(999L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> absenceService.getAbsenceById(999L))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Absence not found with ID: 999");
        }

        @Test
        @DisplayName("Should throw exception when user not authorized to view absence")
        void shouldThrowExceptionWhenNotAuthorized() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Employee otherEmployee = Employee.builder()
                        .id(3L)
                        .firstName("Other")
                        .lastName("Employee")
                        .email("other@example.com")
                        .build();

                Absence otherAbsence = Absence.builder()
                        .id(2L)
                        .employee(otherEmployee)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.PENDING)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(2L)).thenReturn(Optional.of(otherAbsence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.getAbsenceById(2L))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("You are not authorized to view this absence");
            }
        }

        @Test
        @DisplayName("Should get absence by ID as manager of employee")
        void shouldGetAbsenceByIdAsManager() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                User managerUser = User.builder()
                        .id(2L)
                        .username("manager")
                        .email("manager@example.com")
                        .roles(managerRoles)
                        .build();

                Employee managerEmployee = Employee.builder()
                        .id(2L)
                        .user(managerUser)
                        .firstName("Manager")
                        .lastName("User")
                        .email("manager@example.com")
                        .build();

                managerUser.setEmployee(managerEmployee);

                Employee subordinate = Employee.builder()
                        .id(3L)
                        .firstName("Sub")
                        .lastName("Ordinate")
                        .email("sub@example.com")
                        .manager(managerEmployee)
                        .build();

                Absence subordinateAbsence = Absence.builder()
                        .id(3L)
                        .employee(subordinate)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.PENDING)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("manager"));
                when(absenceRepository.findById(3L)).thenReturn(Optional.of(subordinateAbsence));
                when(userRepository.findByUsername("manager")).thenReturn(Optional.of(managerUser));
                when(employeeRepository.findByUserId(2L)).thenReturn(Optional.of(managerEmployee));
                when(absenceMapper.toResponse(subordinateAbsence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.getAbsenceById(3L);

                // Then
                assertThat(result).isNotNull();
                verify(absenceRepository).findById(3L);
            }
        }
    }

    @Nested
    @DisplayName("Get Absences By Employee Tests")
    class GetAbsencesByEmployeeTests {

        @Test
        @DisplayName("Should get absences by employee ID for self")
        void shouldGetAbsencesByEmployeeIdForSelf() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Page<Absence> absencePage = new PageImpl<>(List.of(absence));

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(employeeRepository.findById(1L)).thenReturn(Optional.of(currentEmployee));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.findByEmployeeId(eq(1L), any(Pageable.class))).thenReturn(absencePage);
                when(absenceMapper.toResponse(any(Absence.class))).thenReturn(absenceResponse);

                // When
                PagedResponse<AbsenceResponse> result = absenceService.getAbsencesByEmployee(1L, 0, 10);

                // Then
                assertThat(result).isNotNull();
                assertThat(result.getContent()).hasSize(1);
                assertThat(result.getTotalElements()).isEqualTo(1);
                verify(absenceRepository).findByEmployeeId(eq(1L), any(Pageable.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when employee not found")
        void shouldThrowExceptionWhenEmployeeNotFound() {
            // Given
            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> absenceService.getAbsencesByEmployee(999L, 0, 10))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Employee not found with ID: 999");
        }

        @Test
        @DisplayName("Should throw exception when not authorized to view employee absences")
        void shouldThrowExceptionWhenNotAuthorizedToViewEmployeeAbsences() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Employee otherEmployee = Employee.builder()
                        .id(3L)
                        .firstName("Other")
                        .lastName("Employee")
                        .email("other@example.com")
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(employeeRepository.findById(3L)).thenReturn(Optional.of(otherEmployee));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.getAbsencesByEmployee(3L, 0, 10))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("You are not authorized to view this employee's absences");
            }
        }
    }

    @Nested
    @DisplayName("Get Absences By Status Tests")
    class GetAbsencesByStatusTests {

        @Test
        @DisplayName("Should get absences by status")
        void shouldGetAbsencesByStatus() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Page<Absence> absencePage = new PageImpl<>(List.of(absence));

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.findByEmployeeIdAndStatus(eq(1L), eq(AbsenceStatus.PENDING), any(Pageable.class)))
                        .thenReturn(absencePage);
                when(absenceMapper.toResponse(any(Absence.class))).thenReturn(absenceResponse);

                // When
                PagedResponse<AbsenceResponse> result = absenceService.getAbsencesByStatus(AbsenceStatus.PENDING, 0, 10);

                // Then
                assertThat(result).isNotNull();
                assertThat(result.getContent()).hasSize(1);
                verify(absenceRepository).findByEmployeeIdAndStatus(eq(1L), eq(AbsenceStatus.PENDING), any(Pageable.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when user not authenticated")
        void shouldThrowExceptionWhenUserNotAuthenticated() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.empty());

                // When/Then
                assertThatThrownBy(() -> absenceService.getAbsencesByStatus(AbsenceStatus.PENDING, 0, 10))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("User not authenticated");
            }
        }
    }

    @Nested
    @DisplayName("Get Pending Absences For Subordinates Tests")
    class GetPendingAbsencesForSubordinatesTests {

        @Test
        @DisplayName("Should get pending absences for subordinates as manager")
        void shouldGetPendingAbsencesForSubordinates() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                User managerUser = User.builder()
                        .id(2L)
                        .username("manager")
                        .email("manager@example.com")
                        .roles(managerRoles)
                        .build();

                Employee managerEmployee = Employee.builder()
                        .id(2L)
                        .user(managerUser)
                        .firstName("Manager")
                        .lastName("User")
                        .email("manager@example.com")
                        .build();

                managerUser.setEmployee(managerEmployee);

                Page<Absence> absencePage = new PageImpl<>(List.of(absence));

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("manager"));
                when(userRepository.findByUsername("manager")).thenReturn(Optional.of(managerUser));
                when(employeeRepository.findByUserId(2L)).thenReturn(Optional.of(managerEmployee));
                when(absenceRepository.findPendingAbsencesForManager(eq(2L), eq(AbsenceStatus.PENDING), any(Pageable.class)))
                        .thenReturn(absencePage);
                when(absenceMapper.toResponse(any(Absence.class))).thenReturn(absenceResponse);

                // When
                PagedResponse<AbsenceResponse> result = absenceService.getPendingAbsencesForSubordinates(0, 10);

                // Then
                assertThat(result).isNotNull();
                assertThat(result.getContent()).hasSize(1);
                verify(absenceRepository).findPendingAbsencesForManager(eq(2L), eq(AbsenceStatus.PENDING), any(Pageable.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when user is not a manager")
        void shouldThrowExceptionWhenUserIsNotManager() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.getPendingAbsencesForSubordinates(0, 10))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("Only managers can view pending absences for subordinates");
            }
        }
    }

    @Nested
    @DisplayName("Approve Or Reject Absence Tests")
    class ApproveOrRejectAbsenceTests {

        @Test
        @DisplayName("Should approve absence as manager")
        void shouldApproveAbsenceAsManager() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                User managerUser = User.builder()
                        .id(2L)
                        .username("manager")
                        .email("manager@example.com")
                        .roles(managerRoles)
                        .build();

                Employee managerEmployee = Employee.builder()
                        .id(2L)
                        .user(managerUser)
                        .firstName("Manager")
                        .lastName("User")
                        .email("manager@example.com")
                        .build();

                managerUser.setEmployee(managerEmployee);

                // Set manager for subordinate
                subordinateEmployee.setManager(managerEmployee);

                Absence subordinateAbsence = Absence.builder()
                        .id(3L)
                        .employee(subordinateEmployee)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.PENDING)
                        .build();

                AbsenceApprovalRequest approvalRequest = AbsenceApprovalRequest.builder()
                        .approved(true)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("manager"));
                when(absenceRepository.findById(3L)).thenReturn(Optional.of(subordinateAbsence));
                when(userRepository.findByUsername("manager")).thenReturn(Optional.of(managerUser));
                when(employeeRepository.findByUserId(2L)).thenReturn(Optional.of(managerEmployee));
                when(absenceRepository.save(any(Absence.class))).thenReturn(subordinateAbsence);
                when(absenceMapper.toResponse(subordinateAbsence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.approveOrRejectAbsence(3L, approvalRequest);

                // Then
                assertThat(result).isNotNull();
                verify(absenceRepository).save(any(Absence.class));
            }
        }

        @Test
        @DisplayName("Should reject absence as manager")
        void shouldRejectAbsenceAsManager() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                User managerUser = User.builder()
                        .id(2L)
                        .username("manager")
                        .email("manager@example.com")
                        .roles(managerRoles)
                        .build();

                Employee managerEmployee = Employee.builder()
                        .id(2L)
                        .user(managerUser)
                        .firstName("Manager")
                        .lastName("User")
                        .email("manager@example.com")
                        .build();

                managerUser.setEmployee(managerEmployee);

                // Set manager for subordinate
                subordinateEmployee.setManager(managerEmployee);

                Absence subordinateAbsence = Absence.builder()
                        .id(3L)
                        .employee(subordinateEmployee)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.PENDING)
                        .build();

                AbsenceApprovalRequest approvalRequest = AbsenceApprovalRequest.builder()
                        .approved(false)
                        .rejectionReason("Not enough coverage")
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("manager"));
                when(absenceRepository.findById(3L)).thenReturn(Optional.of(subordinateAbsence));
                when(userRepository.findByUsername("manager")).thenReturn(Optional.of(managerUser));
                when(employeeRepository.findByUserId(2L)).thenReturn(Optional.of(managerEmployee));
                when(absenceRepository.save(any(Absence.class))).thenReturn(subordinateAbsence);
                when(absenceMapper.toResponse(subordinateAbsence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.approveOrRejectAbsence(3L, approvalRequest);

                // Then
                assertThat(result).isNotNull();
                verify(absenceRepository).save(any(Absence.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when user is not a manager")
        void shouldThrowExceptionWhenUserIsNotManager() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                AbsenceApprovalRequest approvalRequest = AbsenceApprovalRequest.builder()
                        .approved(true)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(absence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.approveOrRejectAbsence(1L, approvalRequest))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("Only managers can approve or reject absences");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when absence not for subordinate")
        void shouldThrowExceptionWhenAbsenceNotForSubordinate() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                User managerUser = User.builder()
                        .id(2L)
                        .username("manager")
                        .email("manager@example.com")
                        .roles(managerRoles)
                        .build();

                Employee managerEmployee = Employee.builder()
                        .id(2L)
                        .user(managerUser)
                        .firstName("Manager")
                        .lastName("User")
                        .email("manager@example.com")
                        .build();

                managerUser.setEmployee(managerEmployee);

                Employee otherEmployee = Employee.builder()
                        .id(4L)
                        .firstName("Other")
                        .lastName("Employee")
                        .email("other@example.com")
                        .build();

                Absence otherAbsence = Absence.builder()
                        .id(4L)
                        .employee(otherEmployee)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.PENDING)
                        .build();

                AbsenceApprovalRequest approvalRequest = AbsenceApprovalRequest.builder()
                        .approved(true)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("manager"));
                when(absenceRepository.findById(4L)).thenReturn(Optional.of(otherAbsence));
                when(userRepository.findByUsername("manager")).thenReturn(Optional.of(managerUser));
                when(employeeRepository.findByUserId(2L)).thenReturn(Optional.of(managerEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.approveOrRejectAbsence(4L, approvalRequest))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("You can only approve absences for your subordinates");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when absence is not pending")
        void shouldThrowExceptionWhenAbsenceNotPending() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                User managerUser = User.builder()
                        .id(2L)
                        .username("manager")
                        .email("manager@example.com")
                        .roles(managerRoles)
                        .build();

                Employee managerEmployee = Employee.builder()
                        .id(2L)
                        .user(managerUser)
                        .firstName("Manager")
                        .lastName("User")
                        .email("manager@example.com")
                        .build();

                managerUser.setEmployee(managerEmployee);

                Absence approvedAbsence = Absence.builder()
                        .id(3L)
                        .employee(subordinateEmployee)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.APPROVED)
                        .build();

                AbsenceApprovalRequest approvalRequest = AbsenceApprovalRequest.builder()
                        .approved(true)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("manager"));
                when(absenceRepository.findById(3L)).thenReturn(Optional.of(approvedAbsence));
                when(userRepository.findByUsername("manager")).thenReturn(Optional.of(managerUser));
                when(employeeRepository.findByUserId(2L)).thenReturn(Optional.of(managerEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.approveOrRejectAbsence(3L, approvalRequest))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessage("Only pending absences can be approved or rejected");

                verify(absenceRepository, never()).save(any());
            }
        }
    }

    @Nested
    @DisplayName("Cancel Absence Tests")
    class CancelAbsenceTests {

        @Test
        @DisplayName("Should cancel own pending absence")
        void shouldCancelOwnPendingAbsence() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(absence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.save(any(Absence.class))).thenReturn(absence);
                when(absenceMapper.toResponse(absence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.cancelAbsence(1L);

                // Then
                assertThat(result).isNotNull();
                verify(absenceRepository).save(any(Absence.class));
            }
        }

        @Test
        @DisplayName("Should cancel own approved absence")
        void shouldCancelOwnApprovedAbsence() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Absence approvedAbsence = Absence.builder()
                        .id(1L)
                        .employee(currentEmployee)
                        .startDate(LocalDate.now().plusDays(1))
                        .endDate(LocalDate.now().plusDays(3))
                        .status(AbsenceStatus.APPROVED)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(approvedAbsence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.save(any(Absence.class))).thenReturn(approvedAbsence);
                when(absenceMapper.toResponse(approvedAbsence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.cancelAbsence(1L);

                // Then
                assertThat(result).isNotNull();
                verify(absenceRepository).save(any(Absence.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when trying to cancel other's absence")
        void shouldThrowExceptionWhenCancellingOthersAbsence() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Employee otherEmployee = Employee.builder()
                        .id(3L)
                        .firstName("Other")
                        .lastName("Employee")
                        .email("other@example.com")
                        .build();

                Absence otherAbsence = Absence.builder()
                        .id(2L)
                        .employee(otherEmployee)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.PENDING)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(2L)).thenReturn(Optional.of(otherAbsence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.cancelAbsence(2L))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("You can only cancel your own absences");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when cancelling rejected absence")
        void shouldThrowExceptionWhenCancellingRejectedAbsence() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Absence rejectedAbsence = Absence.builder()
                        .id(1L)
                        .employee(currentEmployee)
                        .startDate(LocalDate.now().plusDays(1))
                        .endDate(LocalDate.now().plusDays(3))
                        .status(AbsenceStatus.REJECTED)
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(rejectedAbsence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.cancelAbsence(1L))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessage("Only pending or approved absences can be cancelled");

                verify(absenceRepository, never()).save(any());
            }
        }
    }

    @Nested
    @DisplayName("Update Absence Tests")
    class UpdateAbsenceTests {

        @Test
        @DisplayName("Should update own pending absence")
        void shouldUpdateOwnPendingAbsence() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                AbsenceCreateRequest updateRequest = AbsenceCreateRequest.builder()
                        .startDate(LocalDate.now().plusDays(2))
                        .endDate(LocalDate.now().plusDays(4))
                        .absenceType(AbsenceType.SICK_LEAVE)
                        .reason("Updated reason")
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(absence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.findOverlappingAbsences(eq(1L), any(), any(), any())).thenReturn(List.of());
                when(absenceRepository.save(any(Absence.class))).thenReturn(absence);
                when(absenceMapper.toResponse(absence)).thenReturn(absenceResponse);

                // When
                AbsenceResponse result = absenceService.updateAbsence(1L, updateRequest);

                // Then
                assertThat(result).isNotNull();
                verify(absenceRepository).save(any(Absence.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when trying to update other's absence")
        void shouldThrowExceptionWhenUpdatingOthersAbsence() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Employee otherEmployee = Employee.builder()
                        .id(3L)
                        .firstName("Other")
                        .lastName("Employee")
                        .email("other@example.com")
                        .build();

                Absence otherAbsence = Absence.builder()
                        .id(2L)
                        .employee(otherEmployee)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .status(AbsenceStatus.PENDING)
                        .build();

                AbsenceCreateRequest updateRequest = AbsenceCreateRequest.builder()
                        .startDate(LocalDate.now().plusDays(2))
                        .endDate(LocalDate.now().plusDays(4))
                        .absenceType(AbsenceType.SICK_LEAVE)
                        .reason("Updated reason")
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(2L)).thenReturn(Optional.of(otherAbsence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.updateAbsence(2L, updateRequest))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessage("You can only update your own absences");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when updating approved absence")
        void shouldThrowExceptionWhenUpdatingApprovedAbsence() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Absence approvedAbsence = Absence.builder()
                        .id(1L)
                        .employee(currentEmployee)
                        .startDate(LocalDate.now().plusDays(1))
                        .endDate(LocalDate.now().plusDays(3))
                        .status(AbsenceStatus.APPROVED)
                        .build();

                AbsenceCreateRequest updateRequest = AbsenceCreateRequest.builder()
                        .startDate(LocalDate.now().plusDays(2))
                        .endDate(LocalDate.now().plusDays(4))
                        .absenceType(AbsenceType.SICK_LEAVE)
                        .reason("Updated reason")
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(approvedAbsence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));

                // When/Then
                assertThatThrownBy(() -> absenceService.updateAbsence(1L, updateRequest))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessage("Only pending absences can be updated");

                verify(absenceRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when update causes overlap")
        void shouldThrowExceptionWhenUpdateCausesOverlap() {
            try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
                // Given
                Absence overlappingAbsence = Absence.builder()
                        .id(3L)
                        .employee(currentEmployee)
                        .startDate(LocalDate.now().plusDays(3))
                        .endDate(LocalDate.now().plusDays(5))
                        .status(AbsenceStatus.APPROVED)
                        .build();

                AbsenceCreateRequest updateRequest = AbsenceCreateRequest.builder()
                        .startDate(LocalDate.now().plusDays(2))
                        .endDate(LocalDate.now().plusDays(4))
                        .absenceType(AbsenceType.SICK_LEAVE)
                        .reason("Updated reason")
                        .build();

                securityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(absenceRepository.findById(1L)).thenReturn(Optional.of(absence));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(currentEmployee));
                when(absenceRepository.findOverlappingAbsences(eq(1L), any(), any(), any()))
                        .thenReturn(List.of(overlappingAbsence));

                // When/Then
                assertThatThrownBy(() -> absenceService.updateAbsence(1L, updateRequest))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessage("Absence request overlaps with existing absence(s)");

                verify(absenceRepository, never()).save(any());
            }
        }
    }
}
