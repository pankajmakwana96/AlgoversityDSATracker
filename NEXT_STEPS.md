# Next Steps for DSA Prep Application

## Current Status
✅ Phase 1: Database Schema - COMPLETE
✅ Phase 2: Authentication (JWT + OAuth2) - COMPLETE
✅ Phase 3: Core Domain APIs - COMPLETE
✅ Login Page: Registration & Login Forms - COMPLETE

---

## 🚨 Critical Issue Discovered

**Problem:** Excel data shows 83% of questions have **multiple topics**, but our schema only supports ONE topic per question.

**Impact:** Data import will lose topic information or require manual selection of primary topic.

**Solution Required:** Change Question-Topic relationship from ManyToOne to ManyToMany.

---

## Phase 4: Schema Update & Data Import

### Task 1: Update Topic Relationship to ManyToMany ⭐ **High Priority**

#### 1.1 Create Flyway Migration
```sql
-- V13__change_topic_to_many_to_many.sql

-- Create junction table
CREATE TABLE question_topics (
    question_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    PRIMARY KEY (question_id, topic_id),
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
);

CREATE INDEX idx_qt_question ON question_topics(question_id);
CREATE INDEX idx_qt_topic ON question_topics(topic_id);

-- Migrate existing data
INSERT INTO question_topics (question_id, topic_id)
SELECT id, topic_id
FROM questions
WHERE topic_id IS NOT NULL;

-- Remove old foreign key column (keep for now for safety)
-- ALTER TABLE questions DROP COLUMN topic_id;
```

#### 1.2 Update Question Entity
```java
// Change from:
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "topic_id")
private Topic topic;

// To:
@ManyToMany(fetch = FetchType.LAZY)
@JoinTable(
    name = "question_topics",
    joinColumns = @JoinColumn(name = "question_id"),
    inverseJoinColumns = @JoinColumn(name = "topic_id"),
    indexes = {
        @Index(name = "idx_qt_question", columnList = "question_id"),
        @Index(name = "idx_qt_topic", columnList = "topic_id")
    }
)
@Builder.Default
private Set<Topic> topics = new HashSet<>();
```

#### 1.3 Update Topic Entity
```java
@ManyToMany(mappedBy = "topics", fetch = FetchType.LAZY)
private Set<Question> questions = new HashSet<>();
```

#### 1.4 Update DTOs
```java
// QuestionResponse.java
- private Long topicId;
- private String topicName;
+ private List<TopicInfo> topics;

@Data
@Builder
public static class TopicInfo implements Serializable {
    private Long id;
    private String name;
}
```

#### 1.5 Update Services & Repositories
- `QuestionService`: Update mapping logic
- `TopicService`: Update question counting (count questions in junction table)
- `QuestionRepository`: Update queries from `topic.id` to join with `question_topics`

---

### Task 2: Excel Data Import Script 🆕

Create a service to import questions from Excel file.

#### 2.1 Add Apache POI Dependency
```kotlin
// build.gradle.kts
implementation("org.apache.poi:poi:5.2.3")
implementation("org.apache.poi:poi-ooxml:5.2.3")
```

#### 2.2 Create ExcelImportService
```java
@Service
public class ExcelImportService {

    public ImportResult importFromExcel(InputStream excelFile) {
        // Read Excel using Apache POI
        // Parse rows
        // Create/find Topics, Patterns, Companies
        // Create Questions with relationships
        // Return statistics
    }
}
```

#### 2.3 Create Admin Endpoint
```java
@PostMapping("/api/v1/admin/import")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<ApiResponse<ImportResult>> importQuestions(
    @RequestParam("file") MultipartFile file) {
    // Import data
}
```

**Excel Mapping:**
| Excel Column | Entity Field | Notes |
|--------------|--------------|-------|
| Question | title | Direct mapping |
| LeetCode Link | externalLink | Direct mapping |
| Tags | pattern | Find/create Pattern |
| Difficulty | difficulty | Map to enum |
| Topics | topics (Set) | Split by comma, find/create each Topic |
| Companies | companies (Set) | Split by comma, find/create each Company |

---

### Task 3: Seed Data from Excel 📥

After schema update:

1. Run migration (V13)
2. Upload Excel file via admin endpoint
3. Import 443 questions
4. Verify data integrity

---

## Phase 5: Email Verification 📧

### Task 1: Email Service Setup

#### 1.1 Add Dependencies
```kotlin
implementation("org.springframework.boot:spring-boot-starter-mail")
```

#### 1.2 Configure SMTP
```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${EMAIL_USERNAME}
    password: ${EMAIL_APP_PASSWORD}
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true
```

#### 1.3 Create EmailService
- Send verification email on registration
- Generate verification token
- Verify email endpoint

### Task 2: Email Templates
- Welcome email with verification link
- Password reset email
- Email verified confirmation

---

## Phase 6: Additional Features 🎯

### 1. **Password Reset Flow**
- Forgot password endpoint
- Reset token generation
- Password update endpoint

### 2. **User Profile Management**
- GET /api/v1/user/profile
- PUT /api/v1/user/profile
- Upload profile picture

### 3. **Admin Panel APIs**
- User management
- Question management (CRUD)
- Analytics dashboard

### 4. **Social Features**
- Share progress on social media
- Public profile pages
- Leaderboard

### 5. **Question Discussion**
- Comments on questions
- Solution sharing
- Upvote/downvote

---

## Phase 7: Frontend Development 🎨

### Technology Options
- **React** + Vite + TypeScript
- **Vue.js** 3 + Composition API
- **Angular** 17+

### Core Pages
1. Landing page
2. Login/Register page (already have backend)
3. Dashboard (progress visualization)
4. Question browser
5. Question detail page
6. Profile page
7. Progress tracking page

### UI Components
- Question cards
- Progress charts (Chart.js/Recharts)
- Difficulty badges
- Topic/Pattern filters
- Company logos

---

## Phase 8: DevOps & Deployment 🚀

### 1. Containerization
```dockerfile
# Dockerfile
FROM eclipse-temurin:17-jdk-alpine
COPY build/libs/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

### 2. Docker Compose Production
- Application container
- PostgreSQL container
- Redis container
- Nginx reverse proxy

### 3. CI/CD Pipeline
- GitHub Actions
- Automated testing
- Docker image build
- Deploy to cloud (AWS/GCP/Azure)

### 4. Monitoring
- Application logs (Logback)
- Metrics (Prometheus + Grafana)
- Error tracking (Sentry)
- Uptime monitoring

---

## Recommended Priority Order

### **Immediate (This Week)**
1. ✅ Fix login page toggle (DONE)
2. 🔄 Update Topic relationship to ManyToMany
3. 🔄 Create Excel import service
4. 🔄 Import 443 questions from Excel

### **Short Term (Next Week)**
5. Email verification setup
6. Password reset flow
7. User profile management
8. Admin panel basics

### **Medium Term (2-3 Weeks)**
9. Frontend development setup
10. Dashboard UI
11. Question browser UI
12. Testing & bug fixes

### **Long Term (1-2 Months)**
13. Social features
14. Discussion forums
15. Production deployment
16. Performance optimization

---

## Estimated Effort

| Phase | Tasks | Estimated Time |
|-------|-------|----------------|
| Phase 4 (Schema + Import) | 3 | 4-6 hours |
| Phase 5 (Email) | 2 | 2-3 hours |
| Phase 6 (Additional Features) | 5 | 8-12 hours |
| Phase 7 (Frontend) | 7 | 20-30 hours |
| Phase 8 (DevOps) | 4 | 6-10 hours |

**Total:** 40-61 hours of development

---

## What to Do Next?

Choose one of these paths:

### **Path A: Data First** (Recommended)
1. Update schema for ManyToMany topics
2. Import Excel data
3. Test APIs with real data
4. Then move to email verification

### **Path B: Features First**
1. Email verification
2. Password reset
3. Admin panel
4. Import data later

### **Path C: Full Stack**
1. Basic frontend setup
2. Dashboard UI connected to APIs
3. Data import
4. Iterate on features

---

**What would you like to work on next?**

I recommend **Path A (Data First)** because:
- ✅ Schema change is critical for data integrity
- ✅ Having real data makes testing more meaningful
- ✅ 443 questions make the app immediately useful
- ✅ Can test Progress APIs with actual questions

Let me know your preference and I'll start implementing!
