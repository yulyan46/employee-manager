package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.request.FeedbackCreateRequest;
import com.company.employeeprofile.dto.response.FeedbackResponse;
import com.company.employeeprofile.dto.response.PagedResponse;

/**
 * Service interface for feedback operations.
 * 
 * @author Employee Profile Team
 */
public interface FeedbackService {

    /**
     * Create feedback.
     *
     * @param request the feedback creation request
     * @return created FeedbackResponse
     */
    FeedbackResponse createFeedback(FeedbackCreateRequest request);

    /**
     * Get feedback by ID with role-based access control.
     *
     * @param feedbackId the feedback ID
     * @return FeedbackResponse
     */
    FeedbackResponse getFeedbackById(Long feedbackId);

    /**
     * Get all feedback for an employee with pagination.
     *
     * @param employeeId the employee ID
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of FeedbackResponse
     */
    PagedResponse<FeedbackResponse> getFeedbackForEmployee(Long employeeId, int page, int size);

    /**
     * Get feedback given by an employee with pagination.
     *
     * @param employeeId the employee ID
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of FeedbackResponse
     */
    PagedResponse<FeedbackResponse> getFeedbackByEmployee(Long employeeId, int page, int size);

    /**
     * Update feedback (only by author).
     *
     * @param feedbackId the feedback ID
     * @param request the update request
     * @return updated FeedbackResponse
     */
    FeedbackResponse updateFeedback(Long feedbackId, FeedbackCreateRequest request);

    /**
     * Delete feedback (only by author).
     *
     * @param feedbackId the feedback ID
     */
    void deleteFeedback(Long feedbackId);
}
