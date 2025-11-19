package com.company.employeeprofile.controller;

import com.company.employeeprofile.dto.request.FeedbackCreateRequest;
import com.company.employeeprofile.dto.response.ApiResponse;
import com.company.employeeprofile.dto.response.FeedbackResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.service.FeedbackService;
import com.company.employeeprofile.util.Constants;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for feedback operations.
 * 
 * @author Employee Profile Team
 */
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Feedback", description = "Employee feedback management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class FeedbackController {

    private final FeedbackService feedbackService;

    /**
     * Create feedback.
     *
     * POST /api/feedback
     * Requires authentication.
     *
     * @param request the feedback creation request
     * @return FeedbackResponse
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeedbackResponse> createFeedback(@Valid @RequestBody FeedbackCreateRequest request) {
        log.info("Create feedback request received for employee ID: {}", request.getToEmployeeId());
        FeedbackResponse response = feedbackService.createFeedback(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get feedback by ID.
     *
     * GET /api/feedback/{id}
     * Access controlled by service layer.
     *
     * @param id the feedback ID
     * @return FeedbackResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable Long id) {
        log.debug("Fetching feedback with ID: {}", id);
        FeedbackResponse response = feedbackService.getFeedbackById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all feedback for an employee (received feedback).
     *
     * GET /api/feedback/employee/{employeeId}/received
     *
     * @param employeeId the employee ID
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of FeedbackResponse
     */
    @GetMapping("/employee/{employeeId}/received")
    public ResponseEntity<PagedResponse<FeedbackResponse>> getFeedbackForEmployee(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Fetching received feedback for employee ID: {}, page: {}, size: {}", employeeId, page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<FeedbackResponse> response = feedbackService.getFeedbackForEmployee(employeeId, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Get feedback given by an employee.
     *
     * GET /api/feedback/employee/{employeeId}/given
     *
     * @param employeeId the employee ID
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of FeedbackResponse
     */
    @GetMapping("/employee/{employeeId}/given")
    public ResponseEntity<PagedResponse<FeedbackResponse>> getFeedbackByEmployee(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Fetching given feedback for employee ID: {}, page: {}, size: {}", employeeId, page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<FeedbackResponse> response = feedbackService.getFeedbackByEmployee(employeeId, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Update feedback.
     *
     * PUT /api/feedback/{id}
     * Only author can update.
     *
     * @param id the feedback ID
     * @param request the update request
     * @return FeedbackResponse
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackCreateRequest request) {
        log.info("Update feedback request received for ID: {}", id);
        FeedbackResponse response = feedbackService.updateFeedback(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete feedback.
     *
     * DELETE /api/feedback/{id}
     * Only author or admin can delete.
     *
     * @param id the feedback ID
     * @return ApiResponse
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteFeedback(@PathVariable Long id) {
        log.info("Delete feedback request received for ID: {}", id);
        feedbackService.deleteFeedback(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Feedback deleted successfully")
                .build());
    }
}
