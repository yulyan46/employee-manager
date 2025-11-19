package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.request.AbsenceApprovalRequest;
import com.company.employeeprofile.dto.request.AbsenceCreateRequest;
import com.company.employeeprofile.dto.response.AbsenceResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.entity.AbsenceStatus;

/**
 * Service interface for absence operations.
 * 
 * @author Employee Profile Team
 */
public interface AbsenceService {

    /**
     * Create absence request.
     *
     * @param request the absence creation request
     * @return created AbsenceResponse
     */
    AbsenceResponse createAbsence(AbsenceCreateRequest request);

    /**
     * Get absence by ID.
     *
     * @param absenceId the absence ID
     * @return AbsenceResponse
     */
    AbsenceResponse getAbsenceById(Long absenceId);

    /**
     * Get all absences for an employee with pagination.
     *
     * @param employeeId the employee ID
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of AbsenceResponse
     */
    PagedResponse<AbsenceResponse> getAbsencesByEmployee(Long employeeId, int page, int size);

    /**
     * Get absences by status with pagination.
     *
     * @param status the absence status
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of AbsenceResponse
     */
    PagedResponse<AbsenceResponse> getAbsencesByStatus(AbsenceStatus status, int page, int size);

    /**
     * Get pending absences for subordinates (manager only).
     *
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of AbsenceResponse
     */
    PagedResponse<AbsenceResponse> getPendingAbsencesForSubordinates(int page, int size);

    /**
     * Approve or reject absence (manager only).
     *
     * @param absenceId the absence ID
     * @param approvalRequest the approval request
     * @return updated AbsenceResponse
     */
    AbsenceResponse approveOrRejectAbsence(Long absenceId, AbsenceApprovalRequest approvalRequest);

    /**
     * Cancel absence (requester only, PENDING or APPROVED status).
     *
     * @param absenceId the absence ID
     * @return updated AbsenceResponse
     */
    AbsenceResponse cancelAbsence(Long absenceId);

    /**
     * Update absence request (requester only, PENDING status).
     *
     * @param absenceId the absence ID
     * @param request the update request
     * @return updated AbsenceResponse
     */
    AbsenceResponse updateAbsence(Long absenceId, AbsenceCreateRequest request);
}
