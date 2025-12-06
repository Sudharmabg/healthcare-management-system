# Problems & Solutions

A comprehensive log of challenges encountered during the development of the Healthcare Authentication Service and their solutions.

## 🔄 Circular Dependency Issues

### **Problem 1: SecurityConfig ↔ AuthService Circular Dependency**

#### **Issue Description**
```
The dependencies of some of the beans in the application context form a cycle:
   securityConfig.JwtAuthenticationFilter defined in file [...]
┌─────┐
|  authService defined in file [...]
↑     ↓
|  securityConfig defined in file [...]
└─────┘
```

#### **Root Cause**
- `JwtAuthenticationFilter` (inner class in `SecurityConfig`) needed `AuthService`
- `AuthService` needed `AuthenticationManager` 
- `AuthenticationManager` was defined in `SecurityConfig`
- This created: JwtAuthenticationFilter → AuthService → AuthenticationManager → SecurityConfig → JwtAuthenticationFilter

#### **Solutions Attempted**
1. **@Lazy Annotation**: Added `@Lazy` to `UserDetailsService` dependency - Failed
2. **ApplicationContext Injection**: Used `ApplicationContext.getBean()` - Failed
3. **Separate Configuration Class**: Moved `AuthenticationManager` to separate config - Failed

#### **Final Solution**
1. **Extracted JwtAuthenticationFilter** to separate class file
2. **Removed AuthenticationManager dependency** from AuthService
3. **Manual password validation** using `passwordEncoder.matches()` instead of `AuthenticationManager.authenticate()`

```java
// Before (Circular Dependency)
authenticationManager.authenticate(
    new UsernamePasswordAuthenticationToken(email, password)
);

// After (Direct Validation)
if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
    throw new RuntimeException("Invalid credentials");
}
```

#### **Lessons Learned**
- Avoid complex dependency chains in security configurations
- Manual validation can be more straightforward than framework abstractions
- Separate filter classes from configuration classes

---

## 🔐 Google OAuth2 Integration Issues

### **Problem 2: OAuth2 Callback Not Working**

#### **Issue Description**
```
GET /oauth2/callback/google → 404 NOT_FOUND
Resource not found: No static resource oauth2/callback/google
```

#### **Root Cause**
- Custom redirect URI `/oauth2/callback/google` was not recognized by Spring Security
- OAuth2 callback was being treated as static resource request
- Spring Security's default OAuth2 endpoints were not properly configured

#### **Solutions Attempted**
1. **Custom Success Handler**: Created `OAuth2AuthenticationSuccessHandler` - Partially worked
2. **Manual Endpoint Mapping**: Tried to create custom controller endpoint - Failed
3. **Security Configuration**: Added OAuth2 login configuration - Partially worked

#### **Final Solution**
1. **Used Spring's Default Redirect URI**: Changed to `/login/oauth2/code/google`
2. **Updated Google Console**: Modified authorized redirect URIs
3. **Proper Provider Configuration**: Added complete OAuth2 provider settings

```properties
# Before (Custom URI - Failed)
spring.security.oauth2.client.registration.google.redirect-uri=http://localhost:8080/oauth2/callback/google

# After (Spring Default - Success)
spring.security.oauth2.client.registration.google.redirect-uri=http://localhost:8080/login/oauth2/code/google
```

#### **Additional Configuration Required**
```properties
spring.security.oauth2.client.provider.google.authorization-uri=https://accounts.google.com/o/oauth2/v2/auth
spring.security.oauth2.client.provider.google.token-uri=https://oauth2.googleapis.com/token
spring.security.oauth2.client.provider.google.user-info-uri=https://www.googleapis.com/oauth2/v2/userinfo
spring.security.oauth2.client.provider.google.user-name-attribute=email
```

#### **Lessons Learned**
- Use Spring Security's default OAuth2 endpoints when possible
- Google Console redirect URI changes take time to propagate
- Complete provider configuration is essential for OAuth2 success

---

## 🔒 JWT Token Security Issues

### **Problem 3: JWT Token Expiration Management**

#### **Issue Description**
- Initial JWT tokens were valid for 24 hours (too long for security)
- No proper refresh token rotation
- Tokens visible in network responses (security concern)

#### **Root Cause**
- Default expiration time was set too high for healthcare applications
- Lack of understanding about JWT security best practices
- Confusion about token visibility in network traffic

#### **Solutions Implemented**
1. **Reduced Token Expiry**: Changed from 24 hours to 30 minutes
2. **Proper Refresh Token Management**: 7-day refresh tokens with database storage
3. **Security Education**: Understanding that JWT visibility is normal

```java
// Before (24 hours)
jwt.expiration=86400000

// After (30 minutes)
jwt.expiration=1800000
```

#### **Security Improvements**
- Short-lived access tokens limit exposure
- Refresh tokens stored in database for revocation
- Logout properly invalidates refresh tokens

#### **Lessons Learned**
- JWT token visibility in network is normal and expected
- Short token expiry is crucial for security
- Refresh token management is as important as access tokens

---

## 📝 Input Validation Challenges

### **Problem 4: Password Validation Regex Issues**

#### **Issue Description**
```json
{
  "error": "Validation failed",
  "details": {
    "password": "Password must contain at least one uppercase letter..."
  }
}
```

#### **Root Cause**
- Complex regex pattern for password validation
- Users confused about password requirements
- No clear error messages initially

#### **Solutions Implemented**
1. **Clear Password Policy**: Documented exact requirements
2. **Comprehensive Error Messages**: Detailed validation feedback
3. **Example Passwords**: Provided valid password examples

```java
@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$", 
         message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character")
```

#### **Lessons Learned**
- Clear documentation prevents user confusion
- Regex patterns need thorough testing
- Good error messages improve user experience

---

## 🏥 Doctor Name Validation Issues

### **Problem 5: Doctor Title Validation**

#### **Issue Description**
```json
{
  "details": {
    "name": "Name must contain only letters and spaces"
  },
  "error": "Validation failed"
}
```
Input: `"Dr. John Smith"` was being rejected.

#### **Root Cause**
- Regex pattern `^[a-zA-Z\\s]+$` didn't allow periods
- Medical titles like "Dr." contain periods
- Double backslash in regex pattern caused issues

#### **Solution**
```java
// Before (Rejected "Dr.")
@Pattern(regexp = "^[a-zA-Z\\\\s]+$", message = "Name must contain only letters and spaces")

// After (Accepts "Dr.")
@Pattern(regexp = "^[a-zA-Z\\s.]+$", message = "Name must contain only letters, spaces, and periods")
```

#### **Lessons Learned**
- Consider real-world use cases in validation
- Medical applications need flexible name validation
- Test validation with actual data scenarios

---

## 🔧 Configuration Management Issues

### **Problem 6: Database Connection Problems**

#### **Issue Description**
- Application failed to start with database connection errors
- PostgreSQL connection refused
- Wrong database name in configuration

#### **Root Cause**
- Database name mismatch: `healthcare-auth` vs `healthcare_auth`
- PostgreSQL service not running
- Incorrect connection parameters

#### **Solution**
```properties
# Before (Hyphen - Failed)
spring.datasource.url=jdbc:postgresql://localhost:5432/healthcare-auth

# After (Underscore - Success)
spring.datasource.url=jdbc:postgresql://localhost:5432/healthcare_auth
```

#### **Additional Steps**
1. Ensured PostgreSQL service was running
2. Created database with correct name
3. Verified connection credentials

#### **Lessons Learned**
- Database naming conventions matter
- Always verify external service availability
- Test database connections before application startup

---

## 🚫 Endpoint Access Control Issues

### **Problem 7: Logout Endpoint Redirecting to OAuth**

#### **Issue Description**
```
POST /auth/logout → Redirecting to http://localhost:8080/oauth2/authorization/google
```

#### **Root Cause**
- `/auth/logout` was configured as authenticated endpoint
- But not included in `permitAll()` list
- Spring Security redirected unauthenticated requests to OAuth login

#### **Solution**
```java
// Before (Logout required authentication)
.requestMatchers("/auth/signup", "/auth/login", "/auth/google", "/auth/refresh", "/oauth2/**").permitAll()
.requestMatchers("/auth/logout").authenticated()

// After (Logout is public)
.requestMatchers("/auth/signup", "/auth/login", "/auth/google", "/auth/refresh", "/auth/logout", "/oauth2/**").permitAll()
```

#### **Lessons Learned**
- Logout endpoints should typically be public
- Security configuration order matters
- Test all endpoints after security changes

---

## 🔄 Method-Level Security Issues

### **Problem 8: @PreAuthorize Not Working**

#### **Issue Description**
- `@PreAuthorize("hasRole('ADMIN')")` was not enforcing role restrictions
- Admin endpoints accessible to all authenticated users

#### **Root Cause**
- Method-level security was not enabled
- Missing `@EnableMethodSecurity` annotation

#### **Solution**
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)  // Added this
@RequiredArgsConstructor
public class SecurityConfig {
    // ...
}
```

#### **Lessons Learned**
- Method-level security requires explicit enablement
- Always test role-based restrictions
- Security annotations need proper configuration

---

## 📊 Testing and Debugging Challenges

### **Problem 9: Insufficient Logging for Debugging**

#### **Issue Description**
- Difficult to trace issues during development
- No visibility into authentication flow
- Hard to debug token-related problems

#### **Solution**
1. **Added Step-by-Step Logging**: Detailed console logs for critical operations
2. **AOP Logging**: Automatic method execution logging
3. **Error Logging**: Comprehensive exception logging

```java
System.out.println("LOGOUT STEP 1: Starting logout process with token: " + refreshToken);
System.out.println("LOGOUT STEP 2: Searching for refresh token in database");
// ... more detailed logging
```

#### **Lessons Learned**
- Detailed logging is crucial for debugging
- Step-by-step logs help trace execution flow
- Remove debug logs in production

---

## 🏗️ Architecture Decisions

### **Problem 10: Auto-Login After Registration Debate**

#### **Issue Description**
- Initial implementation returned success message after signup
- Question: Should users be automatically logged in after registration?

#### **Discussion Points**
- **Security Perspective**: Separate registration and authentication
- **UX Perspective**: Seamless user experience
- **Business Logic**: Registration implies intent to use the system

#### **Final Decision**
- **Auto-login after registration** for better user experience
- Return JWT tokens immediately after successful signup
- Maintain audit trail for both registration and implicit login

#### **Lessons Learned**
- Consider both security and UX in design decisions
- Business requirements should drive technical decisions
- Document architectural decisions for future reference

---

## 💾 Redis Caching Issues

### **Problem 11: LocalDateTime Serialization Error**

#### **Issue Description**
```
org.springframework.data.redis.serializer.SerializationException: Could not write JSON: Java 8 date/time type `java.time.LocalDateTime` not supported by default
```

#### **Root Cause**
- Default Jackson ObjectMapper doesn't handle Java 8 time types
- Redis caching failed when trying to serialize User entities with LocalDateTime fields
- Missing JSR310 module for time type serialization

#### **Solution**
1. **Added Jackson JSR310 dependency** in pom.xml
2. **Created custom ObjectMapper** with JavaTimeModule
3. **Updated Redis serializers** to use custom ObjectMapper

```xml
<dependency>
    <groupId>com.fasterxml.jackson.datatype</groupId>
    <artifactId>jackson-datatype-jsr310</artifactId>
</dependency>
```

```java
@Bean
public ObjectMapper redisObjectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    return mapper;
}
```

#### **Files Modified**
- `pom.xml` - Added jackson-datatype-jsr310 dependency
- `RedisConfig.java` - Added custom ObjectMapper with JSR310 support

#### **Lessons Learned**
- Always configure proper serialization for Java 8 time types when using Redis
- Custom ObjectMapper configuration is essential for complex entity caching
- Test caching with actual entity data containing time fields

### **Problem 12: Redis Deserialization ClassCastException**

#### **Issue Description**
```
java.lang.ClassCastException: class java.util.LinkedHashMap cannot be cast to class AuthResponse
```

#### **Root Cause**
- @Cacheable on login/refreshToken methods caused Redis to return LinkedHashMap instead of AuthResponse
- Authentication operations shouldn't be cached as they involve state changes

#### **Solution**
Removed @Cacheable from login and refreshToken methods

#### **Lessons Learned**
- Don't cache authentication operations that involve state changes
- Redis deserialization can return generic Map objects instead of expected types

---

## 🔮 Future Challenges to Address

### **Anticipated Issues**

1. **Email Service Integration**
   - SMTP configuration challenges
   - Email delivery reliability
   - Template management

2. **Password Reset Flow**
   - OTP generation and validation
   - Secure token management
   - Email verification process

3. **Multi-tenant Support**
   - Database schema design
   - Tenant isolation
   - Configuration management

4. **Performance Optimization**
   - Database query optimization
   - Caching strategy
   - Connection pooling

5. **Compliance Requirements**
   - HIPAA compliance implementation
   - Audit trail enhancement
   - Data encryption requirements

---

## 📚 Key Takeaways

### **Development Best Practices**
1. **Start Simple**: Begin with basic functionality, add complexity gradually
2. **Test Early**: Test each component as it's developed
3. **Document Issues**: Keep track of problems and solutions
4. **Security First**: Consider security implications in every decision
5. **User Experience**: Balance security with usability

### **Spring Boot Specific Lessons**
1. **Understand Dependency Injection**: Circular dependencies are common pitfalls
2. **Security Configuration**: Order and specificity matter
3. **OAuth2 Integration**: Use framework defaults when possible
4. **Validation**: Comprehensive input validation prevents many issues
5. **Logging**: Essential for debugging and monitoring

### **Healthcare Application Considerations**
1. **Compliance**: HIPAA and other regulations affect design decisions
2. **Security**: Healthcare data requires enhanced security measures
3. **Audit Trail**: Comprehensive logging for compliance and debugging
4. **Role Management**: Complex permission systems need careful design
5. **Data Validation**: Medical applications need robust input validation

---

**"Every problem is an opportunity to learn and improve the system."** 🚀