package com.healthcare.appointmentservice.service;

import com.healthcare.appointmentservice.dto.TokenValidationResponse;
import com.healthcare.appointmentservice.dto.UserSearchResponse;
import com.healthcare.appointmentservice.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Value("${auth.service.url}")
    private String authServiceUrl;

    @Value("${auth.service.validate-token-endpoint}")
    private String validateTokenEndpoint;

    private final RestTemplate restTemplate = new RestTemplate();

    public UserPrincipal validateToken(String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<TokenValidationResponse> response = restTemplate.exchange(
                authServiceUrl + validateTokenEndpoint,
                HttpMethod.POST,
                entity,
                TokenValidationResponse.class
            );

            TokenValidationResponse validationResponse = response.getBody();
            if (validationResponse != null && validationResponse.isValid()) {
                return new UserPrincipal(validationResponse.getUserId(), validationResponse.getRoles());
            }
        } catch (Exception e) {
            throw new RuntimeException("Token validation failed: " + e.getMessage());
        }
        return null;
    }

    public List<UserSearchResponse> searchUsers(String name, String role) {
        // TODO: Implement when auth service has search endpoint
        // For now, return mock data or empty list
        return List.of();
    }
}