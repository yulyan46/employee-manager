package com.company.employeeprofile.controller;

import com.company.employeeprofile.dto.request.AbsenceApprovalRequest;
import com.company.employeeprofile.dto.request.AbsenceCreateRequest;
import com.company.employeeprofile.dto.response.AbsenceResponse;
import com.company.employeeprofile.dto.response.ApiResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.entity.AbsenceStatus;
import com.company.employeeprofile.service.AbsenceService;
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
 * REST controller for absence management operations.
 * 
 * @author Employee Profile Team
 */
@RestController
@RequestMapping("/api/absences")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Absences", description = "Absence request management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AbsenceController {

    private final AbsenceService absenceService;

    /**
     * Create absence request.
     *
     * POST /api/absences
     * Requires authentication.
     *
     * @param request the absence creation request
     * @return AbsenceResponse
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AbsenceResponse> createAbsence(@Valid @RequestBody AbsenceCreateRequest request) {
        log.info("Create absence request received: {} to {}", request.getStartDate(), request.getEndDate());
        AbsenceResponse response = absenceService.createAbsence(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get absence by ID.
     *
     * GET /api/absences/{id}
     * Access controlled by service layer.
     *
     * @param id the absence ID
     * @return AbsenceResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<AbsenceResponse> getAbsenceById(@PathVariable Long id) {
        log.debug("Fetching absence with ID: {}", id);
        AbsenceResponse response = absenceService.getAbsenceById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get absences for an employee.
     *
     * GET /api/absences/employee/{employeeId}
     *
     * @param employeeId the employee ID
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of AbsenceResponse
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<PagedResponse<AbsenceResponse>> getAbsencesByEmployee(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Fetching absences for employee ID: {}, page: {}, size: {}", employeeId, page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<AbsenceResponse> response = absenceService.getAbsencesByEmployee(employeeId, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Get absences by status for current user.
     *
     * GET /api/absences/status/{status}
     *
     * @param status the absence status
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of AbsenceResponse
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PagedResponse<AbsenceResponse>> getAbsencesByStatus(
            @PathVariable AbsenceStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Fetching absences by status: {}, page: {}, size: {}", status, page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<AbsenceResponse> response = absenceService.getAbsencesByStatus(status, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Get pending absences for subordinates (manager only).
     *
     * GET /api/absences/pending/subordinates
     * Requires MANAGER role.
     *
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of AbsenceResponse
     */
    @GetMapping("/pending/subordinates")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PagedResponse<AbsenceResponse>> getPendingAbsencesForSubordinates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Fetching pending absences for subordinates, page: {}, size: {}", page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<AbsenceResponse> response = absenceService.getPendingAbsencesForSubordinates(page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Approve or reject absence (manager only).
     *
     * PUT /api/absences/{id}/approval
     * Requires MANAGER role.
     *
     * @param id the absence ID
     * @param approvalRequest the approval request
     * @return AbsenceResponse
     */
    @PutMapping("/{id}/approval")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<AbsenceResponse> approveOrRejectAbsence(
            @PathVariable Long id,
            @Valid @RequestBody AbsenceApprovalRequest approvalRequest) {
        log.info("Absence approval request received for ID: {}, approved: {}", id, approvalRequest.getApproved());
        AbsenceResponse response = absenceService.approveOrRejectAbsence(id, approvalRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel absence (requester only).
     *
     * PUT /api/absences/{id}/cancel
     * Requires authentication.
     *
     * @param id the absence ID
     * @return AbsenceResponse
     */
    @PutMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AbsenceResponse> cancelAbsence(@PathVariable Long id) {
        log.info("Cancel absence request received for ID: {}", id);
        AbsenceResponse response = absenceService.cancelAbsence(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Update absence request (requester only, PENDING status).
     *
     * PUT /api/absences/{id}
     * Requires authentication.
     *
     * @param id the absence ID
     * @param request the update request
     * @return AbsenceResponse
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AbsenceResponse> updateAbsence(
            @PathVariable Long id,
            @Valid @RequestBody AbsenceCreateRequest request) {
        log.info("Update absence request received for ID: {}", id);
        AbsenceResponse response = absenceService.updateAbsence(id, request);
        return ResponseEntity.ok(response);
    }
}
