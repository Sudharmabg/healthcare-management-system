package com.healthcare.healthcare_auth_service.service;

import com.healthcare.healthcare_auth_service.dto.*;
import com.healthcare.healthcare_auth_service.entity.*;
import com.healthcare.healthcare_auth_service.repository.*;
import com.healthcare.healthcare_auth_service.util.JwtUtil;
import com.healthcare.healthcare_auth_service.util.PasswordGenerator;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final PasswordGenerator passwordGenerator;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Transactional
    @CacheEvict(value = "users", key = "#request.email")
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Block direct doctor registration
        if (request.getRole() == User.Role.DOCTOR) {
            throw new RuntimeException("Doctor accounts can only be created by administrators");
        }

        // Block admin user creation
        if (request.getRole() == User.Role.ADMIN) {
            throw new RuntimeException("Admin user creation is not allowed");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setRole(request.getRole());
        user.setProvider(User.Provider.LOCAL);

        userRepository.save(user);

        // Generate tokens for auto-login
        String accessToken = jwtUtil.generateToken(user);
        String refreshToken = createRefreshToken(user);

        // Audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(user.getId());
        auditLog.setAction("SIGNUP");
        auditLog.setEntity("User");
        auditLog.setEntityId(user.getId().toString());
        auditLogRepository.save(auditLog);

        return createAuthResponse(accessToken, refreshToken, user);
    }

    @Transactional
    @CacheEvict(value = "users", key = "#request.email")
    public CreateDoctorResponse createDoctor(CreateDoctorRequest request, Long adminUserId) {
        System.out.println("CREATE_DOCTOR STEP 1: Starting doctor creation process");
        System.out.println("CREATE_DOCTOR STEP 2: Admin user ID: " + adminUserId);
        System.out.println("CREATE_DOCTOR STEP 3: Doctor email: " + request.getEmail());
        System.out.println("CREATE_DOCTOR STEP 4: Doctor name: " + request.getName());
        
        try {
            System.out.println("CREATE_DOCTOR STEP 5: Checking if email already exists");
            if (userRepository.existsByEmail(request.getEmail())) {
                System.out.println("CREATE_DOCTOR ERROR: Email already exists");
                throw new RuntimeException("Email already exists");
            }
            
            System.out.println("CREATE_DOCTOR STEP 6: Email is available, generating password");
            String temporaryPassword = passwordGenerator.generatePassword(8);
            System.out.println("CREATE_DOCTOR STEP 7: Generated temporary password: " + temporaryPassword);
            
            System.out.println("CREATE_DOCTOR STEP 8: Creating doctor user object");
            User doctor = new User();
            doctor.setEmail(request.getEmail());
            doctor.setPassword(passwordEncoder.encode(temporaryPassword));
            doctor.setName(request.getName());
            doctor.setRole(User.Role.DOCTOR);
            doctor.setProvider(User.Provider.LOCAL);
            
            System.out.println("CREATE_DOCTOR STEP 9: Saving doctor to database");
            userRepository.save(doctor);
            System.out.println("CREATE_DOCTOR STEP 10: Doctor saved with ID: " + doctor.getId());
            
            System.out.println("CREATE_DOCTOR STEP 11: Creating audit log");
            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(adminUserId);
            auditLog.setAction("CREATE_DOCTOR");
            auditLog.setEntity("User");
            auditLog.setEntityId(doctor.getId().toString());
            auditLogRepository.save(auditLog);
            System.out.println("CREATE_DOCTOR STEP 12: Audit log saved");
            
            System.out.println("CREATE_DOCTOR STEP 13: Creating response object");
            CreateDoctorResponse response = new CreateDoctorResponse(
                "Doctor account created successfully",
                doctor.getEmail(),
                doctor.getName(),
                temporaryPassword,
                doctor.getRole().name()
            );
            
            System.out.println("CREATE_DOCTOR COMPLETE: Doctor creation successful");
            return response;
            
        } catch (Exception e) {
            System.out.println("CREATE_DOCTOR ERROR: Exception occurred - " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        try {
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new RuntimeException("Invalid credentials");
            }

            String accessToken = jwtUtil.generateToken(user);
            String refreshToken = createRefreshToken(user);

            // Log successful attempt
            logLoginAttempt(user.getId(), request.getEmail(), true, ipAddress);

            // Audit log
            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(user.getId());
            auditLog.setAction("LOGIN");
            auditLog.setEntity("User");
            auditLog.setEntityId(user.getId().toString());
            auditLog.setIpAddress(ipAddress);
            auditLogRepository.save(auditLog);

            return createAuthResponse(accessToken, refreshToken, user);

        } catch (Exception e) {
            // Log failed attempt
            User user = userRepository.findByEmail(request.getEmail()).orElse(null);
            logLoginAttempt(user != null ? user.getId() : null, request.getEmail(), false, ipAddress);
            throw new RuntimeException("Invalid credentials");
        }
    }

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }

        String newAccessToken = jwtUtil.generateToken(token.getUser());
        return createAuthResponse(newAccessToken, refreshToken, token.getUser());
    }

    @Transactional
    @CacheEvict(value = "refreshTokens", key = "#refreshToken")
    public void logout(String refreshToken) {
        System.out.println("LOGOUT STEP 1: Starting logout process with token: " + refreshToken);
        
        try {
            System.out.println("LOGOUT STEP 2: Searching for refresh token in database");
            RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                    .orElseThrow(() -> {
                        System.out.println("LOGOUT ERROR: Refresh token not found in database");
                        return new RuntimeException("Invalid refresh token");
                    });
            
            System.out.println("LOGOUT STEP 3: Found refresh token for user ID: " + token.getUser().getId());
            System.out.println("LOGOUT STEP 4: Deleting refresh token from database");
            
            refreshTokenRepository.delete(token);
            
            System.out.println("LOGOUT STEP 5: Successfully deleted refresh token");
            System.out.println("LOGOUT COMPLETE: User logged out successfully");
            
        } catch (Exception e) {
            System.out.println("LOGOUT ERROR: Exception occurred - " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private String createRefreshToken(User user) {
        // Delete existing refresh tokens for user
        refreshTokenRepository.deleteByUserId(user.getId());

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));

        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    private AuthResponse createAuthResponse(String accessToken, String refreshToken, User user) {
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setEmail(user.getEmail());
        userInfo.setName(user.getName());
        userInfo.setRole(user.getRole().name());

        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(1800L); // 30 minutes
        response.setUser(userInfo);

        return response;
    }

    private void logLoginAttempt(Long userId, String email, boolean success, String ipAddress) {
        LoginAttempt attempt = new LoginAttempt();
        attempt.setUserId(userId);
        attempt.setEmail(email);
        attempt.setSuccess(success);
        attempt.setIpAddress(ipAddress);
        loginAttemptRepository.save(attempt);
    }

    public TokenValidationResponse validateToken(String token) {
        try {
            if (!jwtUtil.isTokenValid(token)) {
                return TokenValidationResponse.invalid("Token is invalid or expired");
            }

            String email = jwtUtil.extractUsername(token);
            User user = userRepository.findByEmail(email)
                    .orElse(null);

            if (user == null) {
                return TokenValidationResponse.invalid("User not found");
            }

            return TokenValidationResponse.valid(user.getId(), user.getRole().name());
        } catch (Exception e) {
            return TokenValidationResponse.invalid("Token validation error: " + e.getMessage());
        }
    }
}