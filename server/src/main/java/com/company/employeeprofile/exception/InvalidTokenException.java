package com.company.employeeprofile.exception;

/**
 * Exception thrown when JWT token is invalid or expired.
 * 
 * @author Employee Profile Team
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException() {
        super("Invalid or expired token");
    }
}
