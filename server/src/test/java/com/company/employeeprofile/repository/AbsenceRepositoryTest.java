package com.company.employeeprofile.repository;

import com.company.employeeprofile.config.TestJpaAuditingConfig;
import com.company.employeeprofile.entity.*;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestJpaAuditingConfig.class)
@DisplayName("AbsenceRepository Tests")
class AbsenceRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AbsenceRepository absenceRepository;

    private Employee manager;
    private Employee employee1;
    private Employee employee2;
    private Absence absence1;
    private Absence absence2;
    private Absence absence3;

    @BeforeEach
    void setUp() {
        // Create users first
        User managerUser = User.builder()
                .username("manager")
                .email("manager@example.com")
                .password("password")
                .build();
        entityManager.persist(managerUser);

        User user1 = User.builder()
                .username("john")
                .email("john@example.com")
                .password("password")
                .build();
        entityManager.persist(user1);

        User user2 = User.builder()
                .username("alice")
                .email("alice@example.com")
                .password("password")
                .build();
        entityManager.persist(user2);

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
                .email("john@example.com")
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
                .email("alice@example.com")
                .department("IT")
                .jobTitle("Developer")
                .hireDate(LocalDate.now())
                .manager(manager)
                .build();
        entityManager.persist(employee2);

        absence1 = Absence.builder()
                .employee(employee1)
                .absenceType(AbsenceType.VACATION)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .reason("Family vacation")
                .status(AbsenceStatus.PENDING)
                .build();
        entityManager.persist(absence1);

        absence2 = Absence.builder()
                .employee(employee1)
                .absenceType(AbsenceType.SICK_LEAVE)
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusDays(12))
                .reason("Medical appointment")
                .status(AbsenceStatus.APPROVED)
                .build();
        entityManager.persist(absence2);

        absence3 = Absence.builder()
                .employee(employee2)
                .absenceType(AbsenceType.VACATION)
                .startDate(LocalDate.now().plusDays(7))
                .endDate(LocalDate.now().plusDays(14))
                .reason("Summer vacation")
                .status(AbsenceStatus.PENDING)
                .build();
        entityManager.persist(absence3);

        entityManager.flush();
    }

    @Nested
    @DisplayName("Find By Employee ID Tests")
    class FindByEmployeeIdTests {

        @Test
        @DisplayName("Should find all absences for employee")
        void shouldFindAbsencesForEmployee() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findByEmployeeId(employee1.getId(), pageable);

            assertThat(page.getContent()).hasSize(2);
            assertThat(page.getTotalElements()).isEqualTo(2);
            assertThat(page.getContent()).allMatch(a -> a.getEmployee().getId().equals(employee1.getId()));
        }

        @Test
        @DisplayName("Should return empty page when employee has no absences")
        void shouldReturnEmptyPageWhenNoAbsences() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findByEmployeeId(manager.getId(), pageable);

            assertThat(page.getContent()).isEmpty();
        }

        @Test
        @DisplayName("Should support pagination")
        void shouldSupportPagination() {
            Pageable pageable = PageRequest.of(0, 1);
            Page<Absence> page = absenceRepository.findByEmployeeId(employee1.getId(), pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getTotalElements()).isEqualTo(2);
            assertThat(page.getTotalPages()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Find By Employee And Status Tests")
    class FindByEmployeeAndStatusTests {

        @Test
        @DisplayName("Should find pending absences for employee")
        void shouldFindPendingAbsences() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findByEmployeeIdAndStatus(
                    employee1.getId(),
                    AbsenceStatus.PENDING,
                    pageable
            );

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getStatus()).isEqualTo(AbsenceStatus.PENDING);
        }

        @Test
        @DisplayName("Should find approved absences for employee")
        void shouldFindApprovedAbsences() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findByEmployeeIdAndStatus(
                    employee1.getId(),
                    AbsenceStatus.APPROVED,
                    pageable
            );

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getStatus()).isEqualTo(AbsenceStatus.APPROVED);
        }

        @Test
        @DisplayName("Should return empty when status not found")
        void shouldReturnEmptyWhenStatusNotFound() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findByEmployeeIdAndStatus(
                    employee1.getId(),
                    AbsenceStatus.REJECTED,
                    pageable
            );

            assertThat(page.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find Pending Absences For Manager Tests")
    class FindPendingAbsencesForManagerTests {

        @Test
        @DisplayName("Should find pending absences for manager's subordinates")
        void shouldFindPendingAbsencesForSubordinates() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findPendingAbsencesForManager(
                    manager.getId(),
                    AbsenceStatus.PENDING,
                    pageable
            );

            assertThat(page.getContent()).hasSize(2);
            assertThat(page.getContent()).allMatch(a -> a.getStatus().equals(AbsenceStatus.PENDING));
            assertThat(page.getContent()).allMatch(a -> 
                    a.getEmployee().getManager().getId().equals(manager.getId()));
        }

        @Test
        @DisplayName("Should return empty when manager has no pending absences")
        void shouldReturnEmptyWhenNoPendingAbsences() {
            Employee newManager = Employee.builder()
                    .firstName("New")
                    .lastName("Manager")
                    .email("newmanager@example.com")
                    .department("HR")
                    .jobTitle("Manager")
                    .hireDate(LocalDate.now())
                    .build();
            entityManager.persist(newManager);
            entityManager.flush();

            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findPendingAbsencesForManager(
                    newManager.getId(),
                    AbsenceStatus.PENDING,
                    pageable
            );

            assertThat(page.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find Overlapping Absences Tests")
    class FindOverlappingAbsencesTests {

        @Test
        @DisplayName("Should find overlapping absences - exact overlap")
        void shouldFindExactOverlap() {
            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(1),
                    LocalDate.now().plusDays(5),
                    List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED)
            );

            assertThat(overlapping).hasSize(1);
            assertThat(overlapping.get(0).getId()).isEqualTo(absence1.getId());
        }

        @Test
        @DisplayName("Should find overlapping absences - partial overlap at start")
        void shouldFindPartialOverlapAtStart() {
            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(0),
                    LocalDate.now().plusDays(2),
                    List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED)
            );

            assertThat(overlapping).hasSize(1);
        }

        @Test
        @DisplayName("Should find overlapping absences - partial overlap at end")
        void shouldFindPartialOverlapAtEnd() {
            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(4),
                    LocalDate.now().plusDays(8),
                    List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED)
            );

            assertThat(overlapping).hasSize(1);
        }

        @Test
        @DisplayName("Should find overlapping absences - contained within")
        void shouldFindContainedWithin() {
            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(2),
                    LocalDate.now().plusDays(3),
                    List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED)
            );

            assertThat(overlapping).hasSize(1);
        }

        @Test
        @DisplayName("Should find overlapping absences - contains range")
        void shouldFindContainsRange() {
            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(0),
                    LocalDate.now().plusDays(10),
                    List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED)
            );

            assertThat(overlapping).hasSize(2);
        }

        @Test
        @DisplayName("Should not find non-overlapping absences")
        void shouldNotFindNonOverlapping() {
            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(20),
                    LocalDate.now().plusDays(25),
                    List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED)
            );

            assertThat(overlapping).isEmpty();
        }

        @Test
        @DisplayName("Should filter by status")
        void shouldFilterByStatus() {
            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(1),
                    LocalDate.now().plusDays(5),
                    List.of(AbsenceStatus.PENDING)
            );

            assertThat(overlapping).hasSize(1);
            assertThat(overlapping.get(0).getStatus()).isEqualTo(AbsenceStatus.PENDING);
        }

        @Test
        @DisplayName("Should not include cancelled absences")
        void shouldNotIncludeCancelledAbsences() {
            absence1.setStatus(AbsenceStatus.CANCELLED);
            entityManager.persist(absence1);
            entityManager.flush();

            List<Absence> overlapping = absenceRepository.findOverlappingAbsences(
                    employee1.getId(),
                    LocalDate.now().plusDays(1),
                    LocalDate.now().plusDays(5),
                    List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED)
            );

            assertThat(overlapping).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find Absences In Date Range Tests")
    class FindAbsencesInDateRangeTests {

        @Test
        @DisplayName("Should find absences in date range")
        void shouldFindAbsencesInDateRange() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findAbsencesInDateRange(
                    LocalDate.now().plusDays(1),
                    LocalDate.now().plusDays(10),
                    pageable
            );

            assertThat(page.getContent()).hasSize(2);
        }

        @Test
        @DisplayName("Should return empty when no absences in range")
        void shouldReturnEmptyWhenNoAbsencesInRange() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findAbsencesInDateRange(
                    LocalDate.now().plusDays(100),
                    LocalDate.now().plusDays(200),
                    pageable
            );

            assertThat(page.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("CRUD Operations Tests")
    class CrudOperationsTests {

        @Test
        @DisplayName("Should save new absence")
        void shouldSaveNewAbsence() {
            Absence newAbsence = Absence.builder()
                    .employee(employee2)
                    .absenceType(AbsenceType.SICK_LEAVE)
                    .startDate(LocalDate.now().plusDays(20))
                    .endDate(LocalDate.now().plusDays(22))
                    .reason("Doctor appointment")
                    .status(AbsenceStatus.PENDING)
                    .build();

            Absence saved = absenceRepository.save(newAbsence);

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getAbsenceType()).isEqualTo(AbsenceType.SICK_LEAVE);
        }

        @Test
        @DisplayName("Should update existing absence")
        void shouldUpdateExistingAbsence() {
            absence1.setStatus(AbsenceStatus.APPROVED);
            absence1.setApprovedBy(manager);

            Absence updated = absenceRepository.save(absence1);

            assertThat(updated.getStatus()).isEqualTo(AbsenceStatus.APPROVED);
            assertThat(updated.getApprovedBy()).isEqualTo(manager);
        }

        @Test
        @DisplayName("Should delete absence")
        void shouldDeleteAbsence() {
            Long id = absence1.getId();
            absenceRepository.delete(absence1);
            entityManager.flush();

            assertThat(absenceRepository.findById(id)).isEmpty();
        }
    }

    @Nested
    @DisplayName("Absence Type Tests")
    class AbsenceTypeTests {

        @Test
        @DisplayName("Should save different absence types")
        void shouldSaveDifferentAbsenceTypes() {
            Absence vacation = Absence.builder()
                    .employee(employee1)
                    .absenceType(AbsenceType.VACATION)
                    .startDate(LocalDate.now().plusDays(30))
                    .endDate(LocalDate.now().plusDays(35))
                    .reason("Vacation")
                    .status(AbsenceStatus.PENDING)
                    .build();

            Absence sickLeave = Absence.builder()
                    .employee(employee1)
                    .absenceType(AbsenceType.SICK_LEAVE)
                    .startDate(LocalDate.now().plusDays(40))
                    .endDate(LocalDate.now().plusDays(42))
                    .reason("Sick")
                    .status(AbsenceStatus.PENDING)
                    .build();

            Absence personalLeave = Absence.builder()
                    .employee(employee1)
                    .absenceType(AbsenceType.PERSONAL_LEAVE)
                    .startDate(LocalDate.now().plusDays(50))
                    .endDate(LocalDate.now().plusDays(51))
                    .reason("Personal")
                    .status(AbsenceStatus.PENDING)
                    .build();

            absenceRepository.saveAll(List.of(vacation, sickLeave, personalLeave));
            entityManager.flush();

            Pageable pageable = PageRequest.of(0, 10);
            Page<Absence> page = absenceRepository.findByEmployeeId(employee1.getId(), pageable);

            assertThat(page.getContent()).hasSize(5);
        }
    }
}
