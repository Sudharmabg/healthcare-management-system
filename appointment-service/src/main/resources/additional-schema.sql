-- Additional schema for appointment service enhancements

-- Add appointment validation and WebSocket support tables

-- Appointment validation rules table
CREATE TABLE IF NOT EXISTS appointment_validation_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(100) NOT NULL UNIQUE,
    rule_type ENUM('BUSINESS_HOURS', 'ADVANCE_BOOKING', 'DURATION', 'AVAILABILITY') NOT NULL,
    rule_value VARCHAR(255) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default validation rules
INSERT INTO appointment_validation_rules (rule_name, rule_type, rule_value) VALUES
('business_hours_start', 'BUSINESS_HOURS', '09:00'),
('business_hours_end', 'BUSINESS_HOURS', '17:00'),
('min_advance_hours', 'ADVANCE_BOOKING', '2'),
('max_advance_days', 'ADVANCE_BOOKING', '30'),
('default_duration_minutes', 'DURATION', '30'),
('weekend_booking_allowed', 'AVAILABILITY', 'false');

-- WebSocket sessions table (for tracking active connections)
CREATE TABLE IF NOT EXISTS websocket_sessions (
    session_id VARCHAR(255) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_role VARCHAR(50) NOT NULL,
    connected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_user_id (user_id),
    INDEX idx_connected_at (connected_at)
);

-- Real-time notifications table
CREATE TABLE IF NOT EXISTS realtime_notifications (
    notification_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    appointment_id UUID,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP,
    INDEX idx_recipient_id (recipient_id),
    INDEX idx_created_at (created_at),
    INDEX idx_is_read (is_read)
);

-- Appointment reminders table
CREATE TABLE IF NOT EXISTS appointment_reminders (
    reminder_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    appointment_id UUID NOT NULL,
    reminder_type ENUM('EMAIL', 'SMS', 'PUSH', 'WEBSOCKET') NOT NULL,
    scheduled_time TIMESTAMP NOT NULL,
    sent_time TIMESTAMP,
    status ENUM('PENDING', 'SENT', 'FAILED') DEFAULT 'PENDING',
    retry_count INT DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_appointment_id (appointment_id),
    INDEX idx_scheduled_time (scheduled_time),
    INDEX idx_status (status)
);