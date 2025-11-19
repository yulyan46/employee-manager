package com.company.employeeprofile.service.impl;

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
import com.company.employeeprofile.service.AbsenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation of AbsenceService for absence management operations.
 * 
 * @author Employee Profile Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AbsenceServiceImpl implements AbsenceService {

    private final AbsenceRepository absenceRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final AbsenceMapper absenceMapper;

    @Override
    public AbsenceResponse createAbsence(AbsenceCreateRequest request) {
        log.debug("Creating absence request: startDate={}, endDate={}, type={}", 
                request.getStartDate(), request.getEndDate(), request.getAbsenceType());

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Validate dates
        validateAbsenceDates(request.getStartDate(), request.getEndDate());

        // Check for overlapping absences
        checkOverlappingAbsences(currentEmployee.getId(), request.getStartDate(), request.getEndDate(), null);

        // Build absence entity
        Absence absence = Absence.builder()
                .employee(currentEmployee)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .absenceType(request.getAbsenceType())
                .reason(request.getReason())
                .status(AbsenceStatus.PENDING)
                .build();

        Absence savedAbsence = absenceRepository.save(absence);
        log.info("Absence request created with ID: {} for employee: {}", savedAbsence.getId(), currentEmployee.getId());

        return absenceMapper.toResponse(savedAbsence);
    }

    @Override
    @Transactional(readOnly = true)
    public AbsenceResponse getAbsenceById(Long absenceId) {
        log.debug("Fetching absence by ID: {}", absenceId);

        Absence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new EntityNotFoundException("Absence not found with ID: " + absenceId));

        // Validate access
        validateAbsenceAccess(absence);

        return absenceMapper.toResponse(absence);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AbsenceResponse> getAbsencesByEmployee(Long employeeId, int page, int size) {
        log.debug("Fetching absences for employee ID: {}, page: {}, size: {}", employeeId, page, size);

        // Verify employee exists
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with ID: " + employeeId));

        // Validate access
        validateEmployeeAbsenceAccess(employee);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate"));
        Page<Absence> absencePage = absenceRepository.findByEmployeeId(employeeId, pageable);

        return buildPagedResponse(absencePage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AbsenceResponse> getAbsencesByStatus(AbsenceStatus status, int page, int size) {
        log.debug("Fetching absences by status: {}, page: {}, size: {}", status, page, size);

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Absence> absencePage = absenceRepository.findByEmployeeIdAndStatus(currentEmployee.getId(), status, pageable);

        return buildPagedResponse(absencePage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AbsenceResponse> getPendingAbsencesForSubordinates(int page, int size) {
        log.debug("Fetching pending absences for subordinates, page: {}, size: {}", page, size);

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Verify user is a manager
        boolean isManager = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_MANAGER);
        
        if (!isManager) {
            throw new AccessDeniedException("Only managers can view pending absences for subordinates");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Absence> absencePage = absenceRepository.findPendingAbsencesForManager(
                currentEmployee.getId(), AbsenceStatus.PENDING, pageable);

        return buildPagedResponse(absencePage);
    }

    @Override
    public AbsenceResponse approveOrRejectAbsence(Long absenceId, AbsenceApprovalRequest approvalRequest) {
        log.debug("Processing absence approval/rejection for ID: {}, approved: {}", absenceId, approvalRequest.getApproved());

        Absence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new EntityNotFoundException("Absence not found with ID: " + absenceId));

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Verify user is a manager
        boolean isManager = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_MANAGER);
        
        if (!isManager) {
            throw new AccessDeniedException("Only managers can approve or reject absences");
        }

        // Verify the absence belongs to a subordinate
        Employee absenceEmployee = absence.getEmployee();
        if (absenceEmployee.getManager() == null || 
            !absenceEmployee.getManager().getId().equals(currentEmployee.getId())) {
            throw new AccessDeniedException("You can only approve absences for your subordinates");
        }

        // Verify absence is in PENDING status
        if (absence.getStatus() != AbsenceStatus.PENDING) {
            throw new BusinessValidationException("Only pending absences can be approved or rejected");
        }

        // Update absence status
        if (approvalRequest.getApproved()) {
            absence.setStatus(AbsenceStatus.APPROVED);
            absence.setApprovedBy(currentEmployee);
            absence.setApprovedAt(LocalDateTime.now());
            absence.setRejectionReason(null);
            log.info("Absence ID: {} approved by manager: {}", absenceId, currentEmployee.getId());
        } else {
            absence.setStatus(AbsenceStatus.REJECTED);
            absence.setApprovedBy(currentEmployee);
            absence.setApprovedAt(LocalDateTime.now());
            absence.setRejectionReason(approvalRequest.getRejectionReason());
            log.info("Absence ID: {} rejected by manager: {}", absenceId, currentEmployee.getId());
        }

        Absence updatedAbsence = absenceRepository.save(absence);
        return absenceMapper.toResponse(updatedAbsence);
    }

    @Override
    public AbsenceResponse cancelAbsence(Long absenceId) {
        log.debug("Cancelling absence ID: {}", absenceId);

        Absence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new EntityNotFoundException("Absence not found with ID: " + absenceId));

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Verify the absence belongs to the current employee
        if (!absence.getEmployee().getId().equals(currentEmployee.getId())) {
            throw new AccessDeniedException("You can only cancel your own absences");
        }

        // Verify absence is in PENDING or APPROVED status
        if (absence.getStatus() != AbsenceStatus.PENDING && absence.getStatus() != AbsenceStatus.APPROVED) {
            throw new BusinessValidationException("Only pending or approved absences can be cancelled");
        }

        absence.setStatus(AbsenceStatus.CANCELLED);
        Absence updatedAbsence = absenceRepository.save(absence);
        log.info("Absence ID: {} cancelled by employee: {}", absenceId, currentEmployee.getId());

        return absenceMapper.toResponse(updatedAbsence);
    }

    @Override
    public AbsenceResponse updateAbsence(Long absenceId, AbsenceCreateRequest request) {
        log.debug("Updating absence ID: {}", absenceId);

        Absence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new EntityNotFoundException("Absence not found with ID: " + absenceId));

        // Get current user and employee
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        // Verify the absence belongs to the current employee
        if (!absence.getEmployee().getId().equals(currentEmployee.getId())) {
            throw new AccessDeniedException("You can only update your own absences");
        }

        // Verify absence is in PENDING status
        if (absence.getStatus() != AbsenceStatus.PENDING) {
            throw new BusinessValidationException("Only pending absences can be updated");
        }

        // Validate dates
        validateAbsenceDates(request.getStartDate(), request.getEndDate());

        // Check for overlapping absences (excluding current absence)
        checkOverlappingAbsences(currentEmployee.getId(), request.getStartDate(), request.getEndDate(), absenceId);

        // Update absence
        absence.setStartDate(request.getStartDate());
        absence.setEndDate(request.getEndDate());
        absence.setAbsenceType(request.getAbsenceType());
        absence.setReason(request.getReason());

        Absence updatedAbsence = absenceRepository.save(absence);
        log.info("Absence ID: {} updated", absenceId);

        return absenceMapper.toResponse(updatedAbsence);
    }

    /**
     * Validate absence dates.
     */
    private void validateAbsenceDates(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessValidationException("Start date must be before or equal to end date");
        }
    }

    /**
     * Check for overlapping absences.
     */
    private void checkOverlappingAbsences(Long employeeId, java.time.LocalDate startDate, 
                                         java.time.LocalDate endDate, Long excludeAbsenceId) {
        List<AbsenceStatus> statusesToCheck = List.of(AbsenceStatus.PENDING, AbsenceStatus.APPROVED);
        List<Absence> overlappingAbsences = absenceRepository.findOverlappingAbsences(
                employeeId, startDate, endDate, statusesToCheck);

        // Exclude the current absence if updating
        if (excludeAbsenceId != null) {
            overlappingAbsences = overlappingAbsences.stream()
                    .filter(a -> !a.getId().equals(excludeAbsenceId))
                    .toList();
        }

        if (!overlappingAbsences.isEmpty()) {
            throw new BusinessValidationException("Absence request overlaps with existing absence(s)");
        }
    }

    /**
     * Validate access to view specific absence.
     */
    private void validateAbsenceAccess(Absence absence) {
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        
        boolean isOwner = absence.getEmployee().getId().equals(currentEmployee.getId());
        
        boolean isManager = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_MANAGER);
        
        boolean isTheirManager = absence.getEmployee().getManager() != null && 
                                absence.getEmployee().getManager().getId().equals(currentEmployee.getId());
        
        if (!isOwner && !isAdmin && !(isManager && isTheirManager)) {
            throw new AccessDeniedException("You are not authorized to view this absence");
        }
    }

    /**
     * Validate access to view employee's absences.
     */
    private void validateEmployeeAbsenceAccess(Employee employee) {
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException("User not authenticated"));
        
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found"));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        
        boolean isSelf = currentEmployee.getId().equals(employee.getId());
        
        boolean isManager = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_MANAGER);
        
        boolean isTheirManager = employee.getManager() != null && 
                                employee.getManager().getId().equals(currentEmployee.getId());
        
        if (!isSelf && !isAdmin && !(isManager && isTheirManager)) {
            throw new AccessDeniedException("You are not authorized to view this employee's absences");
        }
    }

    /**
     * Build paged response from absence page.
     */
    private PagedResponse<AbsenceResponse> buildPagedResponse(Page<Absence> absencePage) {
        return PagedResponse.<AbsenceResponse>builder()
                .content(absencePage.getContent().stream()
                        .map(absenceMapper::toResponse)
                        .toList())
                .page(absencePage.getNumber())
                .size(absencePage.getSize())
                .totalElements(absencePage.getTotalElements())
                .totalPages(absencePage.getTotalPages())
                .last(absencePage.isLast())
                .build();
    }
}
