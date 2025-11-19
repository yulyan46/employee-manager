package com.company.employeeprofile.dto.request;

import com.company.employeeprofile.entity.AbsenceType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

/**
 * DTO for creating an absence request.
 * 
 * @author Employee Profile Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class AbsenceCreateRequest {

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or in the future")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @FutureOrPresent(message = "End date must be today or in the future")
    private LocalDate endDate;

    @NotNull(message = "Absence type is required")
    private AbsenceType absenceType;

    @Size(max = 2000, message = "Reason must not exceed 2000 characters")
    private String reason;
}
