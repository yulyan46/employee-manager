package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.request.FeedbackCreateRequest;
import com.company.employeeprofile.dto.response.FeedbackResponse;
import com.company.employeeprofile.entity.Feedback;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for Feedback entity.
 * 
 * @author Employee Profile Team
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FeedbackMapper {

    /**
     * Convert Feedback entity to FeedbackResponse DTO.
     *
     * @param feedback the feedback entity
     * @return FeedbackResponse DTO
     */
    @Mapping(target = "fromEmployeeId", expression = "java(feedback.getFromEmployee() != null ? feedback.getFromEmployee().getId() : null)")
    @Mapping(target = "fromEmployeeName", expression = "java(feedback.getFromEmployee() != null ? feedback.getFromEmployee().getFullName() : null)")
    @Mapping(source = "toEmployee.id", target = "toEmployeeId")
    @Mapping(target = "toEmployeeName", expression = "java(feedback.getToEmployee() != null ? feedback.getToEmployee().getFullName() : null)")
    FeedbackResponse toResponse(Feedback feedback);

    /**
     * Convert FeedbackCreateRequest DTO to Feedback entity.
     * Note: Audit fields (createdAt, updatedAt, createdBy, updatedBy) are managed by JPA auditing
     *
     * @param request the create request
     * @return Feedback entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fromEmployee", ignore = true)
    @Mapping(target = "toEmployee", ignore = true)
    Feedback toEntity(FeedbackCreateRequest request);
}
