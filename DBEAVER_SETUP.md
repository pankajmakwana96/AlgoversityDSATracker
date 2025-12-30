# DBeaver Connection Guide - DSA Prep API

## Quick Setup

### Database Connection Details

```
Host: localhost
Port: 5433
Database: dsaprep
Username: postgres
Password: postgres
```

---

## Step-by-Step DBeaver Setup

### 1. Ensure PostgreSQL is Running

```bash
# Check if Docker PostgreSQL container is running
docker ps | grep postgres

# If not running, start it
cd /Users/pankajkumarmakwana/Documents/Latest\ Projects/Algoversity/AlgoversityDSATracker/AlgoversityDSATracker
docker-compose up -d postgres
```

### 2. Open DBeaver

If you don't have DBeaver installed:
- Download from: https://dbeaver.io/download/
- Install and launch the application

### 3. Create New Database Connection

1. **Click:** `Database` → `New Database Connection` (or press `Cmd+N` on Mac / `Ctrl+N` on Windows)

2. **Select Database Type:**
   - Choose `PostgreSQL`
   - Click `Next`

### 4. Configure Connection Settings

#### Main Tab:
```
Server Host:    localhost
Port:           5433          ⚠️ Note: 5433, not default 5432
Database:       dsaprep
Username:       postgres
Password:       postgres
```

**Screenshot reference:**
```
┌─────────────────────────────────────────┐
│ Connection Settings                      │
├─────────────────────────────────────────┤
│ Host:     [localhost            ]       │
│ Port:     [5433                 ]       │
│ Database: [dsaprep              ]       │
│ Username: [postgres             ]       │
│ Password: [••••••••             ]       │
│                                          │
│ [x] Show all databases                   │
│ [ ] Save password                        │
└─────────────────────────────────────────┘
```

#### Connection Settings:
- ✅ Check **"Save password"** (optional, for convenience)
- You can optionally check **"Show all databases"** to see other databases

### 5. Test Connection

1. **Click:** `Test Connection` button at the bottom
2. **Expected Result:**
   ```
   ✅ Connected
   Server Version: PostgreSQL 15.15
   Driver: PostgreSQL JDBC Driver
   ```

3. **If connection fails**, see Troubleshooting section below

### 6. Finish Setup

1. **Click:** `Finish`
2. Your connection will appear in the **Database Navigator** panel (left side)

---

## Exploring Your Database

### 1. Expand Connection Tree

```
dsaprep
  └── Databases
      └── dsaprep
          └── Schemas
              └── public
                  ├── Tables (7 tables)
                  │   ├── users
                  │   ├── refresh_tokens
                  │   ├── topics
                  │   ├── patterns
                  │   ├── companies
                  │   ├── questions
                  │   └── progress
                  ├── Views
                  └── Procedures
```

### 2. View Table Data

**Option 1: Right-click menu**
- Right-click on any table (e.g., `users`)
- Select `View Data` → `View Data`
- Data will open in a new tab

**Option 2: Shortcut**
- Select table
- Press `Ctrl+Alt+Shift+D` (Windows/Linux) or `Cmd+Alt+Shift+D` (Mac)

### 3. View Table Structure

- Right-click on table
- Select `View Table` or just double-click the table
- Shows:
  - Columns (name, type, nullable, default)
  - Constraints (primary keys, foreign keys, unique)
  - Indexes
  - Triggers
  - Permissions

### 4. Run SQL Queries

**Open SQL Editor:**
1. Right-click on `dsaprep` database
2. Select `SQL Editor` → `Open SQL Script`
3. Or press `Ctrl+]` (Windows/Linux) or `Cmd+]` (Mac)

**Example Queries:**

```sql
-- View all users
SELECT * FROM users;

-- View users registered via OAuth2
SELECT id, email, name, provider, email_verified, created_at
FROM users
WHERE provider IN ('GOOGLE', 'GITHUB');

-- View all topics with question counts
SELECT t.name, t.description, COUNT(q.id) as question_count
FROM topics t
LEFT JOIN questions q ON q.topic_id = t.id
GROUP BY t.id, t.name, t.description
ORDER BY t.display_order;

-- View user progress statistics
SELECT
    u.email,
    u.current_streak,
    u.longest_streak,
    COUNT(p.id) as total_questions_attempted,
    SUM(CASE WHEN p.status = 'SOLVED' THEN 1 ELSE 0 END) as solved_count
FROM users u
LEFT JOIN progress p ON p.user_id = u.id
GROUP BY u.id, u.email, u.current_streak, u.longest_streak;

-- View refresh tokens
SELECT
    rt.token,
    rt.expiry_date,
    rt.created_at,
    u.email
FROM refresh_tokens rt
JOIN users u ON rt.user_id = u.id
ORDER BY rt.created_at DESC;
```

**Run Query:**
- Type your query
- Press `Ctrl+Enter` (Windows/Linux) or `Cmd+Enter` (Mac)
- Or click the **Execute** button (▶️)

---

## Useful DBeaver Features

### 1. ER Diagram (Entity Relationship Diagram)

View relationships between tables:
1. Right-click on `public` schema
2. Select `View Diagram`
3. DBeaver will generate an ER diagram showing all tables and foreign key relationships

### 2. Data Export

Export table data to various formats:
1. Right-click on table
2. Select `Export Data`
3. Choose format:
   - CSV
   - JSON
   - SQL INSERT statements
   - XML
   - Excel

### 3. SQL Formatter

Format messy SQL:
1. Write or paste SQL in editor
2. Press `Ctrl+Shift+F` (Windows/Linux) or `Cmd+Shift+F` (Mac)
3. SQL will be automatically formatted

### 4. Query History

View previously executed queries:
1. Open SQL Editor
2. Click `History` icon (🕐)
3. Browse and re-execute old queries

### 5. Database Compare

Compare database schemas:
1. `Database` → `Compare Schemas`
2. Select two databases/schemas to compare
3. View differences

---

## Database Schema Overview

### Tables Created:

#### 1. **users** (7 columns)
```sql
id              UUID PRIMARY KEY
email           VARCHAR(255) UNIQUE NOT NULL
password        VARCHAR(255)         -- NULL for OAuth2 users
name            VARCHAR(255) NOT NULL
provider        VARCHAR(50) DEFAULT 'LOCAL'  -- LOCAL, GOOGLE, GITHUB
provider_id     VARCHAR(255)
avatar_url      VARCHAR(500)
email_verified  BOOLEAN DEFAULT FALSE
role            VARCHAR(50) DEFAULT 'USER'   -- USER, ADMIN
current_streak  INTEGER DEFAULT 0
longest_streak  INTEGER DEFAULT 0
active          BOOLEAN DEFAULT TRUE
created_at      TIMESTAMP
updated_at      TIMESTAMP
```

#### 2. **refresh_tokens** (5 columns)
```sql
id              UUID PRIMARY KEY
token           VARCHAR(255) UNIQUE NOT NULL
user_id         UUID FOREIGN KEY → users(id)
expiry_date     TIMESTAMP NOT NULL
created_at      TIMESTAMP
```

#### 3. **topics** (6 columns)
```sql
id              UUID PRIMARY KEY
name            VARCHAR(100) UNIQUE NOT NULL
description     TEXT
display_order   INTEGER DEFAULT 0
active          BOOLEAN DEFAULT TRUE
created_at      TIMESTAMP
```

#### 4. **patterns** (7 columns)
```sql
id              UUID PRIMARY KEY
name            VARCHAR(100) UNIQUE NOT NULL
description     TEXT
difficulty      VARCHAR(50)
display_order   INTEGER DEFAULT 0
active          BOOLEAN DEFAULT TRUE
created_at      TIMESTAMP
```

#### 5. **companies** (6 columns)
```sql
id              UUID PRIMARY KEY
name            VARCHAR(100) UNIQUE NOT NULL
logo_url        VARCHAR(500)
display_order   INTEGER DEFAULT 0
active          BOOLEAN DEFAULT TRUE
created_at      TIMESTAMP
```

#### 6. **questions** (13 columns)
```sql
id              UUID PRIMARY KEY
title           VARCHAR(255) NOT NULL
description     TEXT NOT NULL
difficulty      VARCHAR(50) NOT NULL  -- EASY, MEDIUM, HARD
topic_id        UUID FOREIGN KEY → topics(id)
leetcode_link   VARCHAR(500)
leetcode_number INTEGER
is_premium      BOOLEAN DEFAULT FALSE
acceptance_rate DECIMAL(5,2)
frequency       DECIMAL(5,2)
is_active       BOOLEAN DEFAULT TRUE
created_at      TIMESTAMP
updated_at      TIMESTAMP
```

#### 7. **progress** (9 columns)
```sql
id                  UUID PRIMARY KEY
user_id             UUID FOREIGN KEY → users(id)
question_id         UUID FOREIGN KEY → questions(id)
status              VARCHAR(50) DEFAULT 'NOT_STARTED'
attempt_count       INTEGER DEFAULT 0
time_spent_seconds  BIGINT DEFAULT 0
last_attempted_at   TIMESTAMP
notes               TEXT
created_at          TIMESTAMP
updated_at          TIMESTAMP
```

### Seed Data Loaded:
```
✅ 20 Topics (Arrays, Strings, Trees, Graphs, etc.)
✅ 29 Patterns (Two Pointers, Sliding Window, BFS, DFS, etc.)
✅ 45 Companies (Google, Amazon, Microsoft, Meta, etc.)
```

---

## Common SQL Queries for Development

### User Management

```sql
-- Create test user
INSERT INTO users (id, email, password, name, email_verified, role, active)
VALUES (
    gen_random_uuid(),
    'test@example.com',
    '$2a$12$...',  -- BCrypt hashed password
    'Test User',
    true,
    'USER',
    true
);

-- Update user email verification
UPDATE users
SET email_verified = true
WHERE email = 'user@example.com';

-- View OAuth2 users
SELECT email, name, provider, provider_id, email_verified
FROM users
WHERE provider != 'LOCAL';

-- Delete test users
DELETE FROM users
WHERE email LIKE 'test%@example.com';
```

### Token Management

```sql
-- View active refresh tokens
SELECT
    u.email,
    rt.token,
    rt.expiry_date,
    rt.expiry_date > NOW() as is_valid
FROM refresh_tokens rt
JOIN users u ON rt.user_id = u.id
ORDER BY rt.created_at DESC;

-- Delete expired tokens
DELETE FROM refresh_tokens
WHERE expiry_date < NOW();

-- Delete all tokens for a user
DELETE FROM refresh_tokens
WHERE user_id = (SELECT id FROM users WHERE email = 'user@example.com');
```

### Data Analysis

```sql
-- User registration statistics
SELECT
    provider,
    COUNT(*) as user_count,
    COUNT(CASE WHEN email_verified THEN 1 END) as verified_count
FROM users
GROUP BY provider;

-- Most popular topics (by questions)
SELECT
    t.name,
    COUNT(q.id) as question_count
FROM topics t
LEFT JOIN questions q ON q.topic_id = t.id
GROUP BY t.id, t.name
ORDER BY question_count DESC;

-- User activity summary
SELECT
    DATE_TRUNC('day', created_at) as date,
    COUNT(*) as registrations
FROM users
GROUP BY date
ORDER BY date DESC;
```

---

## Troubleshooting

### Issue 1: Cannot Connect - "Connection refused"

**Possible Causes:**
1. PostgreSQL container not running
2. Wrong port number

**Solutions:**
```bash
# Check if container is running
docker ps | grep postgres

# If not running, start it
docker-compose up -d postgres

# Verify port mapping (should show 5433->5432)
docker ps --format "table {{.Names}}\t{{.Ports}}" | grep postgres
```

**Verify Port:**
- Default PostgreSQL port: 5432
- **Your project uses: 5433** ⚠️

### Issue 2: "Authentication failed"

**Possible Causes:**
- Wrong username or password
- Password not saved

**Solutions:**
1. Verify credentials in `application.yml`:
   ```bash
   cat src/main/resources/application.yml | grep -A 3 "datasource:"
   ```

2. Default credentials:
   - Username: `postgres`
   - Password: `postgres`

3. Check Docker Compose configuration:
   ```bash
   cat docker-compose.yml | grep -A 5 "postgres:"
   ```

### Issue 3: "Database 'dsaprep' does not exist"

**Cause:** Database not created

**Solution:**
```bash
# Connect to PostgreSQL container
docker exec -it dsaprep-postgres psql -U postgres

# List databases
\l

# If dsaprep doesn't exist, create it
CREATE DATABASE dsaprep;

# Exit psql
\q
```

### Issue 4: DBeaver Can't Find PostgreSQL Driver

**Solution:**
1. When creating connection, DBeaver will prompt to download driver
2. Click **"Download"** button
3. Wait for driver download to complete
4. Try connection again

### Issue 5: "Too many connections"

**Cause:** Connection pool limit reached

**Solution:**
```bash
# Restart PostgreSQL container
docker-compose restart postgres
```

---

## Advanced: Direct psql Access

If you prefer command-line access:

```bash
# Connect to database via Docker
docker exec -it dsaprep-postgres psql -U postgres -d dsaprep

# Or use psql directly (if installed)
psql -h localhost -p 5433 -U postgres -d dsaprep
```

**Useful psql commands:**
```sql
\dt              -- List all tables
\d table_name    -- Describe table structure
\l               -- List all databases
\du              -- List all users/roles
\q               -- Quit psql
```

---

## Security Best Practices

1. **Change Default Password** (Production):
   ```bash
   # In docker-compose.yml
   POSTGRES_PASSWORD: your-secure-password

   # Update application.yml
   password: ${DATABASE_PASSWORD:your-secure-password}
   ```

2. **Limit Network Access**:
   - For production, don't expose PostgreSQL port publicly
   - Use Docker networks for container-to-container communication

3. **Regular Backups**:
   ```bash
   # Backup database
   docker exec dsaprep-postgres pg_dump -U postgres dsaprep > backup.sql

   # Restore database
   docker exec -i dsaprep-postgres psql -U postgres dsaprep < backup.sql
   ```

---

## Quick Reference Card

```
┌─────────────────────────────────────────────────────┐
│ DSA Prep API - Database Connection                  │
├─────────────────────────────────────────────────────┤
│ Host:         localhost                              │
│ Port:         5433                                   │
│ Database:     dsaprep                                │
│ Username:     postgres                               │
│ Password:     postgres                               │
│ JDBC URL:     jdbc:postgresql://localhost:5433/     │
│               dsaprep                                │
└─────────────────────────────────────────────────────┘
```

**Container Name:** `dsaprep-postgres`
**PostgreSQL Version:** 15.15
**Schema:** `public`
**Tables:** 7 (users, refresh_tokens, topics, patterns, companies, questions, progress)

---

## Next Steps

After connecting to DBeaver:
1. ✅ Explore the database schema
2. ✅ View seed data (topics, patterns, companies)
3. ✅ Run test queries
4. ✅ Monitor user registrations and activity
5. ✅ Debug authentication issues by viewing users and tokens

**Happy Querying! 🎉**
