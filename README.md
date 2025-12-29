# DSA Prep API - Interview Preparation Platform Backend

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-red.svg)](https://redis.io/)

A comprehensive REST API backend for a Data Structures & Algorithms (DSA) Interview Preparation Android application. This platform helps students and professionals prepare for coding interviews at top tech companies with curated questions, solution approaches, progress tracking, and personalized learning paths.

---

## 📋 Table of Contents

- [Phase 1 - Foundation (COMPLETED)](#phase-1---foundation-completed)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Development Roadmap](#development-roadmap)

---

## 🎯 Phase 1 - Foundation (COMPLETED)

### ✅ What's Been Implemented

Phase 1 establishes the complete foundation for the DSA Prep API backend:

#### 1. **Project Setup & Dependencies**
- ✅ Java 17 + Spring Boot 3.2.1
- ✅ Gradle build configuration with all required dependencies
- ✅ Spring Data JPA for database operations
- ✅ Spring Security framework
- ✅ JWT authentication libraries (jjwt 0.12.3)
- ✅ Redis for caching
- ✅ Flyway for database migrations
- ✅ Lombok for reducing boilerplate code
- ✅ MapStruct for DTO mapping
- ✅ SpringDoc OpenAPI for API documentation
- ✅ Testcontainers for integration testing

#### 2. **Database Schema & Migrations**
- ✅ 9 Flyway migration scripts for schema creation
- ✅ 8 Core entities with JPA annotations
- ✅ Proper indexes for query optimization
- ✅ Foreign key relationships and constraints
- ✅ Seed data migrations

#### 3. **Pre-loaded Data**
- ✅ **20 DSA Topics** (Arrays, Trees, Graphs, DP, etc.)
- ✅ **29 Coding Patterns** (Two Pointers, Sliding Window, DFS, BFS, etc.)
- ✅ **45 Top Tech Companies** (Google, Amazon, Meta, Microsoft, etc.)

#### 4. **Entity Layer**
Complete JPA entity model with:
- ✅ User entity with OAuth2 support
- ✅ Question and Solution entities
- ✅ Topic, Pattern, and Company entities
- ✅ Progress tracking entity
- ✅ RefreshToken entity for JWT
- ✅ Auditable base entity with auto-timestamps

#### 5. **Exception Handling Framework**
- ✅ Custom exception classes
- ✅ Global exception handler with @ControllerAdvice
- ✅ Standardized API response format
- ✅ Validation error handling

#### 6. **Configuration**
- ✅ Multi-environment configuration (dev, prod)
- ✅ PostgreSQL database configuration
- ✅ Redis cache configuration
- ✅ OAuth2 client setup (Google, GitHub)
- ✅ JWT configuration
- ✅ CORS configuration
- ✅ Actuator endpoints for monitoring

---

## 🚀 Features

### Current Features (Phase 1)
- ✅ Production-ready project structure
- ✅ Database schema with proper relationships
- ✅ Pre-loaded topics, patterns, and companies
- ✅ Exception handling framework
- ✅ Multi-environment configuration

### Upcoming Features (Phase 2-6)
- 🔄 JWT-based authentication with refresh tokens
- 🔄 OAuth2 login (Google, GitHub)
- 🔄 Password reset and email verification
- 🔄 RESTful APIs for questions, topics, patterns
- 🔄 Advanced filtering and pagination
- 🔄 Progress tracking with streak calculation
- 🔄 Dashboard statistics
- 🔄 Redis caching for performance
- 🔄 Comprehensive test coverage
- 🔄 Docker containerization

---

## 🛠️ Technology Stack

### Core Technologies
- **Java 17** - LTS version with modern features
- **Spring Boot 3.2.1** - Application framework
- **Spring Data JPA** - Database abstraction layer
- **Spring Security 6** - Authentication & authorization
- **PostgreSQL 15** - Primary relational database
- **Redis 7** - Caching and session management
- **Flyway** - Database version control

### Libraries & Tools
- **jjwt 0.12.3** - JWT token generation and validation
- **Lombok** - Reduce boilerplate code
- **MapStruct 1.5.5** - Type-safe bean mapping
- **SpringDoc OpenAPI** - API documentation (Swagger)
- **Gradle** - Build automation
- **Testcontainers** - Integration testing with containers
- **JUnit 5 + Mockito** - Unit and integration testing

### Development Tools
- **Spring Boot DevTools** - Hot reload during development
- **Spring Boot Actuator** - Application monitoring
- **H2 Database** - In-memory database for testing

---

## 📦 Prerequisites

Before running this application, ensure you have:

1. **Java 17 or higher**
   ```bash
   java -version
   # Should show version 17.x.x or higher
   ```

2. **PostgreSQL 15 or higher**
   ```bash
   psql --version
   # Should show version 15.x or higher
   ```

3. **Redis 7 or higher** (optional for Phase 1, required for Phase 5)
   ```bash
   redis-server --version
   # Should show version 7.x.x or higher
   ```

4. **Gradle 8.x** (wrapper included in project)
   ```bash
   ./gradlew --version
   ```

---

## 🏁 Getting Started

### Step 1: Clone the Repository

```bash
git clone <your-repo-url>
cd AlgoversityDSATracker
```

### Step 2: Set Up PostgreSQL Database

#### Option A: Using PostgreSQL CLI
```bash
# Create database
psql -U postgres
CREATE DATABASE dsaprep;
\q
```

#### Option B: Using Docker
```bash
docker run --name dsaprep-postgres \
  -e POSTGRES_DB=dsaprep \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:15-alpine
```

### Step 3: Set Up Redis (Optional for Phase 1)

```bash
# Using Docker
docker run --name dsaprep-redis \
  -p 6379:6379 \
  -d redis:7-alpine
```

### Step 4: Configure Environment Variables

Create a `.env` file or export environment variables:

```bash
# Database Configuration
export DATABASE_URL=jdbc:postgresql://localhost:5432/dsaprep
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres

# Redis Configuration (for Phase 5)
export REDIS_HOST=localhost
export REDIS_PORT=6379

# JWT Configuration (for Phase 2)
export JWT_SECRET=your-secret-key-minimum-256-bits-change-in-production

# OAuth2 Configuration (for Phase 2)
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret

# Application Configuration
export SPRING_PROFILES_ACTIVE=dev
```

### Step 5: Build the Project

```bash
# Clean and build
./gradlew clean build

# Skip tests if needed
./gradlew clean build -x test
```

### Step 6: Run Database Migrations

Flyway will automatically run migrations on application startup. To verify:

```bash
# Run the application (migrations will execute automatically)
./gradlew bootRun
```

Check the logs for:
```
Flyway migration... Successfully applied 12 migrations
```

### Step 7: Verify Database Setup

```bash
# Connect to PostgreSQL
psql -U postgres -d dsaprep

# Check tables
\dt

# Should show:
# users, topics, patterns, companies, questions, solutions,
# question_companies, user_progress, refresh_tokens

# Check seed data
SELECT COUNT(*) FROM topics;    -- Should return 20
SELECT COUNT(*) FROM patterns;  -- Should return 29
SELECT COUNT(*) FROM companies; -- Should return 45

\q
```

---

## 📁 Project Structure

```
AlgoversityDSATracker/
├── src/
│   ├── main/
│   │   ├── java/com/dsaprep/api/
│   │   │   ├── DsaPrepApplication.java          # Main application class
│   │   │   ├── config/                          # Configuration classes (Phase 2)
│   │   │   ├── controller/                      # REST controllers (Phase 3+)
│   │   │   ├── service/                         # Business logic (Phase 2+)
│   │   │   ├── repository/                      # JPA repositories (Phase 2+)
│   │   │   ├── entity/                          # ✅ JPA entities
│   │   │   │   ├── User.java
│   │   │   │   ├── Question.java
│   │   │   │   ├── Solution.java
│   │   │   │   ├── Topic.java
│   │   │   │   ├── Pattern.java
│   │   │   │   ├── Company.java
│   │   │   │   ├── Progress.java
│   │   │   │   ├── RefreshToken.java
│   │   │   │   └── audit/
│   │   │   │       └── AuditableEntity.java
│   │   │   ├── dto/                             # Data Transfer Objects (Phase 2+)
│   │   │   │   ├── request/
│   │   │   │   └── response/
│   │   │   │       ├── ✅ ApiResponse.java
│   │   │   │       └── ✅ ErrorDetail.java
│   │   │   ├── mapper/                          # DTO mappers (Phase 3+)
│   │   │   ├── security/                        # Security components (Phase 2)
│   │   │   ├── exception/                       # ✅ Exception handling
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── BadRequestException.java
│   │   │   │   ├── UnauthorizedException.java
│   │   │   │   └── DuplicateResourceException.java
│   │   │   └── util/                            # ✅ Utility classes
│   │   │       └── AppConstants.java
│   │   └── resources/
│   │       ├── ✅ application.yml               # Main configuration
│   │       ├── ✅ application-dev.yml           # Development config
│   │       ├── ✅ application-prod.yml          # Production config
│   │       └── db/migration/                    # ✅ Flyway migrations
│   │           ├── V1__create_users_table.sql
│   │           ├── V2__create_topics_table.sql
│   │           ├── V3__create_patterns_table.sql
│   │           ├── V4__create_companies_table.sql
│   │           ├── V5__create_questions_table.sql
│   │           ├── V6__create_solutions_table.sql
│   │           ├── V7__create_question_companies_table.sql
│   │           ├── V8__create_progress_table.sql
│   │           ├── V9__create_refresh_tokens_table.sql
│   │           ├── V10__seed_topics_data.sql
│   │           ├── V11__seed_patterns_data.sql
│   │           └── V12__seed_companies_data.sql
│   └── test/
│       └── java/com/dsaprep/api/               # Test classes (Phase 2+)
├── ✅ build.gradle.kts                          # Gradle build configuration
├── ✅ settings.gradle.kts                       # Gradle settings
├── gradle/                                      # Gradle wrapper files
├── gradlew                                      # Gradle wrapper (Unix)
├── gradlew.bat                                  # Gradle wrapper (Windows)
└── ✅ README.md                                 # This file

✅ = Completed in Phase 1
```

---

## 🗄️ Database Schema

### Entity Relationships

```
User (1) ──────< (∞) Progress (∞) >────── (1) Question
                                               │
                                               ├── (1) Topic
                                               ├── (1) Pattern
                                               ├── (∞) Solutions
                                               └── (∞) Companies (Many-to-Many)

User (1) ────── (1) RefreshToken
```

### Core Tables

#### 1. **users** table
```sql
id (UUID, PK)
email (VARCHAR, UNIQUE)
password (VARCHAR, nullable for OAuth)
name (VARCHAR)
provider (ENUM: LOCAL, GOOGLE, GITHUB)
role (ENUM: USER, ADMIN)
current_streak, longest_streak (INTEGER)
last_activity_date (DATE)
created_at, updated_at (TIMESTAMP)
```

#### 2. **questions** table
```sql
id (BIGSERIAL, PK)
title (VARCHAR)
problem_statement (TEXT)
difficulty (ENUM: EASY, MEDIUM, HARD)
topic_id (FK → topics)
pattern_id (FK → patterns)
concept_explanation (TEXT)
external_link (VARCHAR)
hints (TEXT, JSON array)
is_active (BOOLEAN)
created_at, updated_at (TIMESTAMP)
```

#### 3. **solutions** table
```sql
id (BIGSERIAL, PK)
question_id (FK → questions)
approach_name (VARCHAR)
approach_order (INTEGER)
explanation (TEXT)
code (TEXT)
language (VARCHAR: java, python, cpp, etc.)
time_complexity (VARCHAR)
space_complexity (VARCHAR)
```

#### 4. **user_progress** table
```sql
id (BIGSERIAL, PK)
user_id (FK → users)
question_id (FK → questions)
status (ENUM: NOT_STARTED, IN_PROGRESS, SOLVED, REVISION)
attempt_count (INTEGER)
time_spent_seconds (BIGINT)
first_solved_at, last_attempt_at (TIMESTAMP)
notes (TEXT)
created_at, updated_at (TIMESTAMP)
UNIQUE(user_id, question_id)
```

#### 5. **topics**, **patterns**, **companies** tables
```sql
id (BIGSERIAL, PK)
name (VARCHAR, UNIQUE)
description (TEXT)
display_order (INTEGER)
active (BOOLEAN)
```

### Seed Data Summary

| Table | Count | Examples |
|-------|-------|----------|
| topics | 20 | Arrays, Trees, Graphs, Dynamic Programming, Stacks, Queues |
| patterns | 29 | Two Pointers, Sliding Window, DFS, BFS, Binary Search, Backtracking |
| companies | 45 | Google, Amazon, Meta, Microsoft, Apple, Netflix, Uber |

---

## ⚙️ Configuration

### Application Profiles

The application supports multiple profiles:

- **dev** (default) - Development with debug logging
- **prod** - Production with optimized settings

Activate a profile:
```bash
# Via environment variable
export SPRING_PROFILES_ACTIVE=dev

# Via command line
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### Key Configuration Properties

#### Database (application.yml:6-12)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/dsaprep
    username: postgres
    password: postgres
```

#### JPA/Hibernate (application.yml:14-23)
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Never auto-create schema, use Flyway
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

#### Flyway (application.yml:25-28)
```yaml
spring:
  flyway:
    enabled: true
    baseline-on-migrate: true
```

#### Redis (application.yml:30-34)
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

---

## 🏃 Running the Application

### Option 1: Using Gradle

```bash
# Run with dev profile (default)
./gradlew bootRun

# Run with specific profile
./gradlew bootRun --args='--spring.profiles.active=prod'
```

### Option 2: Using JAR

```bash
# Build JAR
./gradlew build

# Run JAR
java -jar build/libs/AlgoversityDSATracker-1.0.0.jar
```

### Option 3: Using Docker (Phase 6)
```bash
# Will be available in Phase 6
docker-compose up
```

### Verify Application is Running

1. **Check console logs:**
   ```
   Started DsaPrepApplication in X.XXX seconds
   ```

2. **Access health endpoint:**
   ```bash
   curl http://localhost:8080/actuator/health
   # Should return: {"status":"UP"}
   ```

3. **Check database connection:**
   ```bash
   curl http://localhost:8080/actuator/health/db
   # Should return: {"status":"UP"}
   ```

---

## 📚 API Documentation

### Swagger UI (Phase 2+)

Once authentication is implemented, access interactive API documentation:

```
http://localhost:8080/swagger-ui.html
```

### OpenAPI JSON

```
http://localhost:8080/api-docs
```

### Actuator Endpoints

Available now:

- **Health Check**: `GET /actuator/health`
- **Application Info**: `GET /actuator/info`
- **Metrics**: `GET /actuator/metrics`
- **Prometheus**: `GET /actuator/prometheus` (for monitoring)

---

## 🧪 Testing

### Run All Tests

```bash
./gradlew test
```

### Run with Coverage

```bash
./gradlew test jacocoTestReport
# View coverage report: build/reports/jacoco/test/html/index.html
```

### Integration Tests (Phase 2+)

```bash
./gradlew integrationTest
```

---

## 🔧 Development Workflow

### Making Database Changes

1. **Never modify existing migrations** - They should be immutable
2. **Create new migration file:**
   ```bash
   # Create new file: V13__add_column_to_users.sql
   # Example content:
   ALTER TABLE users ADD COLUMN phone_number VARCHAR(20);
   ```
3. **Restart application** - Flyway will auto-apply new migrations

### Adding New Entities

1. Create entity class in `src/main/java/com/dsaprep/api/entity/`
2. Create corresponding migration in `src/main/resources/db/migration/`
3. Create repository interface in `src/main/java/com/dsaprep/api/repository/`

### Development Best Practices

- ✅ Use Lombok to reduce boilerplate
- ✅ Follow REST API naming conventions
- ✅ Write tests for all new features
- ✅ Use DTOs for API requests/responses (never expose entities directly)
- ✅ Validate all inputs using `@Valid` annotations
- ✅ Handle exceptions gracefully with custom exceptions

---

## 🚧 Development Roadmap

### ✅ Phase 1: Foundation (COMPLETED)
- ✅ Project setup and dependencies
- ✅ Database schema with Flyway migrations
- ✅ Entity layer with JPA
- ✅ Exception handling framework
- ✅ Multi-environment configuration

### 🔄 Phase 2: Authentication (NEXT)
- 🔄 JWT token generation and validation
- 🔄 User registration and login
- 🔄 Refresh token mechanism
- 🔄 Password reset flow
- 🔄 OAuth2 integration (Google, GitHub)
- 🔄 Security configuration

### 📋 Phase 3: Core APIs
- RESTful endpoints for Questions
- Topic, Pattern, Company APIs
- Advanced filtering and pagination
- Search functionality
- Solution management

### 📊 Phase 4: Progress Tracking
- Progress update APIs
- Dashboard statistics
- Streak calculation
- Bulk sync for offline support
- Analytics endpoints

### ⚡ Phase 5: Optimization
- Redis caching implementation
- Query optimization with indexes
- Performance tuning
- Rate limiting

### 🐳 Phase 6: Production Readiness
- Docker containerization
- Docker Compose setup
- CI/CD pipeline
- Comprehensive testing (80%+ coverage)
- API documentation
- Deployment guides (AWS, Heroku, etc.)

---

## 🤝 Contributing

### Code Style

- Follow Google Java Style Guide
- Use Lombok annotations appropriately
- Write meaningful commit messages
- Keep methods focused and small

### Pull Request Process

1. Create feature branch from `master`
2. Make changes with tests
3. Ensure all tests pass
4. Update documentation
5. Submit PR with clear description

---

## 📄 License

This project is licensed under the MIT License.

---

## 👥 Authors

- **Pankaj Kumar Makwana** - Initial work

---

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- LeetCode, HackerRank for question inspiration
- Top tech companies for sharing interview patterns

---

## 📞 Support

For questions or issues:
- Create an issue in the repository
- Contact: [your-email@example.com]

---

## 🔗 Useful Links

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Redis Documentation](https://redis.io/documentation)
- [Flyway Documentation](https://flywaydb.org/documentation/)

---

**Last Updated:** December 29, 2025
**Version:** 1.0.0
**Phase:** 1 - Foundation Complete ✅
