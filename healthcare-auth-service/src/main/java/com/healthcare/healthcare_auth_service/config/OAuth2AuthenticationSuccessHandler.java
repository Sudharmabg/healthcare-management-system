package com.healthcare.healthcare_auth_service.config;

import com.healthcare.healthcare_auth_service.service.GoogleOAuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final GoogleOAuthService googleOAuthService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, 
                                      Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        
        try {
            var authResponse = googleOAuthService.processOAuthUser(oAuth2User);
            
            // Return JSON response instead of redirect
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(String.format(
                "{\"message\":\"Google OAuth successful\",\"accessToken\":\"%s\",\"refreshToken\":\"%s\",\"user\":{\"email\":\"%s\",\"name\":\"%s\",\"role\":\"%s\"}}",
                authResponse.getAccessToken(),
                authResponse.getRefreshToken(),
                authResponse.getUser().getEmail(),
                authResponse.getUser().getName(),
                authResponse.getUser().getRole()
            ));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"OAuth authentication failed\"}");
        }
    }
}