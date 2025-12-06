package com.healthcare.appointmentservice.websocket;

import com.healthcare.appointmentservice.dto.AppointmentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AppointmentWebSocketController {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    @MessageMapping("/appointment.subscribe")
    @SendToUser("/queue/appointments")
    public String subscribeToAppointments(Principal principal) {
        log.info("User {} subscribed to appointment updates", principal.getName());
        return "Subscribed to appointment updates";
    }
    
    @MessageMapping("/appointment.status")
    @SendTo("/topic/appointment-status")
    public AppointmentStatusUpdate handleAppointmentStatusUpdate(@Payload AppointmentStatusUpdate update) {
        log.info("Broadcasting appointment status update: {}", update);
        return update;
    }
    
    public void notifyAppointmentBooked(AppointmentResponse appointment) {
        AppointmentNotification notification = new AppointmentNotification(
            "APPOINTMENT_BOOKED",
            "New appointment booked",
            appointment,
            LocalDateTime.now()
        );
        
        // Notify doctor
        messagingTemplate.convertAndSendToUser(
            appointment.getDoctorId().toString(),
            "/queue/appointments",
            notification
        );
        
        // Notify patient
        messagingTemplate.convertAndSendToUser(
            appointment.getPatientId().toString(),
            "/queue/appointments",
            notification
        );
        
        log.info("Sent appointment booked notification for appointment: {}", appointment.getAppointmentId());
    }
    
    public void notifyAppointmentCancelled(AppointmentResponse appointment) {
        AppointmentNotification notification = new AppointmentNotification(
            "APPOINTMENT_CANCELLED",
            "Appointment has been cancelled",
            appointment,
            LocalDateTime.now()
        );
        
        // Notify both doctor and patient
        messagingTemplate.convertAndSendToUser(
            appointment.getDoctorId().toString(),
            "/queue/appointments",
            notification
        );
        
        messagingTemplate.convertAndSendToUser(
            appointment.getPatientId().toString(),
            "/queue/appointments",
            notification
        );
        
        log.info("Sent appointment cancelled notification for appointment: {}", appointment.getAppointmentId());
    }
    
    public void notifyAppointmentRescheduled(AppointmentResponse appointment, LocalDateTime oldTime) {
        AppointmentNotification notification = new AppointmentNotification(
            "APPOINTMENT_RESCHEDULED",
            String.format("Appointment rescheduled from %s to %s", oldTime, appointment.getAppointmentTime()),
            appointment,
            LocalDateTime.now()
        );
        
        // Notify both doctor and patient
        messagingTemplate.convertAndSendToUser(
            appointment.getDoctorId().toString(),
            "/queue/appointments",
            notification
        );
        
        messagingTemplate.convertAndSendToUser(
            appointment.getPatientId().toString(),
            "/queue/appointments",
            notification
        );
        
        log.info("Sent appointment rescheduled notification for appointment: {}", appointment.getAppointmentId());
    }
    
    public void notifyAppointmentReminder(Long userId, AppointmentResponse appointment) {
        AppointmentNotification notification = new AppointmentNotification(
            "APPOINTMENT_REMINDER",
            "You have an upcoming appointment",
            appointment,
            LocalDateTime.now()
        );
        
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/queue/reminders",
            notification
        );
        
        log.info("Sent appointment reminder to user: {}", userId);
    }
    
    public void broadcastSystemMessage(String message) {
        SystemMessage systemMessage = new SystemMessage(
            "SYSTEM_ANNOUNCEMENT",
            message,
            LocalDateTime.now()
        );
        
        messagingTemplate.convertAndSend("/topic/system", systemMessage);
        log.info("Broadcasted system message: {}", message);
    }
    
    // Inner classes for message types
    public static class AppointmentNotification {
        private String type;
        private String message;
        private AppointmentResponse appointment;
        private LocalDateTime timestamp;
        
        public AppointmentNotification(String type, String message, AppointmentResponse appointment, LocalDateTime timestamp) {
            this.type = type;
            this.message = message;
            this.appointment = appointment;
            this.timestamp = timestamp;
        }
        
        // Getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public AppointmentResponse getAppointment() { return appointment; }
        public void setAppointment(AppointmentResponse appointment) { this.appointment = appointment; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
    
    public static class AppointmentStatusUpdate {
        private UUID appointmentId;
        private String status;
        private String message;
        private LocalDateTime timestamp;
        
        // Getters and setters
        public UUID getAppointmentId() { return appointmentId; }
        public void setAppointmentId(UUID appointmentId) { this.appointmentId = appointmentId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
    
    public static class SystemMessage {
        private String type;
        private String message;
        private LocalDateTime timestamp;
        
        public SystemMessage(String type, String message, LocalDateTime timestamp) {
            this.type = type;
            this.message = message;
            this.timestamp = timestamp;
        }
        
        // Getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
}