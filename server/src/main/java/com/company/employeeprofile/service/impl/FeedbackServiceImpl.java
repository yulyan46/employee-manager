package com.company.employeeprofile.service.impl;

import com.company.employeeprofile.dto.request.FeedbackCreateRequest;
import com.company.employeeprofile.dto.response.FeedbackResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Feedback;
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
import com.company.employeeprofile.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of FeedbackService for feedback operations.
 * 
 * @author Employee Profile Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final FeedbackMapper feedbackMapper;

    @Override
    public FeedbackResponse createFeedback(FeedbackCreateRequest request) {
        log.debug("Creating feedback for employee ID: {}", request.getToEmployeeId());

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee fromEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Get recipient employee
        Employee toEmployee = employeeRepository.findById(request.getToEmployeeId())
                .orElseThrow(() -> new EntityNotFoundException("Recipient employee not found with ID: " + request.getToEmployeeId()));

        // Validate: cannot give feedback to self
        if (fromEmployee.getId().equals(toEmployee.getId())) {
            throw new BusinessValidationException("Cannot give feedback to yourself");
        }

        // Build feedback entity
        Feedback feedback = Feedback.builder()
                .fromEmployee(fromEmployee)
                .toEmployee(toEmployee)
                .message(request.getMessage())
                .build();

        Feedback savedFeedback = feedbackRepository.save(feedback);
        log.info("Feedback created with ID: {} for employee: {}", savedFeedback.getId(), toEmployee.getId());

        return feedbackMapper.toResponse(savedFeedback);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponse getFeedbackById(Long feedbackId) {
        log.debug("Fetching feedback by ID: {}", feedbackId);

        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new EntityNotFoundException("Feedback not found with ID: " + feedbackId));

        // Check access rights
        validateFeedbackAccess(feedback);

        return feedbackMapper.toResponse(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<FeedbackResponse> getFeedbackForEmployee(Long employeeId, int page, int size) {
        log.debug("Fetching feedback for employee ID: {}, page: {}, size: {}", employeeId, page, size);

        // Verify employee exists
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with ID: " + employeeId));

        // Check access rights
        validateEmployeeFeedbackAccess(employee);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Feedback> feedbackPage = feedbackRepository.findByToEmployeeId(employeeId, pageable);

        return buildPagedResponse(feedbackPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<FeedbackResponse> getFeedbackByEmployee(Long employeeId, int page, int size) {
        log.debug("Fetching feedback given by employee ID: {}, page: {}, size: {}", employeeId, page, size);

        // Verify employee exists
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with ID: " + employeeId));

        // Get current user
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Only the employee themselves or admin can view given feedback
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        
        if (!currentEmployee.getId().equals(employeeId) && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to view this feedback");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Feedback> feedbackPage = feedbackRepository.findByFromEmployeeId(employeeId, pageable);

        return buildPagedResponse(feedbackPage);
    }

    @Override
    public FeedbackResponse updateFeedback(Long feedbackId, FeedbackCreateRequest request) {
        log.debug("Updating feedback ID: {}", feedbackId);

        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new EntityNotFoundException("Feedback not found with ID: " + feedbackId));

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Only the author can update feedback
        if (feedback.getFromEmployee() == null || !feedback.getFromEmployee().getId().equals(currentEmployee.getId())) {
            throw new AccessDeniedException("You can only update your own feedback");
        }

        // Validate: cannot change recipient to self
        if (currentEmployee.getId().equals(request.getToEmployeeId())) {
            throw new BusinessValidationException("Cannot give feedback to yourself");
        }

        // Get new recipient if changed
        Employee toEmployee = feedback.getToEmployee();
        if (!toEmployee.getId().equals(request.getToEmployeeId())) {
            toEmployee = employeeRepository.findById(request.getToEmployeeId())
                    .orElseThrow(() -> new EntityNotFoundException("Recipient employee not found with ID: " + request.getToEmployeeId()));
        }

        // Update feedback
        feedback.setToEmployee(toEmployee);
        feedback.setMessage(request.getMessage());
        // Note: cannot change anonymity after creation
        
        Feedback updatedFeedback = feedbackRepository.save(feedback);
        log.info("Feedback updated with ID: {}", updatedFeedback.getId());

        return feedbackMapper.toResponse(updatedFeedback);
    }

    @Override
    public void deleteFeedback(Long feedbackId) {
        log.debug("Deleting feedback ID: {}", feedbackId);

        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new EntityNotFoundException("Feedback not found with ID: " + feedbackId));

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Only the author or admin can delete feedback
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        
        boolean isAuthor = feedback.getFromEmployee() != null && 
                          feedback.getFromEmployee().getId().equals(currentEmployee.getId());
        
        if (!isAuthor && !isAdmin) {
            throw new AccessDeniedException("You can only delete your own feedback");
        }

        feedbackRepository.delete(feedback);
        log.info("Feedback deleted with ID: {}", feedbackId);
    }

    /**
     * Validate access to view specific feedback.
     */
    private void validateFeedbackAccess(Feedback feedback) {
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        
        boolean isRecipient = feedback.getToEmployee().getId().equals(currentEmployee.getId());
        boolean isAuthor = feedback.getFromEmployee() != null && 
                          feedback.getFromEmployee().getId().equals(currentEmployee.getId());
        
        if (!isRecipient && !isAuthor && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to view this feedback");
        }
    }

    /**
     * Validate access to view employee's feedback.
     */
    private void validateEmployeeFeedbackAccess(Employee employee) {
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        
        boolean isManager = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_MANAGER);
        
        boolean isSelf = currentEmployee.getId().equals(employee.getId());
        boolean isTheirManager = employee.getManager() != null && 
                                employee.getManager().getId().equals(currentEmployee.getId());
        
        if (!isSelf && !isAdmin && !(isManager && isTheirManager)) {
            throw new AccessDeniedException("You are not authorized to view this employee's feedback");
        }
    }

    /**
     * Build paged response from feedback page.
     */
    private PagedResponse<FeedbackResponse> buildPagedResponse(Page<Feedback> feedbackPage) {
        return PagedResponse.<FeedbackResponse>builder()
                .content(feedbackPage.getContent().stream()
                        .map(feedbackMapper::toResponse)
                        .toList())
                .page(feedbackPage.getNumber())
                .size(feedbackPage.getSize())
                .totalElements(feedbackPage.getTotalElements())
                .totalPages(feedbackPage.getTotalPages())
                .last(feedbackPage.isLast())
                .build();
    }
}
