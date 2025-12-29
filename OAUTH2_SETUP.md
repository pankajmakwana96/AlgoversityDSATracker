# OAuth2 Setup Guide - DSA Prep API

This guide explains how to set up and use OAuth2 authentication (Google and GitHub) in the DSA Prep API.

## Table of Contents

1. [Overview](#overview)
2. [Google OAuth2 Setup](#google-oauth2-setup)
3. [GitHub OAuth2 Setup](#github-oauth2-setup)
4. [Environment Configuration](#environment-configuration)
5. [OAuth2 Login Flow](#oauth2-login-flow)
6. [API Endpoints](#api-endpoints)
7. [Testing OAuth2](#testing-oauth2)
8. [Troubleshooting](#troubleshooting)

## Overview

The DSA Prep API supports OAuth2 authentication with:
- **Google** (using Google Cloud Platform)
- **GitHub** (using GitHub OAuth Apps)

When users authenticate via OAuth2:
1. They're redirected to the OAuth2 provider (Google/GitHub)
2. After successful authentication, they're redirected back to the app
3. The API generates JWT tokens (access + refresh)
4. Tokens are sent to the frontend via query parameters

## Google OAuth2 Setup

### 1. Create a Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project (or select an existing one)
3. Enable the **Google+ API**

### 2. Create OAuth2 Credentials

1. Go to **APIs & Services > Credentials**
2. Click **Create Credentials > OAuth client ID**
3. Select **Web application**
4. Configure the OAuth consent screen if not already done
5. Add **Authorized redirect URIs**:
   ```
   http://localhost:8080/oauth2/callback/google
   http://localhost:8080/oauth2/callback/google/
   https://yourdomain.com/oauth2/callback/google
   ```
6. Copy the **Client ID** and **Client Secret**

### 3. Configure OAuth Consent Screen

1. Go to **APIs & Services > OAuth consent screen**
2. Choose **External** (for public apps) or **Internal** (for organization only)
3. Fill in:
   - **App name**: DSA Prep
   - **User support email**: Your email
   - **Developer contact information**: Your email
4. Add scopes:
   - `userinfo.email`
   - `userinfo.profile`
5. Add test users (if in testing mode)

## GitHub OAuth2 Setup

### 1. Create a GitHub OAuth App

1. Go to [GitHub Settings > Developer Settings > OAuth Apps](https://github.com/settings/developers)
2. Click **New OAuth App**
3. Fill in:
   - **Application name**: DSA Prep
   - **Homepage URL**: `http://localhost:8080` (or your domain)
   - **Authorization callback URL**: `http://localhost:8080/oauth2/callback/github`
4. Click **Register application**
5. Copy the **Client ID**
6. Generate a new **Client Secret** and copy it

### 2. Multiple Callback URLs (Production)

For production, you may need to create separate OAuth apps:
- **Development**: `http://localhost:8080/oauth2/callback/github`
- **Production**: `https://yourdomain.com/oauth2/callback/github`

## Environment Configuration

Add the following environment variables to your `.env` file or system environment:

```bash
# Google OAuth2
GOOGLE_CLIENT_ID=your-google-client-id.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=your-google-client-secret

# GitHub OAuth2
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret

# Frontend URL (where users will be redirected after OAuth2 login)
FRONTEND_URL=http://localhost:3000

# App Base URL (your backend URL)
APP_BASE_URL=http://localhost:8080
```

### application.yml Configuration

The `application.yml` already has OAuth2 configured:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID:your-google-client-id}
            client-secret: ${GOOGLE_CLIENT_SECRET:your-google-client-secret}
            scope:
              - email
              - profile
            redirect-uri: "{baseUrl}/oauth2/callback/{registrationId}"
          github:
            client-id: ${GITHUB_CLIENT_ID:your-github-client-id}
            client-secret: ${GITHUB_CLIENT_SECRET:your-github-client-secret}
            scope:
              - user:email
              - read:user
            redirect-uri: "{baseUrl}/oauth2/callback/{registrationId}"

app:
  frontend-url: ${FRONTEND_URL:http://localhost:3000}
  base-url: ${APP_BASE_URL:http://localhost:8080}
```

## OAuth2 Login Flow

### 1. User Initiates OAuth2 Login

The frontend should redirect users to:

```
GET http://localhost:8080/oauth2/authorize/{provider}?redirect_uri={frontend_callback_url}
```

**Example:**
```
GET http://localhost:8080/oauth2/authorize/google?redirect_uri=http://localhost:3000/oauth2/redirect
GET http://localhost:8080/oauth2/authorize/github?redirect_uri=http://localhost:3000/oauth2/redirect
```

**Parameters:**
- `{provider}`: Either `google` or `github`
- `redirect_uri` (optional): Where to redirect users after authentication (defaults to `FRONTEND_URL`)

### 2. OAuth2 Provider Authentication

The user is redirected to Google/GitHub to authenticate and authorize the app.

### 3. Callback to Backend

After successful authentication, the OAuth2 provider redirects to:
```
http://localhost:8080/oauth2/callback/{provider}?code=...&state=...
```

### 4. Backend Processing

The backend:
1. Validates the OAuth2 callback
2. Retrieves user information from the provider
3. Creates or updates the user in the database
4. Generates JWT tokens (access + refresh)
5. Redirects to the frontend with tokens

### 5. Frontend Receives Tokens

The user is redirected to:
```
http://localhost:3000/oauth2/redirect?token={access_token}&refreshToken={refresh_token}
```

**Example:**
```
http://localhost:3000/oauth2/redirect?token=eyJhbGciOiJIUzUxMiJ9...&refreshToken=a1b2c3d4-e5f6-7890...
```

### 6. Frontend Extracts and Stores Tokens

The frontend should:
1. Extract `token` and `refreshToken` from URL query parameters
2. Store them securely (e.g., localStorage, sessionStorage, or httpOnly cookies)
3. Use the `token` for subsequent API requests
4. Clear the URL parameters

**Example JavaScript:**
```javascript
// Extract tokens from URL
const urlParams = new URLSearchParams(window.location.search);
const accessToken = urlParams.get('token');
const refreshToken = urlParams.get('refreshToken');

if (accessToken && refreshToken) {
  // Store tokens
  localStorage.setItem('accessToken', accessToken);
  localStorage.setItem('refreshToken', refreshToken);

  // Clear URL parameters
  window.history.replaceState({}, document.title, window.location.pathname);

  // Redirect to dashboard or home
  window.location.href = '/dashboard';
}
```

## API Endpoints

### OAuth2 Authorization Endpoints

```
GET /oauth2/authorize/google
GET /oauth2/authorize/github
```

**Query Parameters:**
- `redirect_uri` (optional): Frontend URL for post-login redirect

### OAuth2 Callback Endpoints (Handled by Spring Security)

```
GET /oauth2/callback/google
GET /oauth2/callback/github
```

These are automatically handled by Spring Security OAuth2.

## Testing OAuth2

### 1. Start the Application

```bash
./gradlew bootRun
```

### 2. Test Google OAuth2

1. Open your browser
2. Navigate to:
   ```
   http://localhost:8080/oauth2/authorize/google?redirect_uri=http://localhost:3000/oauth2/redirect
   ```
3. You'll be redirected to Google login
4. After authentication, check the redirect URL for tokens

### 3. Test GitHub OAuth2

1. Open your browser
2. Navigate to:
   ```
   http://localhost:8080/oauth2/authorize/github?redirect_uri=http://localhost:3000/oauth2/redirect
   ```
3. You'll be redirected to GitHub login
4. After authentication, check the redirect URL for tokens

### 4. Use Tokens for API Requests

Once you have the access token, use it for authenticated requests:

```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## Troubleshooting

### "Redirect URI mismatch" Error

**Cause:** The redirect URI in your request doesn't match what's configured in Google/GitHub.

**Solution:**
- Ensure the redirect URI exactly matches (including trailing slashes)
- Check both the OAuth app settings and your environment variables

### "Email not found from OAuth2 provider"

**Cause:** The OAuth2 provider didn't return an email address.

**Solution:**
- Ensure you've requested the correct scopes (`email` for Google, `user:email` for GitHub)
- For GitHub, ensure the user has a public email or granted access to their private email

### User Already Registered with Different Provider

**Error:** "Looks like you're signed up with GOOGLE account. Please use your GOOGLE account to login."

**Cause:** The user previously registered with a different OAuth2 provider using the same email.

**Solution:**
- Users must use the same provider they originally registered with
- Alternatively, implement account linking in your frontend

### Token Expired or Invalid

**Error:** 401 Unauthorized when using the token

**Solution:**
- Use the refresh token to get a new access token:
  ```bash
  curl -X POST http://localhost:8080/api/v1/auth/refresh \
    -H "Content-Type: application/json" \
    -d '{"refreshToken": "YOUR_REFRESH_TOKEN"}'
  ```

### CORS Issues

**Error:** CORS policy blocking requests

**Solution:**
- Ensure your frontend URL is in the `CORS_ORIGINS` environment variable:
  ```bash
  CORS_ORIGINS=http://localhost:3000,http://localhost:8081
  ```

## Security Considerations

1. **HTTPS in Production**: Always use HTTPS for OAuth2 in production
2. **Client Secret Security**: Never expose client secrets in frontend code
3. **Token Storage**: Store tokens securely (prefer httpOnly cookies over localStorage)
4. **CSRF Protection**: The app uses cookie-based CSRF protection for OAuth2 state
5. **Redirect URI Validation**: Only authorized redirect URIs are allowed
6. **Token Expiration**: Access tokens expire in 15 minutes, refresh tokens in 7 days

## Architecture Overview

### Key Components

1. **CustomOAuth2UserService**: Handles user registration and login via OAuth2
2. **OAuth2AuthenticationSuccessHandler**: Generates JWT tokens and redirects with tokens
3. **OAuth2AuthenticationFailureHandler**: Handles authentication failures
4. **HttpCookieOAuth2AuthorizationRequestRepository**: Cookie-based state management
5. **OAuth2UserInfo**: Abstract interface for provider-specific user information
6. **GoogleOAuth2UserInfo**: Google-specific user information extractor
7. **GithubOAuth2UserInfo**: GitHub-specific user information extractor

### Database Schema

Users authenticated via OAuth2 are stored with:
- `provider`: GOOGLE, GITHUB, or LOCAL
- `provider_id`: The OAuth2 provider's user ID
- `email_verified`: Always `true` for OAuth2 users
- `password`: `null` for OAuth2 users (they can't login with password)

### Token Generation

After successful OAuth2 authentication:
1. A JWT access token is generated (15-minute expiration)
2. A refresh token is created in the database (7-day expiration)
3. Both tokens are returned to the frontend via query parameters

## Next Steps

1. Implement the frontend OAuth2 login buttons
2. Create the OAuth2 redirect page to extract and store tokens
3. Add account linking functionality (optional)
4. Implement proper token refresh logic in the frontend
5. Add analytics/logging for OAuth2 login events

## Support

For issues or questions:
- Check the application logs for detailed error messages
- Review the OAuth2 provider's documentation
- Ensure all environment variables are correctly set
- Verify the OAuth2 app settings in Google Cloud Console / GitHub Settings
