# Healthcare Appointment Service

A comprehensive appointment management microservice for healthcare applications built with Spring Boot, featuring JWT-based authentication, role-based access control, and Redis caching.

## 🚀 Tech Stack

- **Java 17**
- **Spring Boot 3.3.5**
- **Spring Data JPA**
- **PostgreSQL**
- **Redis** (Caching)
- **Spring Security** (JWT validation via Auth Service)
- **AOP Logging**
- **Lombok**
- **Maven**

## 🏗️ Architecture

This service integrates with the Healthcare Auth Service for JWT token validation and implements role-based access control for different user types.

## 📊 Database Schema

### Tables
- **appointments** - Core appointment data
- **doctor_availability** - Doctor availability slots
- **clinics** - Clinic information
- **doctor_notes** - Medical notes and prescriptions
- **patient_vitals** - Patient vital signs
- **appointment_audit** - Audit trail for appointments

## 🔐 Security & Roles

- **PATIENT**: Book, reschedule, cancel own appointments
- **DOCTOR**: Manage availability, add notes/vitals, cancel appointments
- **ADMIN**: View all appointments, access audit logs

## 🚀 Getting Started

### Prerequisites
- Java 17+
- PostgreSQL 16+
- Redis 6+
- Healthcare Auth Service running on port 8080

### Database Setup
```sql
CREATE DATABASE healthcare_appointment;
```

### Configuration
Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/healthcare_appointment
spring.datasource.username=your_username
spring.datasource.password=your_password

spring.data.redis.host=localhost
spring.data.redis.port=6379

auth.service.url=http://localhost:8080
```

### Run Application
```bash
mvn clean install
mvn spring-boot:run
```

The service will start on `http://localhost:8081`

## 📋 API Endpoints

### Appointment Management
- `POST /appointments` - Book appointment (PATIENT)
- `PUT /appointments/{id}` - Reschedule appointment (PATIENT)
- `DELETE /appointments/{id}` - Cancel appointment (PATIENT/DOCTOR/ADMIN)
- `GET /appointments/{id}` - Get appointment details
- `GET /appointments/patient/{patientId}` - Get patient appointments
- `GET /appointments/doctor/{doctorId}` - Get doctor appointments

### Doctor Availability
- `POST /availability` - Add availability (DOCTOR)
- `GET /availability/{doctorId}` - Get doctor availability

### Patient Monitoring
- `POST /vitals` - Add patient vitals (DOCTOR)
- `POST /notes` - Add doctor notes (DOCTOR)
- `GET /notes/{patientId}` - Get patient notes (DOCTOR/ADMIN)

### Audit
- `GET /audit/{appointmentId}` - Get audit logs (ADMIN)

## 🔧 Features

- ✅ **JWT Authentication** via Auth Service integration
- ✅ **Role-based Access Control** with method-level security
- ✅ **Redis Caching** for improved performance
- ✅ **AOP Logging** for all service/repository methods
- ✅ **Global Exception Handling** with detailed error responses
- ✅ **Input Validation** with comprehensive error messages
- ✅ **Audit Trail** for all appointment changes
- ✅ **Doctor Availability Management**
- ✅ **Patient Vitals & Notes** tracking

## 📝 Sample API Calls

### Book Appointment
```bash
curl -X POST http://localhost:8081/appointments \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "doctorId": 2,
    "appointmentTime": "2024-12-25T10:00:00"
  }'
```

### Add Doctor Availability
```bash
curl -X POST http://localhost:8081/availability \
  -H "Authorization: Bearer YOUR_DOCTOR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "availableFrom": "2024-12-25T09:00:00",
    "availableTo": "2024-12-25T17:00:00",
    "recurrenceRule": "WEEKLY"
  }'
```

### Add Patient Vitals
```bash
curl -X POST http://localhost:8081/vitals \
  -H "Authorization: Bearer YOUR_DOCTOR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "appointmentId": "appointment-uuid",
    "patientId": 1,
    "bloodPressure": "120/80",
    "heartRate": 72,
    "temperature": 98.6,
    "spo2": 98
  }'
```

## 🔄 Integration

This service integrates with:
- **Healthcare Auth Service** (port 8080) for JWT validation
- **PostgreSQL** for data persistence
- **Redis** for caching

## 🛡️ Security Features

- JWT token validation via Auth Service
- Role-based method-level security
- Input validation and sanitization
- Comprehensive audit logging
- Secure error handling

---

**Built for Healthcare Applications - Secure, Scalable, and Compliant** 🏥