# API Testing Guide - Complete cURL Collection

This document contains all curl commands to test every endpoint in the DSA Prep API.

---

## 🔧 Prerequisites

```bash
# Set base URL
BASE_URL="http://localhost:8080"

# Database is running on port 5433 (as configured)
# Make sure to set this in your environment:
export DATABASE_URL="jdbc:postgresql://localhost:5433/dsaprep"
```

---

## 📋 Table of Contents

1. [Health Check APIs](#health-check-apis)
2. [Authentication APIs](#authentication-apis)
3. [OAuth2 Authentication](#oauth2-authentication)
4. [User Management APIs](#user-management-apis)
5. [Testing Flow](#complete-testing-flow)

---

## 🏥 Health Check APIs

### 1. Basic Health Check

```bash
curl -X GET http://localhost:8080/api/v1/health
```

**Expected Response:**
```json
{
  "success": true,
  "data": {
    "status": "UP",
    "timestamp": "2025-12-29T...",
    "service": "DSA Prep API",
    "version": "1.0.0"
  }
}
```

### 2. Readiness Check

```bash
curl -X GET http://localhost:8080/api/v1/health/ready
```

### 3. Actuator Health

```bash
curl -X GET http://localhost:8080/actuator/health
```

**Expected Response:**
```json
{
  "status": "UP"
}
```

---

## 🔐 Authentication APIs

### 1. Register New User

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "Demo1234",
    "name": "Demo User"
  }'
```

**Expected Response:**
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
      "id": "uuid-here",
      "email": "demo@example.com",
      "name": "Demo User",
      "provider": "LOCAL",
      "role": "USER",
      "emailVerified": false,
      "currentStreak": 0,
      "longestStreak": 0
    }
  }
}
```

**Save the tokens:**
```bash
# Extract access token
ACCESS_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@test.com","password":"Test1234","name":"Test User"}' \
  | jq -r '.data.accessToken')

# Extract refresh token
REFRESH_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user2@test.com","password":"Test1234","name":"Test User 2"}' \
  | jq -r '.data.refreshToken')

echo "Access Token: $ACCESS_TOKEN"
echo "Refresh Token: $REFRESH_TOKEN"
```

### 2. Login

**Note:** For testing, you need to verify email first (see helper commands below)

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "Demo1234"
  }'
```

**Expected Response (same structure as register)**

**Validation Errors Example:**
```bash
# Missing fields
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com"
  }'
```

**Expected Error:**
```json
{
  "success": false,
  "message": "Validation failed",
  "errorCode": "VALIDATION_001",
  "errors": [
    {
      "field": "password",
      "message": "Password is required"
    }
  ]
}
```

### 3. Refresh Access Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN_HERE"
  }'
```

**Using variable:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}"
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Token refreshed successfully",
  "data": {
    "accessToken": "new-access-token",
    "refreshToken": "same-refresh-token",
    "tokenType": "Bearer",
    "expiresIn": 900000
  }
}
```

### 4. Logout

```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN_HERE"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Logged out successfully"
}
```

---

## 🔐 OAuth2 Authentication

OAuth2 authentication with Google and GitHub providers.

**Important:** OAuth2 login is browser-based and cannot be fully tested with curl. Use a web browser for testing.

### Prerequisites

Before testing OAuth2, set up your OAuth2 credentials:

1. **Google OAuth2:**
   - Create a project in [Google Cloud Console](https://console.cloud.google.com/)
   - Enable Google+ API
   - Create OAuth2 credentials (Web application)
   - Add redirect URI: `http://localhost:8080/oauth2/callback/google`
   - Set environment variables:
     ```bash
     export GOOGLE_CLIENT_ID="your-google-client-id"
     export GOOGLE_CLIENT_SECRET="your-google-client-secret"
     ```

2. **GitHub OAuth2:**
   - Create an OAuth App in [GitHub Settings](https://github.com/settings/developers)
   - Set Homepage URL: `http://localhost:8080`
   - Set Authorization callback URL: `http://localhost:8080/oauth2/callback/github`
   - Set environment variables:
     ```bash
     export GITHUB_CLIENT_ID="your-github-client-id"
     export GITHUB_CLIENT_SECRET="your-github-client-secret"
     ```

See [OAUTH2_SETUP.md](OAUTH2_SETUP.md) for detailed setup instructions.

### 1. Google OAuth2 Login

**Browser URL:**
```
http://localhost:8080/oauth2/authorize/google?redirect_uri=http://localhost:3000/oauth2/redirect
```

**Flow:**
1. User clicks "Login with Google" button in frontend
2. Frontend redirects to the above URL
3. User authenticates with Google
4. Google redirects back to: `http://localhost:8080/oauth2/callback/google`
5. Backend processes authentication and redirects to frontend with tokens:
   ```
   http://localhost:3000/oauth2/redirect?token=ACCESS_TOKEN&refreshToken=REFRESH_TOKEN
   ```
6. Frontend extracts and stores tokens

### 2. GitHub OAuth2 Login

**Browser URL:**
```
http://localhost:8080/oauth2/authorize/github?redirect_uri=http://localhost:3000/oauth2/redirect
```

**Flow:** Same as Google OAuth2

### 3. Testing OAuth2 Flow

Since OAuth2 requires browser interaction, here's how to test:

1. **Start the application:**
   ```bash
   ./gradlew bootRun
   ```

2. **Open browser and navigate to:**
   ```
   http://localhost:8080/oauth2/authorize/google?redirect_uri=http://localhost:3000/oauth2/redirect
   ```
   or
   ```
   http://localhost:8080/oauth2/authorize/github?redirect_uri=http://localhost:3000/oauth2/redirect
   ```

3. **After successful authentication**, check the redirect URL for tokens:
   ```
   http://localhost:3000/oauth2/redirect?token=eyJhbGciOiJIUzUxMiJ9...&refreshToken=abc123...
   ```

4. **Extract the token** and use it for API requests:
   ```bash
   # Save token to variable
   TOKEN="eyJhbGciOiJIUzUxMiJ9..."

   # Test authenticated request
   curl -X GET http://localhost:8080/api/v1/users/me \
     -H "Authorization: Bearer $TOKEN"
   ```

### 4. OAuth2 User Registration

When a user logs in via OAuth2 for the first time:
- A new user account is automatically created
- Email is verified by default (OAuth2 providers verify emails)
- Provider type is set (GOOGLE or GITHUB)
- User cannot login with password (OAuth2 only)

**Example Database Entry:**
```json
{
  "id": "uuid",
  "email": "user@gmail.com",
  "name": "John Doe",
  "provider": "GOOGLE",
  "providerId": "google-user-id-123",
  "emailVerified": true,
  "role": "USER",
  "active": true
}
```

### 5. OAuth2 Error Handling

**Error 1: Email Already Registered with Different Provider**
```
http://localhost:3000/oauth2/redirect?error=Looks+like+you're+signed+up+with+GOOGLE+account.+Please+use+your+GOOGLE+account+to+login.
```

**Error 2: Unauthorized Redirect URI**
```
http://localhost:3000/oauth2/redirect?error=Sorry!+We've+got+an+Unauthorized+Redirect+URI+and+can't+proceed+with+the+authentication
```

**Error 3: Email Not Found**
```
http://localhost:3000/oauth2/redirect?error=Email+not+found+from+OAuth2+provider
```

### 6. Testing After OAuth2 Login

After obtaining tokens from OAuth2, test authenticated endpoints:

```bash
# Get user profile
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_OAUTH2_ACCESS_TOKEN"

# Update user profile
curl -X PUT http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_OAUTH2_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Name"
  }'

# Refresh token (when access token expires)
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_OAUTH2_REFRESH_TOKEN"
  }'

# Logout
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Authorization: Bearer YOUR_OAUTH2_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_OAUTH2_REFRESH_TOKEN"
  }'
```

---

## 👤 User Management APIs

**Note:** All these endpoints require authentication (Bearer token in Authorization header)

### 1. Get Current User Profile

```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

**Using variable:**
```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

**Expected Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "email": "demo@example.com",
    "name": "Demo User",
    "avatarUrl": null,
    "provider": "LOCAL",
    "role": "USER",
    "emailVerified": true,
    "lastLoginAt": "2025-12-29T...",
    "currentStreak": 0,
    "longestStreak": 0,
    "createdAt": "2025-12-29T..."
  }
}
```

### 2. Update User Profile

```bash
curl -X PUT "http://localhost:8080/api/v1/users/me?name=Updated%20Name&avatarUrl=https://example.com/avatar.jpg" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

**Update only name:**
```bash
curl -X PUT "http://localhost:8080/api/v1/users/me?name=New%20Name" \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

**Update only avatar:**
```bash
curl -X PUT "http://localhost:8080/api/v1/users/me?avatarUrl=https://i.pravatar.cc/150" \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Profile updated successfully",
  "data": {
    "id": "uuid",
    "email": "demo@example.com",
    "name": "New Name",
    "avatarUrl": "https://i.pravatar.cc/150",
    ...
  }
}
```

### 3. Delete User Account

```bash
curl -X DELETE http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Account deleted successfully"
}
```

---

## 🧪 Complete Testing Flow

Here's a complete script to test the entire authentication and user management flow:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

echo "========================================="
echo "DSA Prep API - Complete Testing Flow"
echo "========================================="

# 1. Health Check
echo -e "\n1. Testing Health Check..."
curl -s $BASE_URL/api/v1/health | jq '.data.status'

# 2. Register User
echo -e "\n2. Registering new user..."
REGISTER_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testflow@example.com",
    "password": "Test1234",
    "name": "Test Flow User"
  }')

echo "$REGISTER_RESPONSE" | jq '.message'

# Extract tokens
ACCESS_TOKEN=$(echo "$REGISTER_RESPONSE" | jq -r '.data.accessToken')
REFRESH_TOKEN=$(echo "$REGISTER_RESPONSE" | jq -r '.data.refreshToken')
USER_ID=$(echo "$REGISTER_RESPONSE" | jq -r '.data.user.id')

echo "Access Token: ${ACCESS_TOKEN:0:50}..."
echo "User ID: $USER_ID"

# 3. Verify email (for testing - direct DB update)
echo -e "\n3. Verifying email (DB update for testing)..."
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "UPDATE users SET email_verified = true WHERE id = '$USER_ID';" > /dev/null 2>&1

# 4. Delete old refresh token for clean login
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "DELETE FROM refresh_tokens WHERE user_id = '$USER_ID';" > /dev/null 2>&1

# 5. Login
echo -e "\n4. Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testflow@example.com",
    "password": "Test1234"
  }')

echo "$LOGIN_RESPONSE" | jq '.message'

# Update tokens from login
ACCESS_TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.data.accessToken')
REFRESH_TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.data.refreshToken')

# 6. Get User Profile
echo -e "\n5. Getting user profile..."
curl -s -X GET $BASE_URL/api/v1/users/me \
  -H "Authorization: Bearer $ACCESS_TOKEN" | jq '.data | {email, name, role}'

# 7. Update Profile
echo -e "\n6. Updating profile..."
curl -s -X PUT "$BASE_URL/api/v1/users/me?name=Updated%20Flow%20User" \
  -H "Authorization: Bearer $ACCESS_TOKEN" | jq '.data.name'

# 8. Refresh Token
echo -e "\n7. Refreshing access token..."
REFRESH_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}")

echo "$REFRESH_RESPONSE" | jq '.message'
NEW_ACCESS_TOKEN=$(echo "$REFRESH_RESPONSE" | jq -r '.data.accessToken')

# 9. Verify new token works
echo -e "\n8. Verifying new access token..."
curl -s -X GET $BASE_URL/api/v1/users/me \
  -H "Authorization: Bearer $NEW_ACCESS_TOKEN" | jq '.data.email'

# 10. Logout
echo -e "\n9. Logging out..."
curl -s -X POST $BASE_URL/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}" | jq '.message'

echo -e "\n========================================="
echo "Testing Complete!"
echo "========================================="
```

**Save this script:**
```bash
# Save to file
cat > test_api.sh << 'EOF'
[paste the script above]
EOF

# Make executable
chmod +x test_api.sh

# Run
./test_api.sh
```

---

## 🛠️ Helper Commands

### Enable Email Verification (for testing)

```bash
# For a specific email
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "UPDATE users SET email_verified = true WHERE email = 'test@example.com';"

# For a specific user ID
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "UPDATE users SET email_verified = true WHERE id = 'USER_UUID_HERE';"
```

### Clean Up Refresh Tokens (to avoid duplicate errors)

```bash
# For specific user
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "DELETE FROM refresh_tokens WHERE user_id = 'USER_UUID_HERE';"

# All refresh tokens
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "DELETE FROM refresh_tokens;"
```

### View Database Data

```bash
# List all users
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "SELECT email, name, email_verified, role FROM users;"

# Count users
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "SELECT COUNT(*) FROM users;"

# Check refresh tokens
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "SELECT user_id, expiry_date FROM refresh_tokens;"
```

### Reset Database

```bash
# Delete all users (cascades to refresh_tokens)
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "DELETE FROM users;"

# Or reset entire database
docker-compose down -v
docker-compose up -d
# Wait for containers to be healthy, then restart application
```

---

## 🧩 Testing with Postman

### Import Collection

1. Create new collection in Postman
2. Set base URL variable: `{{baseUrl}}` = `http://localhost:8080`
3. Add requests as shown above
4. Create environment variable for `accessToken`

### Authentication Flow in Postman

1. **Register** → Save `accessToken` and `refreshToken` from response
2. **Set Token Variable:**
   - In Tests tab of Register request:
   ```javascript
   pm.environment.set("accessToken", pm.response.json().data.accessToken);
   pm.environment.set("refreshToken", pm.response.json().data.refreshToken);
   ```

3. **Use Token in Protected Requests:**
   - Authorization tab → Type: Bearer Token
   - Token: `{{accessToken}}`

---

## 📊 Response Status Codes

| Status Code | Meaning | Example |
|------------|---------|---------|
| 200 OK | Success | User profile retrieved |
| 201 Created | Resource created | User registered |
| 400 Bad Request | Validation error | Invalid email format |
| 401 Unauthorized | Not authenticated | Invalid token |
| 403 Forbidden | Access denied | User not verified |
| 404 Not Found | Resource not found | User doesn't exist |
| 409 Conflict | Duplicate resource | Email already exists |
| 500 Internal Server Error | Server error | Database connection failed |

---

## 🐛 Common Errors & Solutions

### 1. "User is disabled"
```json
{
  "success": false,
  "message": "Authentication failed: User is disabled",
  "errorCode": "AUTH_003"
}
```
**Solution:** Enable email verification:
```bash
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "UPDATE users SET email_verified = true WHERE email = 'your@email.com';"
```

### 2. "Duplicate key value violates unique constraint"
```json
{
  "success": false,
  "message": "An unexpected error occurred"
}
```
**Solution:** Delete existing refresh token:
```bash
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "DELETE FROM refresh_tokens WHERE user_id = 'USER_ID';"
```

### 3. "Email already registered"
```json
{
  "success": false,
  "message": "Email already registered: test@example.com",
  "errorCode": "USER_002"
}
```
**Solution:** Use a different email or delete the existing user

### 4. "Invalid email or password"
```json
{
  "success": false,
  "message": "Invalid email or password",
  "errorCode": "AUTH_001"
}
```
**Solution:** Check credentials or verify email is correct

---

## 📝 Notes

1. **Default Token Expiration:**
   - Access Token: 15 minutes (900000 ms)
   - Refresh Token: 7 days (604800000 ms)

2. **Password Requirements:**
   - Minimum 8 characters
   - At least one uppercase letter
   - At least one lowercase letter
   - At least one number

3. **Email Verification:**
   - Currently defaults to `false` after registration
   - For testing, manually enable in database
   - Production: implement email verification flow

4. **Database Port:**
   - PostgreSQL runs on port **5433** (not default 5432)
   - Update `DATABASE_URL` if needed

---

## 🔗 Related Documentation

- [README.md](README.md) - Complete project documentation
- [PHASE_2_SUMMARY.md](PHASE_2_SUMMARY.md) - Authentication implementation details
- [QUICKSTART.md](QUICKSTART.md) - Quick setup guide
- [Swagger UI](http://localhost:8080/swagger-ui.html) - Interactive API documentation

---

**Last Updated:** December 29, 2025
**API Version:** 1.0.0
**Phase:** 2 - Authentication Complete ✅
