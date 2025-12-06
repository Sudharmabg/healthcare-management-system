-- Payment Service Database Schema

CREATE DATABASE IF NOT EXISTS healthcare_payments;
USE healthcare_payments;

-- Payments table
CREATE TABLE IF NOT EXISTS payments (
    payment_id BINARY(16) PRIMARY KEY,
    appointment_id BINARY(16) NOT NULL,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    payment_method ENUM('CREDIT_CARD', 'DEBIT_CARD', 'PAYPAL', 'STRIPE', 'BANK_TRANSFER', 'CASH', 'INSURANCE') NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELLED', 'REFUNDED', 'PARTIALLY_REFUNDED') DEFAULT 'PENDING',
    transaction_id VARCHAR(255),
    payment_gateway VARCHAR(50),
    gateway_response TEXT,
    failure_reason TEXT,
    refund_amount DECIMAL(10,2),
    refund_reason TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    processed_at DATETIME,
    INDEX idx_appointment_id (appointment_id),
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_transaction_id (transaction_id)
);

-- Payment methods table
CREATE TABLE IF NOT EXISTS payment_methods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    method_type ENUM('CREDIT_CARD', 'DEBIT_CARD', 'BANK_ACCOUNT') NOT NULL,
    provider VARCHAR(50) NOT NULL,
    last_four_digits VARCHAR(4),
    expiry_month INT,
    expiry_year INT,
    is_default BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
);

-- Payment audit table
CREATE TABLE IF NOT EXISTS payment_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_id BINARY(16) NOT NULL,
    action ENUM('CREATED', 'PROCESSED', 'FAILED', 'REFUNDED', 'CANCELLED') NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50),
    changed_by BIGINT,
    change_reason TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_payment_id (payment_id),
    INDEX idx_created_at (created_at)
);

-- Payment fees table
CREATE TABLE IF NOT EXISTS payment_fees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_method ENUM('CREDIT_CARD', 'DEBIT_CARD', 'PAYPAL', 'STRIPE', 'BANK_TRANSFER', 'CASH', 'INSURANCE') NOT NULL,
    fee_type ENUM('PERCENTAGE', 'FIXED') NOT NULL,
    fee_value DECIMAL(5,4) NOT NULL,
    minimum_fee DECIMAL(10,2) DEFAULT 0,
    maximum_fee DECIMAL(10,2),
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert default payment fees
INSERT INTO payment_fees (payment_method, fee_type, fee_value, minimum_fee, maximum_fee) VALUES
('CREDIT_CARD', 'PERCENTAGE', 0.029, 0.30, NULL),
('DEBIT_CARD', 'PERCENTAGE', 0.025, 0.25, NULL),
('PAYPAL', 'PERCENTAGE', 0.034, 0.35, NULL),
('STRIPE', 'PERCENTAGE', 0.029, 0.30, NULL),
('BANK_TRANSFER', 'FIXED', 1.00, 1.00, 1.00),
('CASH', 'FIXED', 0.00, 0.00, 0.00),
('INSURANCE', 'FIXED', 0.00, 0.00, 0.00);