# Authentication Guide

## Overview
The DSA Interview Prep API supports **TWO authentication methods**:
1. **Traditional Email/Password** (LOCAL provider)
2. **OAuth2 Social Login** (Google, GitHub)

Both methods use **JWT (JSON Web Tokens)** for session management.

---

## 🔐 Email/Password Authentication

### 1. User Registration

**Endpoint:** `POST /api/v1/auth/register`

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123",
  "name": "John Doe"
}
```

**Password Requirements:**
- Minimum 8 characters
- Maximum 100 characters
- Must contain at least one uppercase letter
- Must contain at least one lowercase letter
- Must contain at least one digit

**Success Response (201 Created):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "accessToken": "eyJhbGci...",
    "refreshToken": "eyJhbGci...",
    "tokenType": "Bearer",
    "expiresIn": 900000,
    "user": {
      "id": "115b8954-636f-4db0-805e-e8adb5a727b2",
      "email": "user@example.com",
      "name": "John Doe",
      "provider": "LOCAL",
      "role": "USER",
      "emailVerified": false,
      "currentStreak": 0,
      "longestStreak": 0,
      "createdAt": "2025-12-29T08:13:22.955398"
    }
  },
  "timestamp": "2025-12-29T08:13:23.036181"
}
```

**Error Responses:**
- `400 Bad Request` - Validation errors
- `409 Conflict` - Email already registered

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newuser@example.com",
    "password": "SecurePass123",
    "name": "New User"
  }'
```

---

### 2. User Login

**Endpoint:** `POST /api/v1/auth/login`

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123"
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGci...",
    "refreshToken": "eyJhbGci...",
    "tokenType": "Bearer",
    "expiresIn": 900000,
    "user": {
      "id": "115b8954-636f-4db0-805e-e8adb5a727b2",
      "email": "newuser@example.com",
      "name": "New User",
      "provider": "LOCAL",
      "role": "USER",
      "emailVerified": true,
      "lastLoginAt": "2025-12-29T08:14:33.420376",
      "currentStreak": 0,
      "longestStreak": 0,
      "createdAt": "2025-12-29T08:13:22.955398"
    }
  },
  "timestamp": "2025-12-29T08:14:33.4441"
}
```

**Error Responses:**
- `401 Unauthorized` - Invalid credentials
- `403 Forbidden` - User disabled (email not verified)

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newuser@example.com",
    "password": "SecurePass123"
  }'
```

---

### 3. Refresh Access Token

**Endpoint:** `POST /api/v1/auth/refresh`

**Request Body:**
```json
{
  "refreshToken": "eyJhbGci..."
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Token refreshed successfully",
  "data": {
    "accessToken": "eyJhbGci...",  // New access token
    "refreshToken": "eyJhbGci...",  // Same refresh token
    "tokenType": "Bearer",
    "expiresIn": 900000
  }
}
```

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN_HERE"
  }'
```

---

### 4. Logout

**Endpoint:** `POST /api/v1/auth/logout`

**Request Body:**
```json
{
  "refreshToken": "eyJhbGci..."
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Logged out successfully",
  "data": null
}
```

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN_HERE"
  }'
```

---

## 🌐 OAuth2 Social Login

### Supported Providers
1. **Google** (`/oauth2/authorize/google`)
2. **GitHub** (`/oauth2/authorize/github`)

### OAuth2 Flow

**Step 1: Redirect to OAuth Provider**

Navigate to:
```
http://localhost:8080/oauth2/authorize/google
OR
http://localhost:8080/oauth2/authorize/github
```

**Step 2: User Authorizes**
- User is redirected to Google/GitHub
- User logs in and authorizes the application

**Step 3: Callback**
- OAuth provider redirects back to: `/oauth2/callback/{provider}`
- Application creates/updates user account
- User is redirected to frontend with JWT tokens

**OAuth2 User Creation:**
- Email from OAuth provider is used
- Name is extracted from provider profile
- `emailVerified` is automatically set to `true` (trusted provider)
- Provider field is set to `GOOGLE` or `GITHUB`
- No password is stored

---

## 🔑 JWT Token Details

### Access Token
- **Purpose:** Authenticate API requests
- **Expiration:** 15 minutes (900000 ms)
- **Usage:** Include in `Authorization` header
- **Format:** `Bearer {accessToken}`

### Refresh Token
- **Purpose:** Obtain new access tokens
- **Expiration:** 7 days
- **Storage:** Stored in database with user_id
- **Security:** One refresh token per user (unique constraint)

### Token Claims
```json
{
  "sub": "user-uuid",           // Subject (user ID)
  "userId": "user-uuid",         // User ID
  "roles": "ROLE_USER",          // User roles
  "iat": 1766976273,             // Issued at
  "exp": 1766977173              // Expiration
}
```

---

## 🔒 Security Features

### Password Security
- **Hashing:** BCrypt with strength 12
- **Validation:** Regex pattern enforces strong passwords
- **Storage:** Only hashed passwords stored in database

### Email Verification
- **Requirement:** Users must verify email to login
- **Implementation:** `emailVerified` flag in database
- **OAuth:** Automatically verified for OAuth users
- **Current Status:** ⚠️ Email sending not implemented (manual verification for testing)

### Session Management
- **Stateless:** JWT-based, no server-side session storage
- **Refresh Tokens:** Stored in database for revocation capability
- **Single Device:** Unique constraint on `refresh_tokens.user_id`
  - ⚠️ **Known Issue:** Users can only be logged in on ONE device
  - **Fix Needed:** Remove unique constraint to support multiple devices

### CORS Configuration
- Configured in `CorsConfig.java`
- Supports cross-origin requests
- Credentials allowed

---

## 🛡️ Protected vs Public Endpoints

### Public Endpoints (No Authentication Required)
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/topics/**`
- `GET /api/v1/patterns/**`
- `GET /api/v1/companies/**`
- `GET /api/v1/questions/**`
- OAuth2 endpoints (`/oauth2/**`)
- Swagger UI (`/swagger-ui/**`)

### Protected Endpoints (Authentication Required)
- `POST /api/v1/progress/**` (Future: Progress tracking)
- Any endpoint not in public list

### Using Protected Endpoints

**Step 1:** Obtain access token via login/register

**Step 2:** Include token in requests
```bash
curl -X GET http://localhost:8080/api/v1/protected-endpoint \
  -H "Authorization: Bearer eyJhbGci..."
```

---

## 🐛 Known Issues & Limitations

### 1. Single Refresh Token Per User
**Issue:** Database has `UNIQUE(user_id)` constraint on `refresh_tokens` table

**Impact:**
- Only one active session per user
- Login fails if user already has a refresh token
- Multiple devices not supported

**Temporary Workaround:**
```sql
DELETE FROM refresh_tokens WHERE user_id = 'user-uuid';
```

**Permanent Fix:**
- Remove unique constraint
- Allow multiple refresh tokens (one per device)
- Add `device_info` field to identify sessions

### 2. Email Verification Not Implemented
**Issue:** Email sending service not configured

**Impact:**
- Users cannot verify emails automatically
- Must manually update database for testing

**Manual Verification:**
```sql
UPDATE users SET email_verified = true WHERE email = 'user@example.com';
```

**Future Implementation:**
- Add email service (SendGrid, AWS SES, etc.)
- Create verification token endpoint
- Send verification emails on registration

### 3. Password Reset Not Implemented
**Status:** Not implemented yet

**Future Endpoints:**
- `POST /api/v1/auth/forgot-password` - Request reset
- `POST /api/v1/auth/reset-password` - Reset with token

---

## 🧪 Testing Authentication

### Test Scenario 1: Full Registration & Login Flow

```bash
# 1. Register new user
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testuser@example.com",
    "password": "TestPass123",
    "name": "Test User"
  }'

# 2. Manually verify email (for testing)
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "UPDATE users SET email_verified = true WHERE email = 'testuser@example.com';"

# 3. Delete refresh token from registration
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "DELETE FROM refresh_tokens WHERE user_id = (SELECT id FROM users WHERE email = 'testuser@example.com');"

# 4. Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testuser@example.com",
    "password": "TestPass123"
  }'

# 5. Use access token for protected endpoints
curl -X GET http://localhost:8080/api/v1/protected-endpoint \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### Test Scenario 2: Token Refresh

```bash
# 1. Login and save tokens
RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"testuser@example.com","password":"TestPass123"}')

# 2. Extract refresh token
REFRESH_TOKEN=$(echo $RESPONSE | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['refreshToken'])")

# 3. Refresh access token
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}"
```

---

## 📊 Database Schema

### users table
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255),  -- NULL for OAuth users
    name VARCHAR(100) NOT NULL,
    provider VARCHAR(20) NOT NULL,  -- LOCAL, GOOGLE, GITHUB
    provider_id VARCHAR(255),
    email_verified BOOLEAN DEFAULT false,
    active BOOLEAN DEFAULT true,
    role VARCHAR(20) DEFAULT 'USER',
    current_streak INTEGER DEFAULT 0,
    longest_streak INTEGER DEFAULT 0,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

### refresh_tokens table
```sql
CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID UNIQUE NOT NULL,  -- ⚠️ UNIQUE constraint
    token TEXT NOT NULL,
    device_info VARCHAR(500),
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## 🔧 Configuration Files

### application.yml
```yaml
app:
  jwt:
    secret: ${JWT_SECRET:your-256-bit-secret-key-here}
    access-token-expiration: 900000   # 15 minutes
    refresh-token-expiration: 604800000  # 7 days

spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
          github:
            client-id: ${GITHUB_CLIENT_ID}
            client-secret: ${GITHUB_CLIENT_SECRET}
```

### SecurityConfig.java
- Configures public/protected endpoints
- JWT filter integration
- OAuth2 success/failure handlers

### JwtAuthenticationFilter.java
- Intercepts requests
- Validates JWT tokens
- Sets SecurityContext

---

## 🎯 Summary

### ✅ What's Working
1. Email/Password registration
2. Email/Password login
3. JWT token generation
4. Token refresh
5. Logout
6. OAuth2 integration (Google, GitHub)
7. Password strength validation
8. BCrypt password hashing
9. Role-based access control

### ⚠️ Known Limitations
1. Email verification not automated (manual DB update required)
2. Single refresh token per user (multi-device not supported)
3. Password reset not implemented

### 🚀 Future Improvements
1. Implement email verification service
2. Add password reset flow
3. Support multiple devices (remove refresh token unique constraint)
4. Add 2FA (Two-Factor Authentication)
5. Session management dashboard
6. Account deletion endpoint

---

**Last Updated:** 2025-12-29
**Status:** Phase 2 Complete, Email/Password & OAuth2 Fully Functional
