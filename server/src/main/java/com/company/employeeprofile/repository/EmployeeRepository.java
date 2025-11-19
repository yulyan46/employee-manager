package com.company.employeeprofile.repository;

import com.company.employeeprofile.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Employee entity operations.
 * 
 * @author Employee Profile Team
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Find employee by user ID.
     *
     * @param userId the user ID
     * @return Optional containing the employee if found
     */
    Optional<Employee> findByUserId(Long userId);

    /**
     * Find employee by email.
     *
     * @param email the email
     * @return Optional containing the employee if found
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Check if email exists.
     *
     * @param email the email to check
     * @return true if email exists
     */
    Boolean existsByEmail(String email);

    /**
     * Find all subordinates of a manager.
     *
     * @param managerId the manager ID
     * @return List of subordinates
     */
    List<Employee> findByManagerId(Long managerId);

    /**
     * Find all employees in a department.
     *
     * @param department the department name
     * @param pageable pagination information
     * @return Page of employees
     */
    Page<Employee> findByDepartment(String department, Pageable pageable);

    /**
     * Search employees by name, email, or department.
     *
     * @param searchTerm the search term
     * @param pageable pagination information
     * @return Page of matching employees
     */
    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.department) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Employee> searchEmployees(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find employee with user and manager eagerly loaded.
     *
     * @param id the employee ID
     * @return Optional containing the employee with associations
     */
    @Query("SELECT e FROM Employee e " +
           "LEFT JOIN FETCH e.user u " +
           "LEFT JOIN FETCH u.roles " +
           "LEFT JOIN FETCH e.manager " +
           "WHERE e.id = :id")
    Optional<Employee> findByIdWithDetails(@Param("id") Long id);
}
