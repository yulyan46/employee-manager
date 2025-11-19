package com.company.employeeprofile.exception;

/**
 * Exception thrown when a user tries to access a resource they don't have permission for.
 * 
 * @author Employee Profile Team
 */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException() {
        super("You don't have permission to access this resource");
    }
}
