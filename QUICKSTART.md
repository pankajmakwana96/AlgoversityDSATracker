# Quick Start Guide - DSA Prep API

Get the DSA Prep API running in 5 minutes!

---

## Prerequisites

- ✅ Java 17+ installed
- ✅ Docker and Docker Compose installed (or PostgreSQL/Redis running locally)

---

## Step 1: Start Database & Redis

```bash
# Start PostgreSQL and Redis using Docker Compose
docker-compose up -d

# Verify containers are running
docker-compose ps

# Expected output:
# dsaprep-postgres   running   0.0.0.0:5432->5432/tcp
# dsaprep-redis      running   0.0.0.0:6379->6379/tcp
```

---

## Step 2: Run the Application

```bash
# Clean and build the project
./gradlew clean build

# Run the application
./gradlew bootRun

# Wait for: "Started DsaPrepApplication in X.XXX seconds"
```

The application will:
- ✅ Connect to PostgreSQL
- ✅ Run Flyway migrations (create tables + seed data)
- ✅ Start on port 8080

---

## Step 3: Test the API

### Option A: Using cURL

#### Register a New User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "Demo1234",
    "name": "Demo User"
  }'
```

Copy the `accessToken` from the response.

#### Get Your Profile
```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

### Option B: Using Swagger UI

1. Open browser: `http://localhost:8080/swagger-ui.html`
2. Click **POST /api/v1/auth/register**
3. Click "Try it out"
4. Enter:
   ```json
   {
     "email": "demo@example.com",
     "password": "Demo1234",
     "name": "Demo User"
   }
   ```
5. Click "Execute"
6. Copy the `accessToken` from response
7. Click the "Authorize" 🔒 button at the top
8. Enter: `Bearer YOUR_ACCESS_TOKEN`
9. Click "Authorize" then "Close"
10. Now all protected endpoints are accessible!

---

## Step 4: Verify Database

```bash
# Connect to PostgreSQL
docker exec -it dsaprep-postgres psql -U postgres -d dsaprep

# Check tables
\dt

# Check seed data
SELECT COUNT(*) FROM topics;    -- Should return 20
SELECT COUNT(*) FROM patterns;  -- Should return 29
SELECT COUNT(*) FROM companies; -- Should return 45

# Check your registered user
SELECT email, name, role FROM users;

# Exit
\q
```

---

## Quick API Reference

### Authentication Endpoints (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login with email/password |
| POST | `/api/v1/auth/refresh` | Refresh access token |
| POST | `/api/v1/auth/logout` | Logout |

### User Endpoints (Protected)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/users/me` | Get current user profile |
| PUT | `/api/v1/users/me` | Update profile |
| DELETE | `/api/v1/users/me` | Delete account |

### Health Endpoints (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/health` | Health check |
| GET | `/api/v1/health/ready` | Readiness check |
| GET | `/actuator/health` | Actuator health |

---

## Sample Requests

### Register
```bash
POST /api/v1/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "Secure123",
  "name": "John Doe"
}
```

### Login
```bash
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "Secure123"
}
```

### Get Profile
```bash
GET /api/v1/users/me
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

---

## Environment Variables (Optional)

Create a `.env` file in the project root:

```env
# Database
DATABASE_URL=jdbc:postgresql://localhost:5432/dsaprep
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT (IMPORTANT: Change in production!)
JWT_SECRET=your-secret-key-must-be-at-least-256-bits-long-change-in-production

# Profile
SPRING_PROFILES_ACTIVE=dev
```

---

## Stopping the Application

```bash
# Stop the Spring Boot app
Ctrl + C

# Stop Docker containers
docker-compose down

# Stop and remove volumes (clears database)
docker-compose down -v
```

---

## Troubleshooting

### Port 8080 Already in Use
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

### Port 5432/6379 Already in Use
```bash
# Change ports in docker-compose.yml
ports:
  - "5433:5432"  # Use 5433 instead of 5432
```

Then update `DATABASE_URL`:
```
jdbc:postgresql://localhost:5433/dsaprep
```

### Database Connection Failed
```bash
# Check if PostgreSQL is running
docker-compose ps

# View PostgreSQL logs
docker-compose logs postgres

# Restart containers
docker-compose restart
```

### Flyway Migration Errors
```bash
# Drop and recreate database
docker-compose down -v
docker-compose up -d
./gradlew bootRun
```

---

## What's Next?

After successfully running the API:

1. ✅ **Explore Swagger UI** - `http://localhost:8080/swagger-ui.html`
2. ✅ **Check Database** - View tables and seed data
3. ✅ **Test All Endpoints** - Try register, login, profile operations
4. ✅ **Integrate with Frontend** - Connect your Android/web app
5. ✅ **Read PHASE_2_SUMMARY.md** - Understand the authentication architecture

---

## Support

For issues or questions:
- Check [README.md](README.md) for detailed documentation
- Check [PHASE_2_SUMMARY.md](PHASE_2_SUMMARY.md) for authentication details
- Review application logs for error messages

---

**You're all set! 🚀 The DSA Prep API is ready for development!**
