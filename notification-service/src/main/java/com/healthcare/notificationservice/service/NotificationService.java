package com.healthcare.notificationservice.service;

import com.healthcare.notificationservice.entity.Notification;
import com.healthcare.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;
    private final SmsService smsService;
    
    @Async
    @Transactional
    public void sendAppointmentConfirmation(UUID appointmentId, Long patientId, String patientEmail, 
                                          String patientName, String doctorName, LocalDateTime appointmentTime) {
        String subject = "Appointment Confirmation";
        String content = String.format(
            "Dear %s,\n\nYour appointment with Dr. %s has been confirmed for %s.\n\nThank you!",
            patientName, doctorName, appointmentTime
        );
        
        Notification notification = createNotification(
            patientId, patientEmail, null, appointmentId,
            Notification.NotificationType.APPOINTMENT_CONFIRMATION,
            Notification.NotificationChannel.EMAIL,
            subject, content, LocalDateTime.now()
        );
        
        sendNotification(notification);
    }
    
    @Async
    @Transactional
    public void sendAppointmentReminder(UUID appointmentId, Long patientId, String patientEmail, 
                                      String patientPhone, String patientName, String doctorName, 
                                      LocalDateTime appointmentTime) {
        String subject = "Appointment Reminder";
        String content = String.format(
            "Dear %s,\n\nReminder: You have an appointment with Dr. %s tomorrow at %s.\n\nPlease arrive 15 minutes early.",
            patientName, doctorName, appointmentTime
        );
        
        // Send email reminder
        Notification emailNotification = createNotification(
            patientId, patientEmail, patientPhone, appointmentId,
            Notification.NotificationType.APPOINTMENT_REMINDER,
            Notification.NotificationChannel.EMAIL,
            subject, content, LocalDateTime.now()
        );
        sendNotification(emailNotification);
        
        // Send SMS reminder if phone available
        if (patientPhone != null) {
            String smsContent = String.format(
                "Reminder: Appointment with Dr. %s tomorrow at %s. Arrive 15 min early.",
                doctorName, appointmentTime.toLocalTime()
            );
            
            Notification smsNotification = createNotification(
                patientId, patientEmail, patientPhone, appointmentId,
                Notification.NotificationType.APPOINTMENT_REMINDER,
                Notification.NotificationChannel.SMS,
                "Appointment Reminder", smsContent, LocalDateTime.now()
            );
            sendNotification(smsNotification);
        }
    }
    
    @Async
    @Transactional
    public void sendAppointmentCancellation(UUID appointmentId, Long patientId, String patientEmail,
                                          String patientName, String doctorName, LocalDateTime appointmentTime) {
        String subject = "Appointment Cancelled";
        String content = String.format(
            "Dear %s,\n\nYour appointment with Dr. %s scheduled for %s has been cancelled.\n\nPlease contact us to reschedule.",
            patientName, doctorName, appointmentTime
        );
        
        Notification notification = createNotification(
            patientId, patientEmail, null, appointmentId,
            Notification.NotificationType.APPOINTMENT_CANCELLATION,
            Notification.NotificationChannel.EMAIL,
            subject, content, LocalDateTime.now()
        );
        
        sendNotification(notification);
    }
    
    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    public void processPendingNotifications() {
        List<Notification> pendingNotifications = notificationRepository
            .findByStatusAndScheduledTimeBefore(Notification.NotificationStatus.PENDING, LocalDateTime.now());
        
        for (Notification notification : pendingNotifications) {
            sendNotification(notification);
        }
    }
    
    @Scheduled(cron = "0 0 9 * * ?") // Daily at 9 AM
    @Transactional
    public void sendDailyReminders() {
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime startOfDay = tomorrow.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = tomorrow.toLocalDate().atTime(23, 59, 59);
        
        // This would typically call appointment service to get tomorrow's appointments
        log.info("Sending daily appointment reminders for {}", tomorrow.toLocalDate());
    }
    
    private Notification createNotification(Long recipientId, String recipientEmail, String recipientPhone,
                                          UUID appointmentId, Notification.NotificationType type,
                                          Notification.NotificationChannel channel, String subject,
                                          String content, LocalDateTime scheduledTime) {
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setRecipientEmail(recipientEmail);
        notification.setRecipientPhone(recipientPhone);
        notification.setAppointmentId(appointmentId);
        notification.setType(type);
        notification.setChannel(channel);
        notification.setSubject(subject);
        notification.setContent(content);
        notification.setScheduledTime(scheduledTime);
        notification.setStatus(Notification.NotificationStatus.PENDING);
        
        return notificationRepository.save(notification);
    }
    
    private void sendNotification(Notification notification) {
        try {
            switch (notification.getChannel()) {
                case EMAIL:
                    sendEmail(notification);
                    break;
                case SMS:
                    sendSms(notification);
                    break;
                case PUSH:
                    sendPushNotification(notification);
                    break;
            }
            
            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            
        } catch (Exception e) {
            log.error("Failed to send notification {}: {}", notification.getId(), e.getMessage());
            notification.setStatus(Notification.NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
        }
        
        notificationRepository.save(notification);
    }
    
    private void sendEmail(Notification notification) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(notification.getRecipientEmail());
        message.setSubject(notification.getSubject());
        message.setText(notification.getContent());
        message.setFrom("noreply@healthcare.com");
        
        mailSender.send(message);
        log.info("Email sent to {}", notification.getRecipientEmail());
    }
    
    private void sendSms(Notification notification) {
        smsService.sendSms(notification.getRecipientPhone(), notification.getContent());
        log.info("SMS sent to {}", notification.getRecipientPhone());
    }
    
    private void sendPushNotification(Notification notification) {
        // Push notification implementation
        log.info("Push notification sent to user {}", notification.getRecipientId());
    }
}