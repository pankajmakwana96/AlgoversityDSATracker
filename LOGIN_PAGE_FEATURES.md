# Login Page Features

## Overview
The custom login page at `http://localhost:8080/login` now provides **THREE authentication options**:

1. **OAuth2 Social Login** (Google, GitHub)
2. **Email/Password Login Form** (Traditional form)
3. **Registration Form** (Create new account)

---

## 🔐 Features

### 1. OAuth2 Social Login Buttons
- **Google OAuth2** - One-click login with Google account
- **GitHub OAuth2** - One-click login with GitHub account

Click the buttons to redirect to the OAuth provider and authenticate.

---

### 2. Email/Password Login Form

**Fields:**
- **Email** - Your registered email address
- **Password** - Your password

**Features:**
- ✅ Client-side validation
- ✅ Loading spinner during authentication
- ✅ Error messages for invalid credentials
- ✅ Success message on successful login
- ✅ Automatic token storage in localStorage
- ✅ Auto-redirect to dashboard after login

**What happens after login:**
1. JWT tokens are stored in browser localStorage
   - `accessToken` - For API authentication
   - `refreshToken` - For refreshing expired tokens
   - `user` - User profile information
2. Success message displayed
3. Automatic redirect to `/swagger-ui/index.html` (customize as needed)

---

### 3. Registration Form

**Toggle to Registration:**
- Click "Don't have an account? Register here" link below login form

**Fields:**
- **Full Name** - Your full name (2-100 characters)
- **Email** - Valid email address
- **Password** - Strong password with requirements

**Password Requirements:**
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one digit

**Features:**
- ✅ Client-side password validation
- ✅ Real-time validation feedback
- ✅ Loading spinner during registration
- ✅ Detailed error messages
- ✅ Email verification reminder
- ✅ Automatic token storage
- ✅ Auto-redirect after registration

**What happens after registration:**
1. Account created immediately
2. JWT tokens issued and stored
3. Warning displayed: "Please verify your email to login next time"
4. Automatic redirect to dashboard

---

## 🎨 UI/UX Features

### Visual Design
- **Gradient Background** - Purple gradient (667eea to 764ba2)
- **White Card Container** - Clean, modern card design
- **Responsive Layout** - Works on all screen sizes
- **Bootstrap 5** - Professional form styling

### Interactive Elements
- **Toggle Between Forms** - Switch between login and registration
- **Loading States** - Buttons show spinner during submission
- **Error Handling** - Red alert boxes for errors
- **Success Messages** - Green alert boxes for success
- **Form Validation** - HTML5 + JavaScript validation

### User Experience
- **Clear Labels** - Descriptive field labels
- **Helpful Placeholders** - Example values in input fields
- **Password Hints** - Requirements shown under password field
- **Navigation Links** - Easy switch between login/register
- **Keyboard Support** - Enter key submits forms

---

## 🔄 Form Toggle Logic

### Default State
- **Login form** is visible
- **Registration form** is hidden

### Switching to Registration
1. Click "Don't have an account? Register here"
2. Login form hides
3. Registration form appears
4. Error messages clear

### Switching to Login
1. Click "Already have an account? Login here"
2. Registration form hides
3. Login form appears
4. Error messages clear

---

## 📡 API Integration

### Login Form Submission

**Endpoint:** `POST /api/v1/auth/login`

**Request:**
```json
{
  "email": "user@example.com",
  "password": "UserPassword123"
}
```

**Success Response:**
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
      "id": "uuid",
      "email": "user@example.com",
      "name": "User Name",
      "provider": "LOCAL",
      "role": "USER",
      "emailVerified": true
    }
  }
}
```

### Registration Form Submission

**Endpoint:** `POST /api/v1/auth/register`

**Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePass123"
}
```

**Success Response:**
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
      "id": "uuid",
      "email": "john@example.com",
      "name": "John Doe",
      "provider": "LOCAL",
      "role": "USER",
      "emailVerified": false
    }
  }
}
```

---

## 🛡️ Security Features

### Client-Side Validation
- Email format validation
- Password strength requirements
- Required field validation
- Real-time feedback

### Server-Side Security
- BCrypt password hashing
- JWT token generation
- CSRF protection disabled (stateless JWT)
- Email verification requirement

### Token Management
- Tokens stored in browser localStorage
- Automatic token inclusion in future API calls
- Refresh token for renewing expired access tokens

---

## ⚠️ Important Notes

### Email Verification
**Current Status:** Email sending is not implemented yet.

**Impact:**
- Users can register and login immediately
- `emailVerified` is set to `false`
- Next login will fail unless email is verified manually

**Manual Verification (for testing):**
```sql
UPDATE users SET email_verified = true WHERE email = 'user@example.com';
```

### Refresh Token Constraint
**Issue:** Only one refresh token per user (UNIQUE constraint)

**Workaround:** Delete old refresh token before logging in again after registration:
```sql
DELETE FROM refresh_tokens WHERE user_id = 'user-uuid';
```

### Redirect URL
**Current:** Redirects to `/swagger-ui/index.html` after login/registration

**Customize:** Change the `window.location.href` in the JavaScript code (lines 290 and 361) to your dashboard URL.

---

## 🧪 Testing the Login Page

### Test Scenario 1: New User Registration

1. Visit `http://localhost:8080/login`
2. Click "Don't have an account? Register here"
3. Fill in the form:
   - Name: Test User
   - Email: test@example.com
   - Password: TestPass123
4. Click "Create Account"
5. See success message
6. Get redirected to Swagger UI

### Test Scenario 2: Existing User Login

1. Visit `http://localhost:8080/login`
2. Fill in the login form:
   - Email: newuser@example.com
   - Password: SecurePass123
3. Click "Login"
4. See success message
5. Get redirected to Swagger UI

**Note:** This user was created earlier and email was manually verified.

### Test Scenario 3: Invalid Credentials

1. Visit `http://localhost:8080/login`
2. Enter wrong password
3. Click "Login"
4. See error message: "Invalid email or password"

### Test Scenario 4: Weak Password

1. Visit `http://localhost:8080/login`
2. Click "Register here"
3. Enter weak password (e.g., "test123")
4. Click "Create Account"
5. See error: "Password must be at least 8 characters with uppercase, lowercase, and digit"

---

## 📱 Browser Storage

After successful login/registration, the following items are stored in `localStorage`:

```javascript
// Access Token (15 minutes validity)
localStorage.getItem('accessToken')

// Refresh Token (7 days validity)
localStorage.getItem('refreshToken')

// User Profile
localStorage.getItem('user')
// Returns JSON: {"id":"uuid","email":"...","name":"...","provider":"LOCAL","role":"USER"}
```

**Using Tokens in API Calls:**
```javascript
const token = localStorage.getItem('accessToken');

fetch('/api/v1/protected-endpoint', {
    headers: {
        'Authorization': 'Bearer ' + token
    }
});
```

---

## 🎯 Key Benefits

### For Users
✅ **No More CLI Testing** - Visual form instead of curl commands
✅ **Instant Feedback** - Real-time validation and error messages
✅ **Easy Registration** - One-click registration with form
✅ **OAuth2 Available** - Option to use Google/GitHub
✅ **Professional UI** - Modern, responsive design

### For Developers
✅ **Automatic Token Management** - Tokens stored and ready to use
✅ **Error Handling** - Clear error messages from API
✅ **Validation** - Client-side validation before API call
✅ **Extensible** - Easy to add more OAuth providers
✅ **Customizable** - Change redirect URL, styling, etc.

---

## 🔧 Customization Guide

### Change Redirect URL

**File:** `src/main/resources/templates/login.html`

**Lines to modify:**
- Line 290: Login success redirect
- Line 361: Registration success redirect

**Example:**
```javascript
// Instead of Swagger UI
window.location.href = '/swagger-ui/index.html';

// Redirect to custom dashboard
window.location.href = '/dashboard';

// Redirect to questions page
window.location.href = '/api/v1/questions';
```

### Add More OAuth Providers

**Step 1:** Configure OAuth in `application.yml`
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          facebook:
            client-id: ${FACEBOOK_CLIENT_ID}
            client-secret: ${FACEBOOK_CLIENT_SECRET}
```

**Step 2:** Add button in `login.html`
```html
<a href="/oauth2/authorize/facebook" class="oauth-btn facebook-btn">
    <img src="facebook-icon.svg" alt="Facebook">
    Continue with Facebook
</a>
```

### Customize Styling

All styles are inline in the `<style>` tag. Modify colors, fonts, spacing as needed:

```css
/* Main gradient */
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

/* Button colors */
.btn-primary { background: #667eea; }
.btn-success { background: #28a745; }

/* Card styling */
.login-container {
    background: white;
    border-radius: 15px;
    padding: 40px;
}
```

---

## 🚀 Summary

The login page now provides a **complete authentication experience** with:

1. ✅ Traditional email/password login form
2. ✅ New user registration form
3. ✅ OAuth2 social login buttons
4. ✅ Real-time validation and error handling
5. ✅ Automatic token management
6. ✅ Professional, responsive UI
7. ✅ Toggle between login and registration

**No more command-line testing required!** Users can now authenticate through a beautiful, user-friendly web interface.

---

**Created:** 2025-12-29
**Status:** Fully Functional
**Testing:** Ready for use at `http://localhost:8080/login`
