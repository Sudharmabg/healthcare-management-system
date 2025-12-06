package com.healthcare.healthcare_auth_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitingFilter extends OncePerRequestFilter {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    // Rate limiting configurations
    private static final int LOGIN_ATTEMPTS_LIMIT = 5;
    private static final int LOGIN_WINDOW_MINUTES = 15;
    private static final int API_REQUESTS_LIMIT = 100;
    private static final int API_WINDOW_MINUTES = 1;
    private static final int SIGNUP_ATTEMPTS_LIMIT = 3;
    private static final int SIGNUP_WINDOW_HOURS = 1;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String clientId = getClientIdentifier(request);
        String requestPath = request.getRequestURI();
        String method = request.getMethod();
        
        try {
            if (isLoginRequest(requestPath, method)) {
                if (!checkLoginRateLimit(clientId)) {
                    handleRateLimitExceeded(response, "Too many login attempts. Please try again later.");
                    return;
                }
            } else if (isSignupRequest(requestPath, method)) {
                if (!checkSignupRateLimit(clientId)) {
                    handleRateLimitExceeded(response, "Too many signup attempts. Please try again later.");
                    return;
                }
            } else if (isApiRequest(requestPath)) {
                if (!checkApiRateLimit(clientId)) {
                    handleRateLimitExceeded(response, "API rate limit exceeded. Please slow down.");
                    return;
                }
            }
            
            filterChain.doFilter(request, response);
            
        } catch (Exception e) {
            log.error("Error in rate limiting filter: {}", e.getMessage());
            filterChain.doFilter(request, response);
        }
    }
    
    private boolean checkLoginRateLimit(String clientId) {
        String key = "login_attempts:" + clientId;
        return checkRateLimit(key, LOGIN_ATTEMPTS_LIMIT, LOGIN_WINDOW_MINUTES, TimeUnit.MINUTES);
    }
    
    private boolean checkSignupRateLimit(String clientId) {
        String key = "signup_attempts:" + clientId;
        return checkRateLimit(key, SIGNUP_ATTEMPTS_LIMIT, SIGNUP_WINDOW_HOURS, TimeUnit.HOURS);
    }
    
    private boolean checkApiRateLimit(String clientId) {
        String key = "api_requests:" + clientId;
        return checkRateLimit(key, API_REQUESTS_LIMIT, API_WINDOW_MINUTES, TimeUnit.MINUTES);
    }
    
    private boolean checkRateLimit(String key, int limit, int windowSize, TimeUnit timeUnit) {
        try {
            String currentCountStr = redisTemplate.opsForValue().get(key);
            int currentCount = currentCountStr != null ? Integer.parseInt(currentCountStr) : 0;
            
            if (currentCount >= limit) {
                log.warn("Rate limit exceeded for key: {} (current: {}, limit: {})", key, currentCount, limit);
                return false;
            }
            
            // Increment counter
            if (currentCount == 0) {
                // First request in window - set with expiration
                redisTemplate.opsForValue().set(key, "1", Duration.ofSeconds(timeUnit.toSeconds(windowSize)));
            } else {
                // Increment existing counter
                redisTemplate.opsForValue().increment(key);
            }
            
            return true;
            
        } catch (Exception e) {
            log.error("Error checking rate limit for key {}: {}", key, e.getMessage());
            // Allow request if Redis is down
            return true;
        }
    }
    
    private String getClientIdentifier(HttpServletRequest request) {
        // Try to get user ID from JWT token first
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                // Extract user ID from token (implement JWT parsing)
                String userId = extractUserIdFromToken(token);
                if (userId != null) {
                    return "user:" + userId;
                }
            } catch (Exception e) {
                log.debug("Could not extract user ID from token: {}", e.getMessage());
            }
        }
        
        // Fall back to IP address
        return "ip:" + getClientIpAddress(request);
    }
    
    private String extractUserIdFromToken(String token) {
        // Implement JWT token parsing to extract user ID
        // This is a placeholder - implement actual JWT parsing
        return null;
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
    
    private boolean isLoginRequest(String path, String method) {
        return "POST".equals(method) && path.contains("/auth/login");
    }
    
    private boolean isSignupRequest(String path, String method) {
        return "POST".equals(method) && path.contains("/auth/signup");
    }
    
    private boolean isApiRequest(String path) {
        return path.startsWith("/api/") || path.startsWith("/auth/");
    }
    
    private void handleRateLimitExceeded(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_TOO_MANY_REQUESTS);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String jsonResponse = String.format(
            "{\"error\": \"Rate limit exceeded\", \"message\": \"%s\", \"timestamp\": \"%s\"}", 
            message, java.time.Instant.now()
        );
        
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
        
        log.warn("Rate limit exceeded: {}", message);
    }
}