package com.company.employeeprofile.repository;

import com.company.employeeprofile.entity.Role;
import com.company.employeeprofile.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Role entity operations.
 * 
 * @author Employee Profile Team
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Find role by name.
     *
     * @param name the role name
     * @return Optional containing the role if found
     */
    Optional<Role> findByName(RoleName name);
}
