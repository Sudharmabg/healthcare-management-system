package com.healthcare.healthcare_auth_service.controller;

import com.healthcare.healthcare_auth_service.dto.*;
import com.healthcare.healthcare_auth_service.entity.User;
import com.healthcare.healthcare_auth_service.service.AuthService;
import com.healthcare.healthcare_auth_service.service.GoogleOAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final GoogleOAuthService googleOAuthService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        try {
            AuthResponse response = authService.signup(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @PostMapping("/admin/create-doctor")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createDoctor(@Valid @RequestBody CreateDoctorRequest request, 
                                         @AuthenticationPrincipal User admin) {
        System.out.println("CONTROLLER STEP 1: Create doctor endpoint called");
        System.out.println("CONTROLLER STEP 2: Admin user: " + admin.getEmail() + " (ID: " + admin.getId() + ")");
        System.out.println("CONTROLLER STEP 3: Request body - Email: " + request.getEmail() + ", Name: " + request.getName());
        
        try {
            System.out.println("CONTROLLER STEP 4: Calling authService.createDoctor()");
            CreateDoctorResponse response = authService.createDoctor(request, admin.getId());
            System.out.println("CONTROLLER STEP 5: Doctor creation successful");
            System.out.println("CONTROLLER STEP 6: Returning response with temporary password");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("CONTROLLER ERROR: Exception in create doctor - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String ipAddress = getClientIpAddress(httpRequest);
        AuthResponse response = authService.login(request, ipAddress);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/google")
    public ResponseEntity<Map<String, String>> googleLogin() {
        // Redirect to Google OAuth2 authorization URL
        String googleAuthUrl = "http://localhost:8080/oauth2/authorization/google";
        return ResponseEntity.ok(Map.of("authUrl", googleAuthUrl));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        AuthResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody Map<String, String> request) {
        System.out.println("CONTROLLER STEP 1: Logout endpoint called");
        System.out.println("CONTROLLER STEP 2: Request body: " + request);
        
        String refreshToken = request.get("refreshToken");
        System.out.println("CONTROLLER STEP 3: Extracted refresh token: " + refreshToken);
        
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            System.out.println("CONTROLLER ERROR: Refresh token is null or empty");
            return ResponseEntity.badRequest().body(Map.of("error", "Refresh token is required"));
        }
        
        try {
            System.out.println("CONTROLLER STEP 4: Calling authService.logout()");
            authService.logout(refreshToken);
            System.out.println("CONTROLLER STEP 5: AuthService logout completed successfully");
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        } catch (Exception e) {
            System.out.println("CONTROLLER ERROR: Exception in logout - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse.UserInfo> getCurrentUser(@AuthenticationPrincipal User user) {
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setEmail(user.getEmail());
        userInfo.setName(user.getName());
        userInfo.setRole(user.getRole().name());
        return ResponseEntity.ok(userInfo);
    }

    @PostMapping("/validate-token")
    public ResponseEntity<TokenValidationResponse> validateToken(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.ok(TokenValidationResponse.invalid("Missing or invalid Authorization header"));
            }

            String token = authHeader.substring(7);
            TokenValidationResponse response = authService.validateToken(token);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(TokenValidationResponse.invalid("Token validation failed: " + e.getMessage()));
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> response = new HashMap<>();
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        response.put("error", "Validation failed");
        response.put("details", errors);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}