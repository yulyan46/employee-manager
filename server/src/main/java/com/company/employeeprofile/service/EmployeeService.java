package com.company.employeeprofile.service;

import com.company.employeeprofile.dto.request.EmployeeCreateRequest;
import com.company.employeeprofile.dto.request.EmployeeUpdateRequest;
import com.company.employeeprofile.dto.response.EmployeeDetailResponse;
import com.company.employeeprofile.dto.response.EmployeeResponse;
import com.company.employeeprofile.dto.response.PagedResponse;

import java.util.List;

/**
 * Service interface for employee operations.
 * 
 * @author Employee Profile Team
 */
public interface EmployeeService {

    /**
     * Get employee by ID with role-based filtering.
     *
     * @param employeeId the employee ID
     * @return EmployeeDetailResponse
     */
    EmployeeDetailResponse getEmployeeById(Long employeeId);

    /**
     * Update employee.
     *
     * @param employeeId the employee ID
     * @param request the update request
     * @return updated EmployeeDetailResponse
     */
    EmployeeDetailResponse updateEmployee(Long employeeId, EmployeeUpdateRequest request);

    /**
     * Delete employee (soft delete by setting isActive to false).
     *
     * @param employeeId the employee ID
     */
    void deleteEmployee(Long employeeId);

    /**
     * Get all employees with pagination.
     *
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of EmployeeResponse
     */
    PagedResponse<EmployeeResponse> getAllEmployees(int page, int size);

    /**
     * Search employees by keyword.
     *
     * @param keyword the search keyword
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of EmployeeResponse
     */
    PagedResponse<EmployeeResponse> searchEmployees(String keyword, int page, int size);

    /**
     * Get employees by department.
     *
     * @param department the department name
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of EmployeeResponse
     */
    PagedResponse<EmployeeResponse> getEmployeesByDepartment(String department, int page, int size);

    /**
     * Get subordinates of a manager.
     *
     * @param managerId the manager ID
     * @return List of EmployeeResponse
     */
    List<EmployeeResponse> getSubordinates(Long managerId);
}
