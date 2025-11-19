package com.company.employeeprofile.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestPasswordMatch {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String rawPassword = "Admin@123";
        String storedHash = "$2a$10$DMNcucgCGjCYqPpkRdM29.a15hSmiuspQYavFAnkwbnXjOY5VvtKG";
        
        boolean matches = encoder.matches(rawPassword, storedHash);
        
        System.out.println("Raw Password: " + rawPassword);
        System.out.println("Stored Hash: " + storedHash);
        System.out.println("Matches: " + matches);
    }
}
