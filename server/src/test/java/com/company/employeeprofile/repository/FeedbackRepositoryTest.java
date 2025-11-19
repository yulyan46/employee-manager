package com.company.employeeprofile.repository;

import com.company.employeeprofile.config.TestJpaAuditingConfig;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Feedback;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestJpaAuditingConfig.class)
@DisplayName("FeedbackRepository Tests")
class FeedbackRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FeedbackRepository feedbackRepository;

    private Employee employee1;
    private Employee employee2;
    private Employee employee3;
    private Feedback feedback1;
    private Feedback feedback2;
    private Feedback feedback3;

    @BeforeEach
    void setUp() {
        // Create users for employees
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

        User user3 = User.builder()
                .username("bob")
                .email("bob@example.com")
                .password("password")
                .build();
        entityManager.persist(user3);

        employee1 = Employee.builder()
                .user(user1)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .department("IT")
                .jobTitle("Developer")
                .hireDate(LocalDate.now())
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
                .build();
        entityManager.persist(employee2);

        employee3 = Employee.builder()
                .user(user3)
                .firstName("Bob")
                .lastName("Brown")
                .email("bob@example.com")
                .department("HR")
                .jobTitle("HR Specialist")
                .hireDate(LocalDate.now())
                .build();
        entityManager.persist(employee3);

        feedback1 = Feedback.builder()
                .fromEmployee(employee1)
                .toEmployee(employee2)
                .message("Great work!")
                .build();
        entityManager.persist(feedback1);

        feedback2 = Feedback.builder()
                .fromEmployee(employee3)
                .toEmployee(employee2)
                .message("Good collaboration")
                .build();
        entityManager.persist(feedback2);

        feedback3 = Feedback.builder()
                .fromEmployee(employee2)
                .toEmployee(employee1)
                .message("Excellent teamwork")
                .build();
        entityManager.persist(feedback3);

        entityManager.flush();
    }

    @Nested
    @DisplayName("Find By To Employee ID Tests")
    class FindByToEmployeeIdTests {

        @Test
        @DisplayName("Should find all feedback received by employee")
        void shouldFindFeedbackReceivedByEmployee() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = feedbackRepository.findByToEmployeeId(employee2.getId(), pageable);

            assertThat(page.getContent()).hasSize(2);
            assertThat(page.getTotalElements()).isEqualTo(2);
            assertThat(page.getContent()).allMatch(f -> f.getToEmployee().getId().equals(employee2.getId()));
        }

        @Test
        @DisplayName("Should return empty page when no feedback received")
        void shouldReturnEmptyPageWhenNoFeedbackReceived() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = feedbackRepository.findByToEmployeeId(employee3.getId(), pageable);

            assertThat(page.getContent()).isEmpty();
        }

        @Test
        @DisplayName("Should support pagination")
        void shouldSupportPagination() {
            Pageable pageable = PageRequest.of(0, 1);
            Page<Feedback> page = feedbackRepository.findByToEmployeeId(employee2.getId(), pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getTotalElements()).isEqualTo(2);
            assertThat(page.getTotalPages()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Find By From Employee ID Tests")
    class FindByFromEmployeeIdTests {

        @Test
        @DisplayName("Should find all feedback given by employee")
        void shouldFindFeedbackGivenByEmployee() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = feedbackRepository.findByFromEmployeeId(employee1.getId(), pageable);

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getContent().get(0).getFromEmployee().getId()).isEqualTo(employee1.getId());
        }

        @Test
        @DisplayName("Should return empty page when no feedback given")
        void shouldReturnEmptyPageWhenNoFeedbackGiven() {
            Employee newEmployee = Employee.builder()
                    .firstName("New")
                    .lastName("Employee")
                    .email("new@example.com")
                    .department("IT")
                    .jobTitle("Developer")
                    .hireDate(LocalDate.now())
                    .build();
            entityManager.persist(newEmployee);
            entityManager.flush();

            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = feedbackRepository.findByFromEmployeeId(newEmployee.getId(), pageable);

            assertThat(page.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Count By To Employee ID Tests")
    class CountByToEmployeeIdTests {

        @Test
        @DisplayName("Should count feedback received by employee")
        void shouldCountFeedbackReceivedByEmployee() {
            Long count = feedbackRepository.countByToEmployeeId(employee2.getId());

            assertThat(count).isEqualTo(2L);
        }

        @Test
        @DisplayName("Should return zero when no feedback received")
        void shouldReturnZeroWhenNoFeedbackReceived() {
            Long count = feedbackRepository.countByToEmployeeId(employee3.getId());

            assertThat(count).isEqualTo(0L);
        }
    }

    @Nested
    @DisplayName("Find By From And To Employee Tests")
    class FindByFromAndToEmployeeTests {

        @Test
        @DisplayName("Should find feedback between two employees")
        void shouldFindFeedbackBetweenEmployees() {
            List<Feedback> feedbacks = feedbackRepository.findByFromEmployeeIdAndToEmployeeId(
                    employee1.getId(),
                    employee2.getId()
            );

            assertThat(feedbacks).hasSize(1);
            assertThat(feedbacks.get(0).getFromEmployee().getId()).isEqualTo(employee1.getId());
            assertThat(feedbacks.get(0).getToEmployee().getId()).isEqualTo(employee2.getId());
        }

        @Test
        @DisplayName("Should return empty list when no feedback between employees")
        void shouldReturnEmptyListWhenNoFeedback() {
            List<Feedback> feedbacks = feedbackRepository.findByFromEmployeeIdAndToEmployeeId(
                    employee1.getId(),
                    employee3.getId()
            );

            assertThat(feedbacks).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find With Details Tests")
    class FindWithDetailsTests {

        @Test
        @DisplayName("Should find feedback with employee details")
        void shouldFindFeedbackWithDetails() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Feedback> page = feedbackRepository.findByToEmployeeIdWithDetails(employee2.getId(), pageable);

            assertThat(page.getContent()).hasSize(2);
            assertThat(page.getContent()).allMatch(f -> f.getFromEmployee() != null);
            assertThat(page.getContent()).allMatch(f -> f.getToEmployee() != null);
        }
    }

    @Nested
    @DisplayName("CRUD Operations Tests")
    class CrudOperationsTests {

        @Test
        @DisplayName("Should save new feedback")
        void shouldSaveNewFeedback() {
            Feedback newFeedback = Feedback.builder()
                    .fromEmployee(employee3)
                    .toEmployee(employee1)
                    .message("Great job!")
                    .build();

            Feedback saved = feedbackRepository.save(newFeedback);

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getMessage()).isEqualTo("Great job!");
        }

        @Test
        @DisplayName("Should update existing feedback")
        void shouldUpdateExistingFeedback() {
            feedback1.setMessage("Updated message");

            Feedback updated = feedbackRepository.save(feedback1);

            assertThat(updated.getMessage()).isEqualTo("Updated message");
        }

        @Test
        @DisplayName("Should delete feedback")
        void shouldDeleteFeedback() {
            Long id = feedback1.getId();
            feedbackRepository.delete(feedback1);
            entityManager.flush();

            assertThat(feedbackRepository.findById(id)).isEmpty();
        }
    }
}
