package com.company.employeeprofile.entity;

import com.company.employeeprofile.audit.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing feedback given from one employee to another.
 * 
 * @author Employee Profile Team
 */
@Entity
@Table(name = "feedback", indexes = {
    @Index(name = "idx_feedback_from_employee_id", columnList = "from_employee_id"),
    @Index(name = "idx_feedback_to_employee_id", columnList = "to_employee_id"),
    @Index(name = "idx_feedback_created_at", columnList = "created_at"),
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Feedback extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_employee_id")
    private Employee fromEmployee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_employee_id", nullable = false)
    private Employee toEmployee;

    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Feedback)) return false;
        Feedback feedback = (Feedback) o;
        return id != null && id.equals(feedback.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "id=" + id +
                ", toEmployeeId=" + (toEmployee != null ? toEmployee.getId() : null) +
                '}';
    }
}
