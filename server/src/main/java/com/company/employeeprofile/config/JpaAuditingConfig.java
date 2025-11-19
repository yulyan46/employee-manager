package com.company.employeeprofile.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class to enable JPA Auditing.
 * This allows automatic population of audit fields (createdAt, createdBy, updatedAt, updatedBy)
 * in entities that extend BaseAuditableEntity.
 * 
 * @author Employee Profile Team
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditingConfig {
}
