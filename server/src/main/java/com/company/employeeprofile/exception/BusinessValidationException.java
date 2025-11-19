package com.company.employeeprofile.exception;

/**
 * Exception thrown when business validation rules are violated.
 * 
 * @author Employee Profile Team
 */
public class BusinessValidationException extends RuntimeException {

    public BusinessValidationException(String message) {
        super(message);
    }
}
