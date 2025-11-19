package com.company.employeeprofile.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO for authentication response containing JWT token and user info.
 * 
 * @author Employee Profile Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String type;
    private Long userId;
    private String username;
    private String email;
    private Set<String> roles;
    private Long employeeId;
    private String fullName;

    public AuthResponse(String token, Long userId, String username, String email, Set<String> roles, Long employeeId, String fullName) {
        this.token = token;
        this.type = "Bearer";
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.roles = roles;
        this.employeeId = employeeId;
        this.fullName = fullName;
    }
}
