package com.company.employeeprofile.controller;

import com.company.employeeprofile.dto.request.EmployeeUpdateRequest;
import com.company.employeeprofile.dto.response.ApiResponse;
import com.company.employeeprofile.dto.response.EmployeeDetailResponse;
import com.company.employeeprofile.dto.response.EmployeeResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.service.EmployeeService;
import com.company.employeeprofile.util.Constants;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for employee operations.
 * 
 * @author Employee Profile Team
 */
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Employees", description = "Employee management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Get employee by ID.
     *
     * GET /api/employees/{id}
     *
     * @param id the employee ID
     * @return EmployeeDetailResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDetailResponse> getEmployeeById(@PathVariable Long id) {
        log.debug("Fetching employee with ID: {}", id);
        EmployeeDetailResponse response = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Update employee.
     *
     * PUT /api/employees/{id}
     * Requires ADMIN, MANAGER, or the employee themselves.
     *
     * @param id the employee ID
     * @param request the update request
     * @return EmployeeDetailResponse
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<EmployeeDetailResponse> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeUpdateRequest request) {
        log.info("Update employee request received for ID: {}", id);
        EmployeeDetailResponse response = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete employee (soft delete).
     *
     * DELETE /api/employees/{id}
     * Requires ADMIN role.
     *
     * @param id the employee ID
     * @return ApiResponse
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteEmployee(@PathVariable Long id) {
        log.info("Delete employee request received for ID: {}", id);
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Employee deleted successfully")
                .build());
    }

    /**
     * Get all employees with pagination.
     *
     * GET /api/employees
     *
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of EmployeeResponse
     */
    @GetMapping
    public ResponseEntity<PagedResponse<EmployeeResponse>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Fetching all employees, page: {}, size: {}", page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<EmployeeResponse> response = employeeService.getAllEmployees(page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Search employees by keyword.
     *
     * GET /api/employees/search
     *
     * @param keyword the search keyword
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of EmployeeResponse
     */
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<EmployeeResponse>> searchEmployees(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Searching employees with keyword: {}, page: {}, size: {}", keyword, page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<EmployeeResponse> response = employeeService.searchEmployees(keyword, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Get employees by department.
     *
     * GET /api/employees/department/{department}
     *
     * @param department the department name
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return PagedResponse of EmployeeResponse
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<PagedResponse<EmployeeResponse>> getEmployeesByDepartment(
            @PathVariable String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("Fetching employees for department: {}, page: {}, size: {}", department, page, size);
        
        // Validate page size
        if (size > Constants.MAX_PAGE_SIZE) {
            size = Constants.MAX_PAGE_SIZE;
        }
        
        PagedResponse<EmployeeResponse> response = employeeService.getEmployeesByDepartment(department, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Get subordinates of a manager.
     *
     * GET /api/employees/{managerId}/subordinates
     * Requires ADMIN, MANAGER role or the manager themselves.
     *
     * @param managerId the manager ID
     * @return List of EmployeeResponse
     */
    @GetMapping("/{managerId}/subordinates")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<EmployeeResponse>> getSubordinates(@PathVariable Long managerId) {
        log.debug("Fetching subordinates for manager ID: {}", managerId);
        List<EmployeeResponse> response = employeeService.getSubordinates(managerId);
        return ResponseEntity.ok(response);
    }
}
