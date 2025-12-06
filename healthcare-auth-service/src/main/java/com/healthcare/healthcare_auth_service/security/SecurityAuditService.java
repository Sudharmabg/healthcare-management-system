package com.healthcare.healthcare_auth_service.security;

import com.healthcare.healthcare_auth_service.entity.AuditLog;
import com.healthcare.healthcare_auth_service.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityAuditService {
    
    private final AuditLogRepository auditLogRepository;
    
    @Async
    public void logSecurityEvent(String eventType, Long userId, String ipAddress, 
                                String userAgent, Map<String, Object> details) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(userId);
            auditLog.setAction(eventType);
            auditLog.setEntity("SECURITY_EVENT");
            auditLog.setIpAddress(ipAddress);
            auditLog.setUserAgent(userAgent);
            auditLog.setDetails(details != null ? details.toString() : null);
            
            auditLogRepository.save(auditLog);
            
            // Log critical security events
            if (isCriticalSecurityEvent(eventType)) {
                log.warn("CRITICAL SECURITY EVENT: {} for user {} from IP {}", 
                    eventType, userId, ipAddress);
                
                // Send alert to security team
                sendSecurityAlert(eventType, userId, ipAddress, details);
            }
            
        } catch (Exception e) {
            log.error("Failed to log security event: {}", e.getMessage());
        }
    }
    
    public void logFailedLogin(String email, String ipAddress, String userAgent, String reason) {
        Map<String, Object> details = Map.of(
            "email", email,
            "reason", reason,
            "timestamp", LocalDateTime.now()
        );
        
        logSecurityEvent("FAILED_LOGIN", null, ipAddress, userAgent, details);
    }
    
    public void logSuccessfulLogin(Long userId, String ipAddress, String userAgent) {
        Map<String, Object> details = Map.of(
            "loginTime", LocalDateTime.now(),
            "method", "PASSWORD"
        );
        
        logSecurityEvent("SUCCESSFUL_LOGIN", userId, ipAddress, userAgent, details);
    }
    
    public void logPasswordChange(Long userId, String ipAddress, String userAgent) {
        Map<String, Object> details = Map.of(
            "changeTime", LocalDateTime.now(),
            "initiatedBy", "USER"
        );
        
        logSecurityEvent("PASSWORD_CHANGE", userId, ipAddress, userAgent, details);
    }
    
    public void logSuspiciousActivity(Long userId, String ipAddress, String activityType, 
                                    Map<String, Object> details) {
        logSecurityEvent("SUSPICIOUS_ACTIVITY", userId, ipAddress, null, 
            Map.of("activityType", activityType, "details", details));
    }
    
    public void logRateLimitExceeded(String clientId, String ipAddress, String endpoint) {
        Map<String, Object> details = Map.of(
            "clientId", clientId,
            "endpoint", endpoint,
            "timestamp", LocalDateTime.now()
        );
        
        logSecurityEvent("RATE_LIMIT_EXCEEDED", null, ipAddress, null, details);
    }
    
    public void logUnauthorizedAccess(Long userId, String ipAddress, String resource, String action) {
        Map<String, Object> details = Map.of(
            "resource", resource,
            "action", action,
            "timestamp", LocalDateTime.now()
        );
        
        logSecurityEvent("UNAUTHORIZED_ACCESS", userId, ipAddress, null, details);
    }
    
    public List<AuditLog> getSecurityEvents(LocalDateTime fromDate, LocalDateTime toDate, String eventType) {
        if (eventType != null) {
            return auditLogRepository.findByActionAndTimestampBetween(eventType, fromDate, toDate);
        }
        return auditLogRepository.findByTimestampBetween(fromDate, toDate);
    }
    
    public List<AuditLog> getSuspiciousActivities(LocalDateTime fromDate, LocalDateTime toDate) {
        List<String> suspiciousEvents = List.of(
            "FAILED_LOGIN", "RATE_LIMIT_EXCEEDED", "UNAUTHORIZED_ACCESS", 
            "SUSPICIOUS_ACTIVITY", "MULTIPLE_LOGIN_ATTEMPTS"
        );
        
        return auditLogRepository.findByActionInAndTimestampBetween(suspiciousEvents, fromDate, toDate);
    }
    
    public Map<String, Long> getSecurityEventStats(LocalDateTime fromDate, LocalDateTime toDate) {
        List<AuditLog> events = auditLogRepository.findByTimestampBetween(fromDate, toDate);
        
        return events.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                AuditLog::getAction,
                java.util.stream.Collectors.counting()
            ));
    }
    
    private boolean isCriticalSecurityEvent(String eventType) {
        return List.of(
            "MULTIPLE_FAILED_LOGINS",
            "SUSPICIOUS_ACTIVITY", 
            "UNAUTHORIZED_ACCESS",
            "ACCOUNT_LOCKOUT",
            "PRIVILEGE_ESCALATION"
        ).contains(eventType);
    }
    
    private void sendSecurityAlert(String eventType, Long userId, String ipAddress, 
                                 Map<String, Object> details) {
        // Implement security alert mechanism
        // This could send emails, Slack notifications, or integrate with SIEM systems
        log.error("SECURITY ALERT: {} - User: {}, IP: {}, Details: {}", 
            eventType, userId, ipAddress, details);
        
        // Example: Send to security monitoring system
        // securityMonitoringService.sendAlert(eventType, userId, ipAddress, details);
    }
}