-- Notification Service Database Schema

CREATE DATABASE IF NOT EXISTS healthcare_notifications;
USE healthcare_notifications;

-- Notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id BINARY(16) PRIMARY KEY,
    recipient_id BIGINT NOT NULL,
    recipient_email VARCHAR(255) NOT NULL,
    recipient_phone VARCHAR(20),
    type ENUM('APPOINTMENT_CONFIRMATION', 'APPOINTMENT_REMINDER', 'APPOINTMENT_CANCELLATION', 
              'APPOINTMENT_RESCHEDULED', 'PAYMENT_CONFIRMATION', 'MEDICAL_REPORT_READY') NOT NULL,
    channel ENUM('EMAIL', 'SMS', 'PUSH') NOT NULL,
    subject VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    status ENUM('PENDING', 'SENT', 'FAILED', 'CANCELLED') DEFAULT 'PENDING',
    appointment_id BINARY(16),
    scheduled_time DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    sent_at DATETIME,
    error_message TEXT,
    INDEX idx_recipient_id (recipient_id),
    INDEX idx_status (status),
    INDEX idx_scheduled_time (scheduled_time),
    INDEX idx_appointment_id (appointment_id),
    INDEX idx_created_at (created_at)
);

-- Notification templates table
CREATE TABLE IF NOT EXISTS notification_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type ENUM('APPOINTMENT_CONFIRMATION', 'APPOINTMENT_REMINDER', 'APPOINTMENT_CANCELLATION', 
              'APPOINTMENT_RESCHEDULED', 'PAYMENT_CONFIRMATION', 'MEDICAL_REPORT_READY') NOT NULL,
    channel ENUM('EMAIL', 'SMS', 'PUSH') NOT NULL,
    subject_template VARCHAR(255),
    content_template TEXT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_type_channel (type, channel)
);

-- Insert default templates
INSERT INTO notification_templates (type, channel, subject_template, content_template) VALUES
('APPOINTMENT_CONFIRMATION', 'EMAIL', 'Appointment Confirmation', 
 'Dear {{patientName}},\n\nYour appointment with Dr. {{doctorName}} has been confirmed for {{appointmentTime}}.\n\nThank you!'),
('APPOINTMENT_REMINDER', 'EMAIL', 'Appointment Reminder', 
 'Dear {{patientName}},\n\nReminder: You have an appointment with Dr. {{doctorName}} tomorrow at {{appointmentTime}}.\n\nPlease arrive 15 minutes early.'),
('APPOINTMENT_REMINDER', 'SMS', 'Appointment Reminder', 
 'Reminder: Appointment with Dr. {{doctorName}} tomorrow at {{appointmentTime}}. Arrive 15 min early.'),
('APPOINTMENT_CANCELLATION', 'EMAIL', 'Appointment Cancelled', 
 'Dear {{patientName}},\n\nYour appointment with Dr. {{doctorName}} scheduled for {{appointmentTime}} has been cancelled.\n\nPlease contact us to reschedule.');