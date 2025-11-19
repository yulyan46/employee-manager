package com.company.employeeprofile.exception;

/**
 * Exception thrown when trying to create a resource that already exists.
 * 
 * @author Employee Profile Team
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String entityName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: %s", entityName, fieldName, fieldValue));
    }
}
