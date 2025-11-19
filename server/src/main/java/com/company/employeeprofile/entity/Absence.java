package com.company.employeeprofile.entity;

import com.company.employeeprofile.audit.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity representing an employee absence request.
 * 
 * @author Employee Profile Team
 */
@Entity
@Table(name = "absences", indexes = {
    @Index(name = "idx_absences_employee_id", columnList = "employee_id"),
    @Index(name = "idx_absences_status", columnList = "status"),
    @Index(name = "idx_absences_start_date", columnList = "start_date"),
    @Index(name = "idx_absences_end_date", columnList = "end_date"),
    @Index(name = "idx_absences_approved_by_id", columnList = "approved_by_id"),
    @Index(name = "idx_absences_absence_type", columnList = "absence_type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Absence extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "absence_type", length = 50, nullable = false)
    private AbsenceType absenceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50, nullable = false)
    @Builder.Default
    private AbsenceStatus status = AbsenceStatus.PENDING;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_id")
    private Employee approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Absence)) return false;
        Absence absence = (Absence) o;
        return id != null && id.equals(absence.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Absence{" +
                "id=" + id +
                ", employeeId=" + (employee != null ? employee.getId() : null) +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", absenceType=" + absenceType +
                ", status=" + status +
                '}';
    }
}
