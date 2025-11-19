package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.request.AbsenceCreateRequest;
import com.company.employeeprofile.dto.response.AbsenceResponse;
import com.company.employeeprofile.entity.Absence;
import com.company.employeeprofile.entity.AbsenceStatus;
import com.company.employeeprofile.entity.AbsenceType;
import com.company.employeeprofile.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnableAutoConfiguration(exclude = FlywayAutoConfiguration.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver"
})
class AbsenceMapperTest {

    @Autowired
    private AbsenceMapper absenceMapper;

    private Employee employee;
    private Employee approver;
    private Absence absence;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .build();

        approver = Employee.builder()
                .id(100L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .build();

        absence = Absence.builder()
                .id(1L)
                .employee(employee)
                .startDate(LocalDate.of(2024, 6, 1))
                .endDate(LocalDate.of(2024, 6, 5))
                .absenceType(AbsenceType.VACATION)
                .status(AbsenceStatus.APPROVED)
                .reason("Family vacation")
                .approvedBy(approver)
                .approvedAt(LocalDateTime.of(2024, 5, 20, 10, 30))
                .rejectionReason(null)
                .build();
    }

    @Test
    void toResponse_ShouldMapAbsenceToAbsenceResponse() {
        AbsenceResponse response = absenceMapper.toResponse(absence);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmployeeId()).isEqualTo(1L);
        assertThat(response.getEmployeeName()).isEqualTo("John Doe");
        assertThat(response.getStartDate()).isEqualTo(LocalDate.of(2024, 6, 1));
        assertThat(response.getEndDate()).isEqualTo(LocalDate.of(2024, 6, 5));
        assertThat(response.getAbsenceType()).isEqualTo(AbsenceType.VACATION);
        assertThat(response.getStatus()).isEqualTo(AbsenceStatus.APPROVED);
        assertThat(response.getReason()).isEqualTo("Family vacation");
        assertThat(response.getApprovedById()).isEqualTo(100L);
        assertThat(response.getApprovedByName()).isEqualTo("Jane Smith");
        assertThat(response.getApprovedAt()).isEqualTo(LocalDateTime.of(2024, 5, 20, 10, 30));
        assertThat(response.getRejectionReason()).isNull();
    }

    @Test
    void toResponse_ShouldHandleNullApprover() {
        absence.setApprovedBy(null);
        absence.setApprovedAt(null);

        AbsenceResponse response = absenceMapper.toResponse(absence);

        assertThat(response).isNotNull();
        assertThat(response.getApprovedById()).isNull();
        assertThat(response.getApprovedByName()).isNull();
        assertThat(response.getApprovedAt()).isNull();
    }

    @Test
    void toResponse_ShouldHandlePendingStatus() {
        absence.setStatus(AbsenceStatus.PENDING);
        absence.setApprovedBy(null);
        absence.setApprovedAt(null);

        AbsenceResponse response = absenceMapper.toResponse(absence);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(AbsenceStatus.PENDING);
        assertThat(response.getApprovedById()).isNull();
        assertThat(response.getApprovedByName()).isNull();
        assertThat(response.getApprovedAt()).isNull();
    }

    @Test
    void toResponse_ShouldHandleRejectedStatus() {
        absence.setStatus(AbsenceStatus.REJECTED);
        absence.setRejectionReason("Overlapping with project deadline");

        AbsenceResponse response = absenceMapper.toResponse(absence);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(AbsenceStatus.REJECTED);
        assertThat(response.getRejectionReason()).isEqualTo("Overlapping with project deadline");
    }

    @Test
    void toResponse_ShouldHandleNullReason() {
        absence.setReason(null);

        AbsenceResponse response = absenceMapper.toResponse(absence);

        assertThat(response).isNotNull();
        assertThat(response.getReason()).isNull();
    }

    @Test
    void toResponse_ShouldHandleSickLeaveType() {
        absence.setAbsenceType(AbsenceType.SICK_LEAVE);

        AbsenceResponse response = absenceMapper.toResponse(absence);

        assertThat(response).isNotNull();
        assertThat(response.getAbsenceType()).isEqualTo(AbsenceType.SICK_LEAVE);
    }

    @Test
    void toEntity_ShouldMapAbsenceCreateRequestToAbsence() {
        AbsenceCreateRequest request = AbsenceCreateRequest.builder()
                .startDate(LocalDate.of(2024, 7, 1))
                .endDate(LocalDate.of(2024, 7, 10))
                .absenceType(AbsenceType.VACATION)
                .reason("Summer vacation")
                .build();

        Absence entity = absenceMapper.toEntity(request);

        assertThat(entity).isNotNull();
        assertThat(entity.getStartDate()).isEqualTo(LocalDate.of(2024, 7, 1));
        assertThat(entity.getEndDate()).isEqualTo(LocalDate.of(2024, 7, 10));
        assertThat(entity.getAbsenceType()).isEqualTo(AbsenceType.VACATION);
        assertThat(entity.getReason()).isEqualTo("Summer vacation");
        assertThat(entity.getId()).isNull();
        assertThat(entity.getEmployee()).isNull();
        assertThat(entity.getStatus()).isNull();
        assertThat(entity.getApprovedBy()).isNull();
        assertThat(entity.getApprovedAt()).isNull();
        assertThat(entity.getRejectionReason()).isNull();
    }

    @Test
    void toEntity_ShouldHandleNullReason() {
        AbsenceCreateRequest request = AbsenceCreateRequest.builder()
                .startDate(LocalDate.of(2024, 8, 15))
                .endDate(LocalDate.of(2024, 8, 20))
                .absenceType(AbsenceType.SICK_LEAVE)
                .reason(null)
                .build();

        Absence entity = absenceMapper.toEntity(request);

        assertThat(entity).isNotNull();
        assertThat(entity.getStartDate()).isEqualTo(LocalDate.of(2024, 8, 15));
        assertThat(entity.getEndDate()).isEqualTo(LocalDate.of(2024, 8, 20));
        assertThat(entity.getAbsenceType()).isEqualTo(AbsenceType.SICK_LEAVE);
        assertThat(entity.getReason()).isNull();
    }

    @Test
    void toEntity_ShouldHandlePersonalLeave() {
        AbsenceCreateRequest request = AbsenceCreateRequest.builder()
                .startDate(LocalDate.of(2024, 9, 5))
                .endDate(LocalDate.of(2024, 9, 6))
                .absenceType(AbsenceType.PERSONAL_LEAVE)
                .reason("Personal matters")
                .build();

        Absence entity = absenceMapper.toEntity(request);

        assertThat(entity).isNotNull();
        assertThat(entity.getAbsenceType()).isEqualTo(AbsenceType.PERSONAL_LEAVE);
        assertThat(entity.getReason()).isEqualTo("Personal matters");
    }

    @Test
    void toResponse_ShouldHandleNullEmployee() {
        absence.setEmployee(null);

        AbsenceResponse response = absenceMapper.toResponse(absence);

        assertThat(response).isNotNull();
        assertThat(response.getEmployeeId()).isNull();
        assertThat(response.getEmployeeName()).isNull();
    }
}
