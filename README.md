# Healthcare Management System

A comprehensive microservices-based healthcare management platform built with Spring Boot, providing appointment scheduling, patient records management, payment processing, and real-time notifications.

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   API Gateway   │    │  Load Balancer  │
│   (React/Vue)   │───▶│   (Optional)    │───▶│   (Optional)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                        │
        ┌───────────────────────────────────────────────┼───────────────────────────────────────────────┐
        │                                               │                                               │
┌───────▼────────┐    ┌────────────────┐    ┌─────────▼────────┐    ┌─────────────────┐    ┌─────────────────┐
│  Auth Service  │    │ Appointment    │    │  Notification    │    │ Payment Service │    │ Medical Records │
│   Port: 8080   │◄──▶│   Service      │───▶│   Service        │    │   Port: 8084    │    │   Port: 8085    │
└────────────────┘    │   Port: 8082   │    │   Port: 8083     │    └─────────────────┘    └─────────────────┘
        │              └────────────────┘    └──────────────────┘             │                        │
        │                       │                        │                    │                        │
        └───────────────────────┼────────────────────────┼────────────────────┼────────────────────────┘
                                │                        │                    │
                                ▼                        ▼                    ▼
                        ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
                        │   WebSocket     │    │     Redis       │    │  Reporting      │
                        │  Real-time      │    │     Cache       │    │   Service       │
                        │   Updates       │    │                 │    │  Port: 8086     │
                        └─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 🚀 Features

### Core Services
- **🔐 Authentication Service** - JWT-based auth, OAuth2 Google integration, role-based access
- **📅 Appointment Service** - Booking, scheduling, real-time updates, WebSocket notifications
- **📧 Notification Service** - Email, SMS, push notifications with scheduling
- **💳 Payment Service** - Multi-gateway support (Stripe, PayPal), refund management
- **📋 Medical Records Service** - Patient history, vital signs, prescriptions, lab results
- **📊 Reporting Service** - Analytics, financial reports, performance metrics

### Advanced Features
- **⚡ Real-time Updates** - WebSocket-based live notifications
- **🛡️ Advanced Security** - Rate limiting, security audit, suspicious activity detection
- **📈 Comprehensive Reporting** - Doctor performance, patient analytics, financial insights
- **🔄 Event-Driven Architecture** - Asynchronous communication with RabbitMQ
- **💾 Caching** - Redis-based caching for performance optimization
- **📱 Multi-channel Notifications** - Email, SMS, push, and WebSocket notifications

## 🛠️ Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.2** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **Spring WebSocket** - Real-time communication
- **JWT** - Token-based authentication
- **OAuth2** - Social login integration

### Databases
- **MySQL** - Primary database for most services
- **PostgreSQL** - Auth and Appointment services
- **Redis** - Caching and session management

### Message Queue
- **RabbitMQ** - Asynchronous communication between services

### External Integrations
- **Stripe** - Payment processing
- **PayPal** - Alternative payment method
- **Twilio** - SMS notifications
- **SMTP** - Email notifications

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- PostgreSQL 13+
- Redis 6.0+
- RabbitMQ 3.8+

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/healthcare-management-system.git
cd healthcare-management-system
```

### 2. Database Setup
```sql
-- MySQL Databases
CREATE DATABASE healthcare_notifications;
CREATE DATABASE healthcare_payments;
CREATE DATABASE healthcare_medical_records;

-- PostgreSQL Databases
CREATE DATABASE healthcare_auth;
CREATE DATABASE healthcare_appointment;
```

### 3. Run Database Scripts
```bash
# Run schema scripts for each service
mysql -u root -p healthcare_notifications < notification-service/src/main/resources/schema.sql
mysql -u root -p healthcare_payments < payment-service/src/main/resources/schema.sql
mysql -u root -p healthcare_medical_records < medical-records-service/src/main/resources/schema.sql

# PostgreSQL scripts
psql -U postgres -d healthcare_auth -f healthcare-auth-service/src/main/resources/additional-schema.sql
psql -U postgres -d healthcare_appointment -f appointment-service/src/main/resources/additional-schema.sql
```

### 4. Configure Application Properties
Update the following files with your database credentials and external service keys:

- `healthcare-auth-service/src/main/resources/application.properties`
- `appointment-service/src/main/resources/application.properties`
- `notification-service/src/main/resources/application.properties`
- `payment-service/src/main/resources/application.properties`
- `medical-records-service/src/main/resources/application.properties`
- `reporting-service/src/main/resources/application.properties`

## 🔧 Configuration

### Environment Variables
```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=3306
DB_USERNAME=root
DB_PASSWORD=your_password

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379

# External Services
STRIPE_SECRET_KEY=sk_test_your_stripe_key
PAYPAL_CLIENT_ID=your_paypal_client_id
TWILIO_API_KEY=your_twilio_api_key
SMTP_USERNAME=your_email@gmail.com
SMTP_PASSWORD=your_app_password
```


## 📚 API Documentation

### Authentication Endpoints
```http
POST /auth/signup          # User registration
POST /auth/login           # User login
POST /auth/refresh         # Refresh token
POST /auth/logout          # User logout
GET  /auth/me              # Get current user
POST /auth/validate-token  # Validate JWT token
```

### Appointment Endpoints
```http
GET    /appointments                    # Get user appointments
POST   /appointments                    # Book appointment
PUT    /appointments/{id}               # Reschedule appointment
DELETE /appointments/{id}               # Cancel appointment
GET    /appointments/doctor/{doctorId}  # Get doctor appointments
GET    /appointments/patient/{patientId} # Get patient appointments
```

### Payment Endpoints
```http
POST /payments                    # Process payment
GET  /payments/{id}              # Get payment status
POST /payments/{id}/refund       # Process refund
GET  /payments/patient/{patientId} # Get patient payments
```

### Medical Records Endpoints
```http
GET  /medical-records/patient/{patientId}  # Get patient records
POST /medical-records                      # Create medical record
PUT  /medical-records/{id}                 # Update medical record
POST /medical-records/{id}/vitals          # Record vital signs
```

## 🧪 Testing

### Run Unit Tests
```bash
# Test individual services
cd healthcare-auth-service && mvn test
cd appointment-service && mvn test
cd notification-service && mvn test
```

### Integration Testing
```bash
# Run integration tests
mvn verify -P integration-tests
```

## 📊 Monitoring and Health Checks

### Health Check Endpoints
- Auth Service: `http://localhost:8080/actuator/health`
- Appointment Service: `http://localhost:8082/actuator/health`
- Notification Service: `http://localhost:8083/actuator/health`
- Payment Service: `http://localhost:8084/actuator/health`
- Medical Records Service: `http://localhost:8085/actuator/health`
- Reporting Service: `http://localhost:8086/actuator/health`

### Metrics
- Prometheus metrics: `/actuator/prometheus`
- Application metrics: `/actuator/metrics`

## 🔒 Security Features

- **JWT Authentication** with refresh tokens
- **OAuth2 Google Integration** for social login
- **Rate Limiting** to prevent abuse
- **Security Audit Logging** for compliance
- **Role-based Access Control** (PATIENT, DOCTOR, ADMIN)
- **Password Encryption** with BCrypt
- **CORS Configuration** for cross-origin requests

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **Your Name** - *Initial work* - (https://github.com/Sudharmabg)

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- All contributors who helped with testing and feedback
- Healthcare professionals who provided domain expertise

**⭐ Star this repository if you find it helpful!**