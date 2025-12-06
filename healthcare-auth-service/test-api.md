# API Testing Guide

Complete API documentation with request/response examples for the Healthcare Authentication Service.

## 🔗 Base URL
```
http://localhost:8080
```

## 📋 API Endpoints

### **1. User Registration (Signup)**

**Endpoint:** `POST /auth/signup`  
**Access:** Public  
**Description:** Register a new user and automatically log them in

#### Request
```http
POST /auth/signup
Content-Type: application/json

{
  "email": "patient@healthcare.com",
  "password": "Patient123!",
  "name": "John Patient",
  "role": "PATIENT"
}
```

#### Response (Success - 200)
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJwYXRpZW50QGhlYWx0aGNhcmUuY29tIiwiaWF0IjoxNzU4NjkwNzQ4LCJleHAiOjE3NTg2OTI1NDh9.abc123...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "expiresIn": 1800,
  "user": {
    "id": 1,
    "email": "patient@healthcare.com",
    "name": "John Patient",
    "role": "PATIENT"
  }
}
```

#### Response (Validation Error - 400)
```json
{
  "error": "Validation failed",
  "details": {
    "password": "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character",
    "email": "must be a well-formed email address"
  }
}
```

#### Response (Email Exists - 400)
```json
{
  "error": "Email already exists"
}
```

---

### **2. User Login**

**Endpoint:** `POST /auth/login`  
**Access:** Public  
**Description:** Authenticate user and return JWT tokens

#### Request
```http
POST /auth/login
Content-Type: application/json

{
  "email": "patient@healthcare.com",
  "password": "Patient123!"
}
```

#### Response (Success - 200)
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJwYXRpZW50QGhlYWx0aGNhcmUuY29tIiwiaWF0IjoxNzU4NjkwNzQ4LCJleHAiOjE3NTg2OTI1NDh9.abc123...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "expiresIn": 1800,
  "user": {
    "id": 1,
    "email": "patient@healthcare.com",
    "name": "John Patient",
    "role": "PATIENT"
  }
}
```

#### Response (Invalid Credentials - 400)
```json
{
  "error": "Invalid credentials"
}
```

---

### **3. Google OAuth Login**

**Endpoint:** `POST /auth/google`  
**Access:** Public  
**Description:** Get Google OAuth authorization URL

#### Request
```http
POST /auth/google
Content-Type: application/json
```

#### Response (Success - 200)
```json
{
  "authUrl": "http://localhost:8080/oauth2/authorization/google"
}
```

#### OAuth Flow
1. Visit the `authUrl` in browser
2. Complete Google authentication
3. Get redirected with tokens in JSON response:

```json
{
  "message": "Google OAuth successful",
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "7fbb8926-2f90-4fbc-9827-a13e9fbffed8",
  "user": {
    "email": "user@gmail.com",
    "name": "Google User",
    "role": "PATIENT"
  }
}
```

---

### **4. Create Doctor (Admin Only)**

**Endpoint:** `POST /auth/admin/create-doctor`  
**Access:** Admin Role Required  
**Description:** Create a doctor account with auto-generated password

#### Request
```http
POST /auth/admin/create-doctor
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json

{
  "email": "doctor@hospital.com",
  "name": "Dr. John Smith"
}
```

#### Response (Success - 200)
```json
{
  "message": "Doctor account created successfully",
  "email": "doctor@hospital.com",
  "name": "Dr. John Smith",
  "temporaryPassword": "A7b$9Kx2",
  "role": "DOCTOR"
}
```

#### Response (Unauthorized - 403)
```json
{
  "error": "Access Denied"
}
```

#### Response (Email Exists - 400)
```json
{
  "error": "Email already exists"
}
```

---

### **5. Get Current User Profile**

**Endpoint:** `GET /auth/me`  
**Access:** Authenticated Users  
**Description:** Get current user's profile information

#### Request
```http
GET /auth/me
Authorization: Bearer <jwt-token>
```

#### Response (Success - 200)
```json
{
  "id": 1,
  "email": "patient@healthcare.com",
  "name": "John Patient",
  "role": "PATIENT"
}
```

#### Response (Unauthorized - 401)
```json
{
  "error": "Unauthorized"
}
```

---

### **6. Refresh Token**

**Endpoint:** `POST /auth/refresh`  
**Access:** Public  
**Description:** Get new access token using refresh token

#### Request
```http
POST /auth/refresh
Content-Type: application/json

{
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
}
```

#### Response (Success - 200)
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.newtoken...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "expiresIn": 1800,
  "user": {
    "id": 1,
    "email": "patient@healthcare.com",
    "name": "John Patient",
    "role": "PATIENT"
  }
}
```

#### Response (Invalid Token - 400)
```json
{
  "error": "Invalid refresh token"
}
```

#### Response (Expired Token - 400)
```json
{
  "error": "Refresh token expired"
}
```

---

### **7. Logout**

**Endpoint:** `POST /auth/logout`  
**Access:** Public  
**Description:** Invalidate refresh token and logout user

#### Request
```http
POST /auth/logout
Content-Type: application/json

{
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
}
```

#### Response (Success - 200)
```json
{
  "message": "Logged out successfully"
}
```

#### Response (Invalid Token - 400)
```json
{
  "error": "Invalid refresh token"
}
```

---

## 🔐 Authentication Headers

### **JWT Token Usage**
For protected endpoints, include the JWT token in the Authorization header:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJwYXRpZW50QGhlYWx0aGNhcmUuY29tIiwiaWF0IjoxNzU4NjkwNzQ4LCJleHAiOjE3NTg2OTI1NDh9.abc123...
```

### **Token Expiration**
- **Access Token**: 30 minutes (1800 seconds)
- **Refresh Token**: 7 days

---

## 🎭 User Roles & Permissions

### **PATIENT**
- ✅ Access to `/auth/me`
- ✅ Can logout
- ❌ Cannot create doctors

### **DOCTOR**
- ✅ Access to `/auth/me`
- ✅ Can logout
- ❌ Cannot create doctors

### **ADMIN**
- ✅ Access to `/auth/me`
- ✅ Can logout
- ✅ Can create doctors (`/auth/admin/create-doctor`)

---

## 📝 Validation Rules

### **Password Requirements**
- Minimum 8 characters
- At least one uppercase letter (A-Z)
- At least one lowercase letter (a-z)
- At least one digit (0-9)
- At least one special character (@$!%*?&)

**Valid Examples:**
- `Patient123!`
- `Doctor@2024`
- `Admin$Pass1`

### **Name Requirements**
- 2-100 characters
- Letters, spaces, and periods only
- Valid: `John Smith`, `Dr. Jane Doe`, `Mary O'Connor`

### **Email Requirements**
- Valid email format
- Example: `user@domain.com`

---

## 🧪 Testing Scenarios

### **Complete User Flow**
1. **Register Patient**: `POST /auth/signup`
2. **Get Profile**: `GET /auth/me` (using access token)
3. **Refresh Token**: `POST /auth/refresh` (after 30 minutes)
4. **Logout**: `POST /auth/logout`

### **Admin Flow**
1. **Login as Admin**: `POST /auth/login`
2. **Create Doctor**: `POST /auth/admin/create-doctor`
3. **Doctor Login**: `POST /auth/login` (using generated password)

### **OAuth Flow**
1. **Get OAuth URL**: `POST /auth/google`
2. **Complete OAuth**: Visit returned URL in browser
3. **Use Tokens**: Access protected endpoints

---

## ⚠️ Error Codes

| Status Code | Description |
|-------------|-------------|
| 200 | Success |
| 400 | Bad Request (validation errors, invalid credentials) |
| 401 | Unauthorized (invalid/expired token) |
| 403 | Forbidden (insufficient permissions) |
| 500 | Internal Server Error |

---

## 🔧 Testing Tools

### **Recommended Tools**
- **Postman**: GUI-based API testing
- **curl**: Command-line testing
- **Thunder Client**: VS Code extension
- **Insomnia**: Alternative to Postman

### **Sample curl Commands**

#### Register User
```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@healthcare.com",
    "password": "Test123!",
    "name": "Test User"
  }'
```

#### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@healthcare.com",
    "password": "Test123!"
  }'
```

#### Get Profile
```bash
curl -X GET http://localhost:8080/auth/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

**Happy Testing! 🚀**