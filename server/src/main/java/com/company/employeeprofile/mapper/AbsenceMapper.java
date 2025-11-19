package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.request.AbsenceCreateRequest;
import com.company.employeeprofile.dto.response.AbsenceResponse;
import com.company.employeeprofile.entity.Absence;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for Absence entity.
 * 
 * @author Employee Profile Team
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AbsenceMapper {

    /**
     * Convert Absence entity to AbsenceResponse DTO.
     *
     * @param absence the absence entity
     * @return AbsenceResponse DTO
     */
    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(target = "employeeName", expression = "java(absence.getEmployee() != null ? absence.getEmployee().getFullName() : null)")
    @Mapping(source = "approvedBy.id", target = "approvedById")
    @Mapping(target = "approvedByName", expression = "java(absence.getApprovedBy() != null ? absence.getApprovedBy().getFullName() : null)")
    AbsenceResponse toResponse(Absence absence);

    /**
     * Convert AbsenceCreateRequest DTO to Absence entity.
     * Note: Audit fields (createdAt, updatedAt, createdBy, updatedBy) are managed by JPA auditing
     *
     * @param request the create request
     * @return Absence entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "approvedBy", ignore = true)
    @Mapping(target = "approvedAt", ignore = true)
    @Mapping(target = "rejectionReason", ignore = true)
    Absence toEntity(AbsenceCreateRequest request);
}
