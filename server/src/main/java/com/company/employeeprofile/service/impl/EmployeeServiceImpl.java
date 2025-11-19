package com.company.employeeprofile.service.impl;

import com.company.employeeprofile.dto.request.EmployeeCreateRequest;
import com.company.employeeprofile.dto.request.EmployeeUpdateRequest;
import com.company.employeeprofile.dto.response.EmployeeDetailResponse;
import com.company.employeeprofile.dto.response.EmployeeResponse;
import com.company.employeeprofile.dto.response.PagedResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.User;
import com.company.employeeprofile.exception.AccessDeniedException;
import com.company.employeeprofile.exception.DuplicateResourceException;
import com.company.employeeprofile.exception.EntityNotFoundException;
import com.company.employeeprofile.mapper.EmployeeMapper;
import com.company.employeeprofile.repository.EmployeeRepository;
import com.company.employeeprofile.repository.UserRepository;
import com.company.employeeprofile.security.SecurityUtils;
import com.company.employeeprofile.service.EmployeeService;
import com.company.employeeprofile.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of EmployeeService for employee operations.
 * 
 * @author Employee Profile Team
 */
@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.employeeMapper = employeeMapper;
    }

    /**
     * Get employee by ID with role-based filtering.
     *
     * @param employeeId the employee ID
     * @return EmployeeDetailResponse
     */
    @Override
    public EmployeeDetailResponse getEmployeeById(Long employeeId) {
        logger.debug("Getting employee by ID: {}", employeeId);

        Employee employee = employeeRepository.findByIdWithDetails(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee", employeeId));

        // Check access permissions
        checkViewPermission(employee);

        return employeeMapper.toDetailResponse(employee);
    }

    /**
     * Update employee.
     *
     * @param employeeId the employee ID
     * @param request the update request
     * @return updated EmployeeDetailResponse
     */
    @Override
    @Transactional
    public EmployeeDetailResponse updateEmployee(Long employeeId, EmployeeUpdateRequest request) {
        logger.info("Updating employee ID: {}", employeeId);

        Employee employee = employeeRepository.findByIdWithDetails(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee", employeeId));

        // Check update permissions
        checkUpdatePermission(employee);

        // If email is being updated, check for duplicates
        if (request.getEmail() != null && !request.getEmail().equals(employee.getEmail())) {
            if (employeeRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Employee", "email", request.getEmail());
            }
        }

        // Update employee
        employeeMapper.updateEntityFromRequest(request, employee);

        // Update manager if provided
        if (request.getManagerId() != null) {
            if (request.getManagerId().equals(employeeId)) {
                throw new IllegalArgumentException("Employee cannot be their own manager");
            }
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new EntityNotFoundException("Manager", request.getManagerId()));
            employee.setManager(manager);
        }

        employee = employeeRepository.save(employee);
        logger.info("Employee updated: {}", employeeId);

        return employeeMapper.toDetailResponse(employee);
    }

    /**
     * Delete employee (soft delete by setting isActive to false).
     *
     * @param employeeId the employee ID
     */
    @Override
    @Transactional
    public void deleteEmployee(Long employeeId) {
        logger.info("Deleting employee ID: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee", employeeId));

        // Only managers or admins can delete employees
        if (!SecurityUtils.hasRole(Constants.ROLE_MANAGER) && !SecurityUtils.hasRole(Constants.ROLE_ADMIN)) {
            throw new AccessDeniedException("Only managers can delete employees");
        }

        employeeRepository.delete(employee);
        logger.info("Employee soft deleted: {}", employeeId);
    }

    /**
     * Get all employees with pagination.
     *
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of EmployeeResponse
     */
    @Override
    public PagedResponse<EmployeeResponse> getAllEmployees(int page, int size) {
        logger.debug("Getting all employees - page: {}, size: {}", page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());
        Page<Employee> employeePage = employeeRepository.findAll(pageable);

        return mapToPagedResponse(employeePage);
    }

    /**
     * Search employees by keyword.
     *
     * @param keyword the search keyword
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of EmployeeResponse
     */
    @Override
    public PagedResponse<EmployeeResponse> searchEmployees(String keyword, int page, int size) {
        logger.debug("Searching employees with keyword: {}", keyword);

        Pageable pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());
        Page<Employee> employeePage = employeeRepository.searchEmployees(keyword, pageable);

        return mapToPagedResponse(employeePage);
    }

    /**
     * Get employees by department.
     *
     * @param department the department name
     * @param page the page number
     * @param size the page size
     * @return PagedResponse of EmployeeResponse
     */
    @Override
    public PagedResponse<EmployeeResponse> getEmployeesByDepartment(String department, int page, int size) {
        logger.debug("Getting employees by department: {}", department);

        Pageable pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());
        Page<Employee> employeePage = employeeRepository.findByDepartment(department, pageable);

        return mapToPagedResponse(employeePage);
    }

    /**
     * Get subordinates of a manager.
     *
     * @param managerId the manager ID
     * @return List of EmployeeResponse
     */
    @Override
    public List<EmployeeResponse> getSubordinates(Long managerId) {
        logger.debug("Getting subordinates for manager ID: {}", managerId);

        // Verify manager exists
        employeeRepository.findById(managerId)
                .orElseThrow(() -> new EntityNotFoundException("Manager", managerId));

        List<Employee> subordinates = employeeRepository.findByManagerId(managerId);
        return subordinates.stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Check if current user has permission to view employee.
     *
     * @param employee the employee to view
     */
    private void checkViewPermission(Employee employee) {
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException());

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User", "username", currentUsername));

        Employee currentEmployee = currentUser.getEmployee();

        // Admin can view all
        if (SecurityUtils.hasRole(Constants.ROLE_ADMIN)) {
            return;
        }

        // Manager can view subordinates
        if (SecurityUtils.hasRole(Constants.ROLE_MANAGER)) {
            if (currentEmployee != null && isSubordinate(employee, currentEmployee.getId())) {
                return;
            }
        }

        // Employee can view own profile
        if (currentEmployee != null && currentEmployee.getId().equals(employee.getId())) {
            return;
        }

        // Coworkers can view limited info (handled at controller/response level)
        if (SecurityUtils.hasRole(Constants.ROLE_COWORKER)) {
            return;
        }

        throw new AccessDeniedException("You don't have permission to view this employee");
    }

    /**
     * Check if current user has permission to update employee.
     *
     * @param employee the employee to update
     */
    private void checkUpdatePermission(Employee employee) {
        String currentUsername = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new AccessDeniedException());

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User", "username", currentUsername));

        Employee currentEmployee = currentUser.getEmployee();

        // Admin can update all
        if (SecurityUtils.hasRole(Constants.ROLE_ADMIN)) {
            return;
        }

        // Manager can update subordinates
        if (SecurityUtils.hasRole(Constants.ROLE_MANAGER)) {
            if (currentEmployee != null && isSubordinate(employee, currentEmployee.getId())) {
                return;
            }
        }

        // Employee can update own profile (with limited fields)
        if (currentEmployee != null && currentEmployee.getId().equals(employee.getId())) {
            return;
        }

        throw new AccessDeniedException("You don't have permission to update this employee");
    }

    /**
     * Check if employee is subordinate of manager.
     *
     * @param employee the employee
     * @param managerId the manager ID
     * @return true if subordinate
     */
    private boolean isSubordinate(Employee employee, Long managerId) {
        Employee current = employee;
        while (current.getManager() != null) {
            if (current.getManager().getId().equals(managerId)) {
                return true;
            }
            current = current.getManager();
        }
        return false;
    }

    /**
     * Map Page to PagedResponse.
     *
     * @param page the page
     * @return PagedResponse
     */
    private PagedResponse<EmployeeResponse> mapToPagedResponse(Page<Employee> page) {
        List<EmployeeResponse> content = page.getContent().stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());

        return PagedResponse.<EmployeeResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .build();
    }
}
