#!/bin/bash

# DSA Prep API - Automated Testing Script
# Tests all implemented endpoints

BASE_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "========================================="
echo "DSA Prep API - Complete Testing Flow"
echo "========================================="

# Function to print test results
print_test() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $2"
    else
        echo -e "${RED}✗${NC} $2"
    fi
}

# 1. Health Check
echo -e "\n${YELLOW}[1/10]${NC} Testing Health Check..."
HEALTH=$(curl -s $BASE_URL/api/v1/health)
if echo "$HEALTH" | grep -q '"status":"UP"'; then
    print_test 0 "Health check passed"
else
    print_test 1 "Health check failed"
    echo "$HEALTH"
fi

# 2. Register User
echo -e "\n${YELLOW}[2/10]${NC} Registering new user..."
TIMESTAMP=$(date +%s)
TEST_EMAIL="testuser${TIMESTAMP}@example.com"

REGISTER_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d "{
    \"email\": \"$TEST_EMAIL\",
    \"password\": \"Test1234\",
    \"name\": \"Test User $TIMESTAMP\"
  }")

if echo "$REGISTER_RESPONSE" | grep -q '"success":true'; then
    print_test 0 "User registration successful"

    # Extract tokens
    ACCESS_TOKEN=$(echo "$REGISTER_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['accessToken'])" 2>/dev/null)
    REFRESH_TOKEN=$(echo "$REGISTER_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['refreshToken'])" 2>/dev/null)
    USER_ID=$(echo "$REGISTER_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['user']['id'])" 2>/dev/null)

    echo "   User ID: $USER_ID"
    echo "   Email: $TEST_EMAIL"
else
    print_test 1 "User registration failed"
    echo "$REGISTER_RESPONSE"
    exit 1
fi

# 3. Verify email (for testing)
echo -e "\n${YELLOW}[3/10]${NC} Verifying email (DB update for testing)..."
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "UPDATE users SET email_verified = true WHERE id = '$USER_ID';" > /dev/null 2>&1

if [ $? -eq 0 ]; then
    print_test 0 "Email verified in database"
else
    print_test 1 "Email verification failed"
fi

# 4. Clean refresh tokens
echo -e "\n${YELLOW}[4/10]${NC} Cleaning up refresh tokens..."
docker exec dsaprep-postgres psql -U postgres -d dsaprep \
  -c "DELETE FROM refresh_tokens WHERE user_id = '$USER_ID';" > /dev/null 2>&1
print_test 0 "Refresh tokens cleaned"

# 5. Login
echo -e "\n${YELLOW}[5/10]${NC} Testing login..."
LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d "{
    \"email\": \"$TEST_EMAIL\",
    \"password\": \"Test1234\"
  }")

if echo "$LOGIN_RESPONSE" | grep -q '"success":true'; then
    print_test 0 "Login successful"

    # Update tokens from login
    ACCESS_TOKEN=$(echo "$LOGIN_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['accessToken'])" 2>/dev/null)
    REFRESH_TOKEN=$(echo "$LOGIN_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['refreshToken'])" 2>/dev/null)
else
    print_test 1 "Login failed"
    echo "$LOGIN_RESPONSE"
fi

# 6. Get User Profile
echo -e "\n${YELLOW}[6/10]${NC} Testing get user profile..."
PROFILE_RESPONSE=$(curl -s -X GET $BASE_URL/api/v1/users/me \
  -H "Authorization: Bearer $ACCESS_TOKEN")

if echo "$PROFILE_RESPONSE" | grep -q "$TEST_EMAIL"; then
    print_test 0 "Get profile successful"
    USER_NAME=$(echo "$PROFILE_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['name'])" 2>/dev/null)
    echo "   Name: $USER_NAME"
else
    print_test 1 "Get profile failed"
    echo "$PROFILE_RESPONSE"
fi

# 7. Update Profile
echo -e "\n${YELLOW}[7/10]${NC} Testing profile update..."
UPDATE_RESPONSE=$(curl -s -X PUT "$BASE_URL/api/v1/users/me?name=Updated%20User" \
  -H "Authorization: Bearer $ACCESS_TOKEN")

if echo "$UPDATE_RESPONSE" | grep -q "Updated User"; then
    print_test 0 "Profile update successful"
else
    print_test 1 "Profile update failed"
    echo "$UPDATE_RESPONSE"
fi

# 8. Refresh Token
echo -e "\n${YELLOW}[8/10]${NC} Testing token refresh..."
REFRESH_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}")

if echo "$REFRESH_RESPONSE" | grep -q '"success":true'; then
    print_test 0 "Token refresh successful"
    NEW_ACCESS_TOKEN=$(echo "$REFRESH_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['accessToken'])" 2>/dev/null)
else
    print_test 1 "Token refresh failed"
    echo "$REFRESH_RESPONSE"
fi

# 9. Verify new token works
echo -e "\n${YELLOW}[9/10]${NC} Verifying new access token..."
VERIFY_RESPONSE=$(curl -s -X GET $BASE_URL/api/v1/users/me \
  -H "Authorization: Bearer $NEW_ACCESS_TOKEN")

if echo "$VERIFY_RESPONSE" | grep -q "$TEST_EMAIL"; then
    print_test 0 "New token verification successful"
else
    print_test 1 "New token verification failed"
    echo "$VERIFY_RESPONSE"
fi

# 10. Logout
echo -e "\n${YELLOW}[10/10]${NC} Testing logout..."
LOGOUT_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}")

if echo "$LOGOUT_RESPONSE" | grep -q '"success":true'; then
    print_test 0 "Logout successful"
else
    print_test 1 "Logout failed"
    echo "$LOGOUT_RESPONSE"
fi

# Summary
echo -e "\n========================================="
echo -e "${GREEN}Testing Complete!${NC}"
echo "========================================="
echo ""
echo "Test user created:"
echo "  Email: $TEST_EMAIL"
echo "  Password: Test1234"
echo ""
echo "You can now:"
echo "  1. Test manually with these credentials"
echo "  2. Access Swagger UI: http://localhost:8080/swagger-ui.html"
echo "  3. View API docs: API_TESTING.md"
echo ""
