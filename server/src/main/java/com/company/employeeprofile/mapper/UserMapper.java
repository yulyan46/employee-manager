package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.response.UserResponse;
import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * MapStruct mapper for User entity.
 * 
 * @author Employee Profile Team
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    /**
     * Convert User entity to UserResponse DTO.
     *
     * @param user the user entity
     * @return UserResponse DTO
     */
    @Mapping(source = "roles", target = "roles", qualifiedByName = "rolesToStringSet")
    @Mapping(source = "employee.id", target = "employeeId")
    UserResponse toResponse(User user);

    /**
     * Convert roles to set of role names.
     *
     * @param roles the set of roles
     * @return set of role names
     */
    @Named("rolesToStringSet")
    default Set<String> rolesToStringSet(Set<Role> roles) {
        if (roles == null) {
            return null;
        }
        return roles.stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());
    }
}
