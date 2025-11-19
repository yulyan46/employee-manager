package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.request.EmployeeCreateRequest;
import com.company.employeeprofile.dto.request.EmployeeUpdateRequest;
import com.company.employeeprofile.dto.response.EmployeeDetailResponse;
import com.company.employeeprofile.dto.response.EmployeeResponse;
import com.company.employeeprofile.entity.Employee;
import org.mapstruct.*;

/**
 * MapStruct mapper for Employee entity.
 * 
 * @author Employee Profile Team
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmployeeMapper {

    /**
     * Convert Employee entity to EmployeeResponse DTO.
     *
     * @param employee the employee entity
     * @return EmployeeResponse DTO
     */
    @Mapping(target = "fullName", expression = "java(employee.getFullName())")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "manager.id", target = "managerId")
    @Mapping(target = "managerName", expression = "java(employee.getManager() != null ? employee.getManager().getFullName() : null)")
    EmployeeResponse toResponse(Employee employee);

    /**
     * Convert Employee entity to EmployeeDetailResponse DTO.
     *
     * @param employee the employee entity
     * @return EmployeeDetailResponse DTO
     */
    @Mapping(target = "fullName", expression = "java(employee.getFullName())")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "manager.id", target = "managerId")
    @Mapping(target = "managerName", expression = "java(employee.getManager() != null ? employee.getManager().getFullName() : null)")
    EmployeeDetailResponse toDetailResponse(Employee employee);

    /**
     * Convert EmployeeCreateRequest DTO to Employee entity.
     * Note: Audit fields (createdAt, updatedAt, createdBy, updatedBy) are managed by JPA auditing
     *
     * @param request the create request
     * @return Employee entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "manager", ignore = true)
    @Mapping(target = "subordinates", ignore = true)
    @Mapping(target = "givenFeedback", ignore = true)
    @Mapping(target = "receivedFeedback", ignore = true)
    @Mapping(target = "absences", ignore = true)
    Employee toEntity(EmployeeCreateRequest request);

    /**
     * Update Employee entity from EmployeeUpdateRequest DTO.
     * Note: Audit fields (createdAt, updatedAt, createdBy, updatedBy) are managed by JPA auditing
     *
     * @param request the update request
     * @param employee the employee entity to update
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "manager", ignore = true)
    @Mapping(target = "subordinates", ignore = true)
    @Mapping(target = "givenFeedback", ignore = true)
    @Mapping(target = "receivedFeedback", ignore = true)
    @Mapping(target = "absences", ignore = true)
    void updateEntityFromRequest(EmployeeUpdateRequest request, @MappingTarget Employee employee);
}
