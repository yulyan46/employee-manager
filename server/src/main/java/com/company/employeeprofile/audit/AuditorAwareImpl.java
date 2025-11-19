package com.company.employeeprofile.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implementation of AuditorAware to provide the current auditor (user).
 * This is used by JPA auditing to automatically populate createdBy and updatedBy fields.
 * 
 * @author Employee Profile Team
 */
@Component("auditorAware")
public class AuditorAwareImpl implements AuditorAware<String> {

    /**
     * Returns the current auditor (username) from the security context.
     * If no user is authenticated, returns "system" as default.
     * 
     * @return Optional containing the current username or "system"
     */
    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() 
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.of("system");
        }
        
        return Optional.of(authentication.getName());
    }
}
