-- Medical Records Service Database Schema

CREATE DATABASE IF NOT EXISTS healthcare_medical_records;
USE healthcare_medical_records;

-- Medical records table
CREATE TABLE IF NOT EXISTS medical_records (
    record_id BINARY(16) PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    appointment_id BINARY(16),
    visit_date DATETIME NOT NULL,
    chief_complaint TEXT,
    history_of_present_illness TEXT,
    physical_examination TEXT,
    diagnosis TEXT,
    treatment_plan TEXT,
    prescription TEXT,
    follow_up_instructions TEXT,
    next_appointment_date DATETIME,
    record_status ENUM('DRAFT', 'COMPLETED', 'REVIEWED', 'ARCHIVED') DEFAULT 'DRAFT',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_appointment_id (appointment_id),
    INDEX idx_visit_date (visit_date),
    INDEX idx_record_status (record_status)
);

-- Vital signs table
CREATE TABLE IF NOT EXISTS vital_signs (
    vital_id BINARY(16) PRIMARY KEY,
    record_id BINARY(16) NOT NULL,
    systolic_bp INT,
    diastolic_bp INT,
    heart_rate INT,
    temperature DECIMAL(4,1),
    respiratory_rate INT,
    oxygen_saturation INT,
    weight DECIMAL(5,2),
    height DECIMAL(5,2),
    bmi DECIMAL(4,1),
    recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    recorded_by BIGINT,
    FOREIGN KEY (record_id) REFERENCES medical_records(record_id) ON DELETE CASCADE,
    INDEX idx_record_id (record_id),
    INDEX idx_recorded_at (recorded_at)
);

-- Lab results table
CREATE TABLE IF NOT EXISTS lab_results (
    result_id BINARY(16) PRIMARY KEY,
    record_id BINARY(16) NOT NULL,
    test_name VARCHAR(255) NOT NULL,
    test_type VARCHAR(100),
    result_value VARCHAR(255),
    reference_range VARCHAR(255),
    unit VARCHAR(50),
    status ENUM('NORMAL', 'ABNORMAL', 'CRITICAL') DEFAULT 'NORMAL',
    lab_name VARCHAR(255),
    test_date DATETIME,
    result_date DATETIME,
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (record_id) REFERENCES medical_records(record_id) ON DELETE CASCADE,
    INDEX idx_record_id (record_id),
    INDEX idx_test_date (test_date),
    INDEX idx_status (status)
);

-- Medications table
CREATE TABLE IF NOT EXISTS medications (
    medication_id BINARY(16) PRIMARY KEY,
    record_id BINARY(16) NOT NULL,
    medication_name VARCHAR(255) NOT NULL,
    dosage VARCHAR(100),
    frequency VARCHAR(100),
    duration VARCHAR(100),
    instructions TEXT,
    start_date DATE,
    end_date DATE,
    prescribed_by BIGINT,
    status ENUM('ACTIVE', 'COMPLETED', 'DISCONTINUED', 'ON_HOLD') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (record_id) REFERENCES medical_records(record_id) ON DELETE CASCADE,
    INDEX idx_record_id (record_id),
    INDEX idx_medication_name (medication_name),
    INDEX idx_status (status),
    INDEX idx_start_date (start_date)
);

-- Allergies table
CREATE TABLE IF NOT EXISTS allergies (
    allergy_id BINARY(16) PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    allergen VARCHAR(255) NOT NULL,
    allergy_type ENUM('DRUG', 'FOOD', 'ENVIRONMENTAL', 'OTHER') NOT NULL,
    severity ENUM('MILD', 'MODERATE', 'SEVERE', 'LIFE_THREATENING') NOT NULL,
    reaction TEXT,
    onset_date DATE,
    notes TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_patient_id (patient_id),
    INDEX idx_allergy_type (allergy_type),
    INDEX idx_severity (severity)
);

-- Medical history table
CREATE TABLE IF NOT EXISTS medical_history (
    history_id BINARY(16) PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    condition_name VARCHAR(255) NOT NULL,
    condition_type ENUM('CHRONIC', 'ACUTE', 'RESOLVED') NOT NULL,
    diagnosis_date DATE,
    resolution_date DATE,
    severity ENUM('MILD', 'MODERATE', 'SEVERE') DEFAULT 'MILD',
    notes TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_patient_id (patient_id),
    INDEX idx_condition_type (condition_type),
    INDEX idx_diagnosis_date (diagnosis_date)
);

-- Family history table
CREATE TABLE IF NOT EXISTS family_history (
    family_history_id BINARY(16) PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    relationship ENUM('PARENT', 'SIBLING', 'GRANDPARENT', 'AUNT_UNCLE', 'COUSIN', 'OTHER') NOT NULL,
    condition_name VARCHAR(255) NOT NULL,
    age_of_onset INT,
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_patient_id (patient_id),
    INDEX idx_relationship (relationship)
);