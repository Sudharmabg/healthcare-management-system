package com.healthcare.healthcare_auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenValidationResponse {
    private boolean valid;
    private Long userId;
    private String roles;
    private String error;

    public static TokenValidationResponse valid(Long userId, String roles) {
        return new TokenValidationResponse(true, userId, roles, null);
    }

    public static TokenValidationResponse invalid(String error) {
        return new TokenValidationResponse(false, null, null, error);
    }
}