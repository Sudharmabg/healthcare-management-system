-- Sample data for Healthcare Appointment Service
-- Run this after the application has created the tables

-- Sample Clinics
INSERT INTO clinics (id, name, address, city, contact_number) VALUES
('550e8400-e29b-41d4-a716-446655440001', 'City General Hospital', '123 Main Street', 'New York', '+1-555-0101'),
('550e8400-e29b-41d4-a716-446655440002', 'Downtown Medical Center', '456 Oak Avenue', 'Los Angeles', '+1-555-0102'),
('550e8400-e29b-41d4-a716-446655440003', 'Suburban Health Clinic', '789 Pine Road', 'Chicago', '+1-555-0103');

-- Sample Doctor Availability (assuming doctor IDs 2, 3, 4 from auth service)
INSERT INTO doctor_availability (availability_id, doctor_id, available_from, available_to, recurrence_rule) VALUES
('550e8400-e29b-41d4-a716-446655440010', 2, '2024-12-25 09:00:00', '2024-12-25 17:00:00', 'WEEKLY'),
('550e8400-e29b-41d4-a716-446655440011', 2, '2024-12-26 09:00:00', '2024-12-26 17:00:00', 'WEEKLY'),
('550e8400-e29b-41d4-a716-446655440012', 3, '2024-12-25 10:00:00', '2024-12-25 18:00:00', 'WEEKLY'),
('550e8400-e29b-41d4-a716-446655440013', 3, '2024-12-27 10:00:00', '2024-12-27 18:00:00', 'WEEKLY'),
('550e8400-e29b-41d4-a716-446655440014', 4, '2024-12-25 08:00:00', '2024-12-25 16:00:00', 'WEEKLY');

-- Sample Appointments (assuming patient ID 1 from auth service)
INSERT INTO appointments (appointment_id, patient_id, doctor_id, appointment_time, status, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440020', 1, 2, '2024-12-25 10:00:00', 'BOOKED', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440021', 1, 3, '2024-12-26 14:00:00', 'BOOKED', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440022', 1, 2, '2024-12-20 11:00:00', 'COMPLETED', NOW(), NOW());

-- Sample Doctor Notes
INSERT INTO doctor_notes (id, appointment_id, doctor_id, notes, prescription, created_at) VALUES
('550e8400-e29b-41d4-a716-446655440030', '550e8400-e29b-41d4-a716-446655440022', 2, 'Patient complained of mild headache. Vital signs normal. Recommended rest and hydration.', 'Ibuprofen 400mg twice daily for 3 days', NOW());

-- Sample Patient Vitals
INSERT INTO patient_vitals (id, appointment_id, patient_id, blood_pressure, heart_rate, temperature, spo2, recorded_at) VALUES
('550e8400-e29b-41d4-a716-446655440040', '550e8400-e29b-41d4-a716-446655440022', 1, '120/80', 72, 98.6, 98, NOW());

-- Sample Appointment Audit
INSERT INTO appointment_audit (id, appointment_id, action, changed_by, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440050', '550e8400-e29b-41d4-a716-446655440020', 'BOOKED', 1, NOW()),
('550e8400-e29b-41d4-a716-446655440051', '550e8400-e29b-41d4-a716-446655440021', 'BOOKED', 1, NOW()),
('550e8400-e29b-41d4-a716-446655440052', '550e8400-e29b-41d4-a716-446655440022', 'BOOKED', 1, NOW() - INTERVAL '1 day'),
('550e8400-e29b-41d4-a716-446655440053', '550e8400-e29b-41d4-a716-446655440022', 'UPDATED', 2, NOW());