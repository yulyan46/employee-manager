package com.company.employeeprofile.util;

/**
 * Application-wide constants.
 * 
 * @author Employee Profile Team
 */
public final class Constants {

    private Constants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    // Role names
    public static final String ROLE_EMPLOYEE = "ROLE_EMPLOYEE";
    public static final String ROLE_MANAGER = "ROLE_MANAGER";
    public static final String ROLE_COWORKER = "ROLE_COWORKER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    // Pagination defaults
    public static final int MAX_PAGE_SIZE = 100;
}
