package com.company.employeeprofile.repository;

import com.company.employeeprofile.entity.Absence;
import com.company.employeeprofile.entity.AbsenceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Absence entity operations.
 * 
 * @author Employee Profile Team
 */
@Repository
public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    /**
     * Find all absences for an employee.
     *
     * @param employeeId the employee ID
     * @param pageable pagination information
     * @return Page of absences
     */
    Page<Absence> findByEmployeeId(Long employeeId, Pageable pageable);

    /**
     * Find absences by status for an employee.
     *
     * @param employeeId the employee ID
     * @param status the absence status
     * @param pageable pagination information
     * @return Page of absences
     */
    Page<Absence> findByEmployeeIdAndStatus(Long employeeId, AbsenceStatus status, Pageable pageable);

    /**
     * Find pending absences for employees managed by a specific manager.
     *
     * @param managerId the manager ID
     * @param status the absence status
     * @param pageable pagination information
     * @return Page of pending absences
     */
    @Query("SELECT a FROM Absence a " +
           "WHERE a.employee.manager.id = :managerId " +
           "AND a.status = :status " +
           "ORDER BY a.createdAt ASC")
    Page<Absence> findPendingAbsencesForManager(
        @Param("managerId") Long managerId,
        @Param("status") AbsenceStatus status,
        Pageable pageable
    );

    /**
     * Find overlapping absences for an employee.
     *
     * @param employeeId the employee ID
     * @param startDate the start date
     * @param endDate the end date
     * @param statuses the list of statuses to check
     * @return List of overlapping absences
     */
    @Query("SELECT a FROM Absence a " +
           "WHERE a.employee.id = :employeeId " +
           "AND a.status IN :statuses " +
           "AND ((a.startDate BETWEEN :startDate AND :endDate) " +
           "OR (a.endDate BETWEEN :startDate AND :endDate) " +
           "OR (a.startDate <= :startDate AND a.endDate >= :endDate))")
    List<Absence> findOverlappingAbsences(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("statuses") List<AbsenceStatus> statuses
    );

    /**
     * Find absences within a date range.
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return Page of absences
     */
    @Query("SELECT a FROM Absence a " +
           "WHERE a.startDate >= :startDate AND a.endDate <= :endDate " +
           "ORDER BY a.startDate ASC")
    Page<Absence> findAbsencesInDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
}
