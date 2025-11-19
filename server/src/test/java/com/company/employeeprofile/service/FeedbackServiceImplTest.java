package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.request.FeedbackCreateRequest;
import com.company.employeeprofile.dto.response.FeedbackResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Feedback;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import com.company.employeeprofile.entity.User;
import com.company.employeeprofile.exception.AccessDeniedException;
import com.company.employeeprofile.exception.BusinessValidationException;
import com.company.employeeprofile.exception.EntityNotFoundException;
import com.company.employeeprofile.mapper.FeedbackMapper;
import com.company.employeeprofile.repository.EmployeeRepository;
import com.company.employeeprofile.repository.FeedbackRepository;
import com.company.employeeprofile.repository.UserRepository;
import com.company.employeeprofile.security.SecurityUtils;
import com.company.employeeprofile.service.impl.FeedbackServiceImpl;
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

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FeedbackService Tests")
class FeedbackServiceImplTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FeedbackMapper feedbackMapper;

    @InjectMocks
    private FeedbackServiceImpl feedbackService;

    private User currentUser;
    private Employee fromEmployee;
    private Employee toEmployee;
    private Feedback feedback;
    private FeedbackCreateRequest createRequest;
    private FeedbackResponse feedbackResponse;
    private Set<Role> roles;

    @BeforeEach
    void setUp() {
        roles = new HashSet<>();
        Role employeeRole = new Role();
        employeeRole.setId(1L);
        employeeRole.setName(RoleName.ROLE_EMPLOYEE);
        roles.add(employeeRole);

        currentUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .roles(roles)
                .build();

        fromEmployee = Employee.builder()
                .id(1L)
                .user(currentUser)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .build();

        currentUser.setEmployee(fromEmployee);

        toEmployee = Employee.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@example.com")
                .build();

        feedback = Feedback.builder()
                .id(1L)
                .fromEmployee(fromEmployee)
                .toEmployee(toEmployee)
                .message("Great work!")
                .build();

        createRequest = FeedbackCreateRequest.builder()
                .toEmployeeId(2L)
                .message("Great work!")
                .build();

        feedbackResponse = FeedbackResponse.builder()
                .id(1L)
                .message("Great work!")
                .build();
    }

    @Nested
    @DisplayName("Create Feedback Tests")
    class CreateFeedbackTests {

        @Test
        @DisplayName("Should successfully create feedback")
        void shouldCreateFeedback() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                when(employeeRepository.findById(2L)).thenReturn(Optional.of(toEmployee));
                when(feedbackRepository.save(any(Feedback.class))).thenReturn(feedback);
                when(feedbackMapper.toResponse(any())).thenReturn(feedbackResponse);

                FeedbackResponse response = feedbackService.createFeedback(createRequest);

                assertThat(response).isNotNull();
                assertThat(response.getMessage()).isEqualTo("Great work!");
                verify(feedbackRepository).save(any(Feedback.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when giving feedback to self")
        void shouldThrowExceptionWhenFeedbackToSelf() {
            createRequest.setToEmployeeId(1L);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                when(employeeRepository.findById(1L)).thenReturn(Optional.of(fromEmployee));

                assertThatThrownBy(() -> feedbackService.createFeedback(createRequest))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessageContaining("Cannot give feedback to yourself");

                verify(feedbackRepository, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw exception when user not authenticated")
        void shouldThrowExceptionWhenNotAuthenticated() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.empty());

                assertThatThrownBy(() -> feedbackService.createFeedback(createRequest))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("not authenticated");
            }
        }

        @Test
        @DisplayName("Should throw exception when recipient employee not found")
        void shouldThrowExceptionWhenRecipientNotFound() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                when(employeeRepository.findById(2L)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> feedbackService.createFeedback(createRequest))
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessageContaining("Recipient employee not found");
            }
        }
    }

    @Nested
    @DisplayName("Get Feedback By ID Tests")
    class GetFeedbackByIdTests {

        @Test
        @DisplayName("Should get feedback as recipient")
        void shouldGetFeedbackAsRecipient() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(feedbackRepository.findById(1L)).thenReturn(Optional.of(feedback));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(toEmployee));
                when(feedbackMapper.toResponse(any())).thenReturn(feedbackResponse);

                feedback.setToEmployee(toEmployee);
                toEmployee.setId(1L);

                FeedbackResponse response = feedbackService.getFeedbackById(1L);

                assertThat(response).isNotNull();
            }
        }

        @Test
        @DisplayName("Should throw exception when feedback not found")
        void shouldThrowExceptionWhenFeedbackNotFound() {
            when(feedbackRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> feedbackService.getFeedbackById(999L))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Feedback not found");
        }

        @Test
        @DisplayName("Should throw exception when access denied")
        void shouldThrowExceptionWhenAccessDenied() {
            Employee otherEmployee = Employee.builder().id(3L).build();
            User otherUser = User.builder().id(3L).username("other").roles(roles).build();
            otherUser.setEmployee(otherEmployee);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("other"));
                when(feedbackRepository.findById(1L)).thenReturn(Optional.of(feedback));
                when(userRepository.findByUsername("other")).thenReturn(Optional.of(otherUser));
                when(employeeRepository.findByUserId(3L)).thenReturn(Optional.of(otherEmployee));

                assertThatThrownBy(() -> feedbackService.getFeedbackById(1L))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("not authorized");
            }
        }
    }

    @Nested
    @DisplayName("Get Feedback For Employee Tests")
    class GetFeedbackForEmployeeTests {

        @Test
        @DisplayName("Should get feedback for employee as self")
        void shouldGetFeedbackForEmployeeAsSelf() {
            Page<Feedback> feedbackPage = new PageImpl<>(List.of(feedback));

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(employeeRepository.findById(1L)).thenReturn(Optional.of(fromEmployee));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                when(feedbackRepository.findByToEmployeeId(eq(1L), any(Pageable.class))).thenReturn(feedbackPage);
                when(feedbackMapper.toResponse(any())).thenReturn(feedbackResponse);

                PagedResponse<FeedbackResponse> response = feedbackService.getFeedbackForEmployee(1L, 0, 10);

                assertThat(response).isNotNull();
                assertThat(response.getContent()).hasSize(1);
            }
        }

        @Test
        @DisplayName("Should throw exception when employee not found")
        void shouldThrowExceptionWhenEmployeeNotFound() {
            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> feedbackService.getFeedbackForEmployee(999L, 0, 10))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Employee not found");
        }
    }

    @Nested
    @DisplayName("Get Feedback By Employee Tests")
    class GetFeedbackByEmployeeTests {

        @Test
        @DisplayName("Should get feedback given by employee")
        void shouldGetFeedbackGivenByEmployee() {
            Page<Feedback> feedbackPage = new PageImpl<>(List.of(feedback));

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(employeeRepository.findById(1L)).thenReturn(Optional.of(fromEmployee));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                when(feedbackRepository.findByFromEmployeeId(eq(1L), any(Pageable.class))).thenReturn(feedbackPage);
                when(feedbackMapper.toResponse(any())).thenReturn(feedbackResponse);

                PagedResponse<FeedbackResponse> response = feedbackService.getFeedbackByEmployee(1L, 0, 10);

                assertThat(response).isNotNull();
                assertThat(response.getContent()).hasSize(1);
            }
        }

        @Test
        @DisplayName("Should throw exception when not authorized to view given feedback")
        void shouldThrowExceptionWhenNotAuthorized() {
            Employee otherEmployee = Employee.builder().id(2L).build();
            User otherUser = User.builder().id(2L).username("other").roles(roles).build();
            otherUser.setEmployee(otherEmployee);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(employeeRepository.findById(2L)).thenReturn(Optional.of(otherEmployee));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));

                assertThatThrownBy(() -> feedbackService.getFeedbackByEmployee(2L, 0, 10))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("not authorized");
            }
        }
    }

    @Nested
    @DisplayName("Update Feedback Tests")
    class UpdateFeedbackTests {

        @Test
        @DisplayName("Should update feedback as author")
        void shouldUpdateFeedback() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(feedbackRepository.findById(1L)).thenReturn(Optional.of(feedback));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                when(feedbackRepository.save(any(Feedback.class))).thenReturn(feedback);
                when(feedbackMapper.toResponse(any())).thenReturn(feedbackResponse);

                FeedbackResponse response = feedbackService.updateFeedback(1L, createRequest);

                assertThat(response).isNotNull();
                verify(feedbackRepository).save(any(Feedback.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when not author")
        void shouldThrowExceptionWhenNotAuthor() {
            Employee otherEmployee = Employee.builder().id(3L).build();
            User otherUser = User.builder().id(3L).username("other").roles(roles).build();
            otherUser.setEmployee(otherEmployee);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("other"));
                when(feedbackRepository.findById(1L)).thenReturn(Optional.of(feedback));
                when(userRepository.findByUsername("other")).thenReturn(Optional.of(otherUser));
                when(employeeRepository.findByUserId(3L)).thenReturn(Optional.of(otherEmployee));

                assertThatThrownBy(() -> feedbackService.updateFeedback(1L, createRequest))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("only update your own feedback");
            }
        }

        @Test
        @DisplayName("Should throw exception when updating to self")
        void shouldThrowExceptionWhenUpdatingToSelf() {
            createRequest.setToEmployeeId(1L);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(feedbackRepository.findById(1L)).thenReturn(Optional.of(feedback));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));

                assertThatThrownBy(() -> feedbackService.updateFeedback(1L, createRequest))
                        .isInstanceOf(BusinessValidationException.class)
                        .hasMessageContaining("Cannot give feedback to yourself");
            }
        }
    }

    @Nested
    @DisplayName("Delete Feedback Tests")
    class DeleteFeedbackTests {

        @Test
        @DisplayName("Should delete feedback as author")
        void shouldDeleteFeedback() {
            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(feedbackRepository.findById(1L)).thenReturn(Optional.of(feedback));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                doNothing().when(feedbackRepository).delete(any(Feedback.class));

                feedbackService.deleteFeedback(1L);

                verify(feedbackRepository).delete(any(Feedback.class));
            }
        }

        @Test
        @DisplayName("Should delete feedback as admin")
        void shouldDeleteFeedbackAsAdmin() {
            Role adminRole = new Role();
            adminRole.setName(RoleName.ROLE_ADMIN);
            currentUser.addRole(adminRole);

            Employee otherEmployee = Employee.builder().id(3L).build();
            Feedback otherFeedback = Feedback.builder()
                    .id(2L)
                    .fromEmployee(otherEmployee)
                    .toEmployee(toEmployee)
                    .message("Test")
                    .build();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("testuser"));
                when(feedbackRepository.findById(2L)).thenReturn(Optional.of(otherFeedback));
                when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
                when(employeeRepository.findByUserId(1L)).thenReturn(Optional.of(fromEmployee));
                doNothing().when(feedbackRepository).delete(any(Feedback.class));

                feedbackService.deleteFeedback(2L);

                verify(feedbackRepository).delete(any(Feedback.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when not author or admin")
        void shouldThrowExceptionWhenNotAuthorOrAdmin() {
            Employee otherEmployee = Employee.builder().id(3L).build();
            User otherUser = User.builder().id(3L).username("other").roles(roles).build();
            otherUser.setEmployee(otherEmployee);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn(Optional.of("other"));
                when(feedbackRepository.findById(1L)).thenReturn(Optional.of(feedback));
                when(userRepository.findByUsername("other")).thenReturn(Optional.of(otherUser));
                when(employeeRepository.findByUserId(3L)).thenReturn(Optional.of(otherEmployee));

                assertThatThrownBy(() -> feedbackService.deleteFeedback(1L))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("only delete your own feedback");
            }
        }
    }
}
