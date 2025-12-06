package com.healthcare.healthcare_auth_service.service;

import com.healthcare.healthcare_auth_service.dto.AuthResponse;
import com.healthcare.healthcare_auth_service.entity.RefreshToken;
import com.healthcare.healthcare_auth_service.entity.User;
import com.healthcare.healthcare_auth_service.repository.RefreshTokenRepository;
import com.healthcare.healthcare_auth_service.repository.UserRepository;
import com.healthcare.healthcare_auth_service.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoogleOAuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse processOAuthUser(OAuth2User oAuth2User) {
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> createGoogleUser(email, name));

        String accessToken = jwtUtil.generateToken(user);
        String refreshToken = createRefreshToken(user);

        return createAuthResponse(accessToken, refreshToken, user);
    }

    private User createGoogleUser(String email, String name) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setRole(User.Role.PATIENT);
        user.setProvider(User.Provider.GOOGLE);
        return userRepository.save(user);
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
        response.setExpiresIn(86400L);
        response.setUser(userInfo);

        return response;
    }
}