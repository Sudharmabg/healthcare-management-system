package com.healthcare.healthcare_auth_service.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateDoctorResponse {
    private String message;
    private String email;
    private String name;
    private String temporaryPassword;
    private String role;
}