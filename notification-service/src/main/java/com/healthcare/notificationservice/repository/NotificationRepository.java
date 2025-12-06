package com.healthcare.notificationservice.repository;

import com.healthcare.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
    
    List<Notification> findByStatusAndScheduledTimeBefore(Notification.NotificationStatus status, LocalDateTime time);
    
    List<Notification> findByAppointmentId(UUID appointmentId);
    
    List<Notification> findByTypeAndStatus(Notification.NotificationType type, Notification.NotificationStatus status);
    
    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' AND n.createdAt > :since")
    List<Notification> findFailedNotificationsSince(LocalDateTime since);
    
    long countByStatusAndCreatedAtBetween(Notification.NotificationStatus status, LocalDateTime start, LocalDateTime end);
}