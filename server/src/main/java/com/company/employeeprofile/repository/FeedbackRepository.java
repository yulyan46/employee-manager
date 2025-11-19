package com.company.employeeprofile.repository;

import com.company.employeeprofile.entity.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Feedback entity operations.
 * 
 * @author Employee Profile Team
 */
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    /**
     * Find all feedback received by an employee.
     *
     * @param toEmployeeId the recipient employee ID
     * @param pageable pagination information
     * @return Page of feedback
     */
    Page<Feedback> findByToEmployeeId(Long toEmployeeId, Pageable pageable);

    /**
     * Find all feedback given by an employee.
     *
     * @param fromEmployeeId the author employee ID
     * @param pageable pagination information
     * @return Page of feedback
     */
    Page<Feedback> findByFromEmployeeId(Long fromEmployeeId, Pageable pageable);

    /**
     * Count feedback received by an employee.
     *
     * @param toEmployeeId the recipient employee ID
     * @return count of feedback
     */
    Long countByToEmployeeId(Long toEmployeeId);

    /**
     * Find feedback between two employees.
     *
     * @param fromEmployeeId the author employee ID
     * @param toEmployeeId the recipient employee ID
     * @return List of feedback
     */
    List<Feedback> findByFromEmployeeIdAndToEmployeeId(Long fromEmployeeId, Long toEmployeeId);

    /**
     * Find all feedback with employee details.
     *
     * @param toEmployeeId the recipient employee ID
     * @param pageable pagination information
     * @return Page of feedback with details
     */
    @Query("SELECT f FROM Feedback f " +
           "LEFT JOIN FETCH f.fromEmployee " +
           "LEFT JOIN FETCH f.toEmployee " +
           "WHERE f.toEmployee.id = :toEmployeeId " +
           "ORDER BY f.createdAt DESC")
    Page<Feedback> findByToEmployeeIdWithDetails(@Param("toEmployeeId") Long toEmployeeId, Pageable pageable);
}
