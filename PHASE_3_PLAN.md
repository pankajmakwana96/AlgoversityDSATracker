# Phase 3 Implementation Plan - Core APIs

## Overview

Phase 3 implements the core domain APIs for the DSA Interview Prep application:
- Topics Management
- Patterns Management
- Companies Management
- Questions Management
- Progress Tracking

---

## Phase 3 Scope

### 1. Topic APIs
```
GET    /api/v1/topics              - Get all topics
GET    /api/v1/topics/{id}         - Get topic by ID
GET    /api/v1/topics/{id}/questions - Get questions for a topic
```

### 2. Pattern APIs
```
GET    /api/v1/patterns            - Get all patterns
GET    /api/v1/patterns/{id}       - Get pattern by ID
GET    /api/v1/patterns/{id}/questions - Get questions for a pattern
```

### 3. Company APIs
```
GET    /api/v1/companies           - Get all companies
GET    /api/v1/companies/{id}      - Get company by ID
GET    /api/v1/companies/{id}/questions - Get questions asked by company
```

### 4. Question APIs
```
GET    /api/v1/questions           - Get all questions (with pagination, filtering)
GET    /api/v1/questions/{id}      - Get question by ID
GET    /api/v1/questions/search    - Search questions by title/description
GET    /api/v1/questions/filter    - Filter by difficulty, topic, pattern, company
GET    /api/v1/questions/{id}/similar - Get similar questions
```

### 5. Progress Tracking APIs
```
GET    /api/v1/progress            - Get user's progress summary
GET    /api/v1/progress/dashboard  - Get dashboard statistics
POST   /api/v1/progress            - Create/update progress for a question
GET    /api/v1/progress/question/{id} - Get progress for specific question
PUT    /api/v1/progress/{id}       - Update progress (status, notes, time)
DELETE /api/v1/progress/{id}       - Delete progress entry
GET    /api/v1/progress/streak     - Get current streak information
```

---

## Implementation Order

### Step 1: Topic Management ✅
**Priority:** HIGH
**Complexity:** LOW

**Components to Create:**
1. TopicService.java
2. TopicController.java
3. TopicResponse.java
4. TopicWithStatsResponse.java

**Endpoints:**
- GET /api/v1/topics - List all topics with question counts
- GET /api/v1/topics/{id} - Get single topic with stats
- GET /api/v1/topics/{id}/questions - Get questions for topic (paginated)

---

### Step 2: Pattern Management ✅
**Priority:** HIGH
**Complexity:** LOW

**Components to Create:**
1. PatternService.java
2. PatternController.java
3. PatternResponse.java
4. PatternWithStatsResponse.java

**Endpoints:**
- GET /api/v1/patterns - List all patterns with question counts
- GET /api/v1/patterns/{id} - Get single pattern with stats
- GET /api/v1/patterns/{id}/questions - Get questions for pattern (paginated)

---

### Step 3: Company Management ✅
**Priority:** MEDIUM
**Complexity:** LOW

**Components to Create:**
1. CompanyService.java
2. CompanyController.java
3. CompanyResponse.java
4. CompanyWithStatsResponse.java

**Endpoints:**
- GET /api/v1/companies - List all companies with question counts
- GET /api/v1/companies/{id} - Get single company with stats
- GET /api/v1/companies/{id}/questions - Get questions asked by company (paginated)

---

### Step 4: Question Management ✅
**Priority:** CRITICAL
**Complexity:** MEDIUM-HIGH

**Components to Create:**
1. QuestionService.java
2. QuestionController.java
3. QuestionResponse.java
4. QuestionDetailResponse.java
5. QuestionFilterRequest.java
6. PagedResponse.java (generic pagination wrapper)

**Endpoints:**
- GET /api/v1/questions - List all (paginated, filterable)
- GET /api/v1/questions/{id} - Get single question with details
- GET /api/v1/questions/search?q={query} - Search by title/description
- GET /api/v1/questions/filter - Complex filtering:
  - By difficulty (EASY, MEDIUM, HARD)
  - By topic ID
  - By pattern ID
  - By company ID
  - By premium status
  - By solved status (for authenticated users)
  - Sorting (difficulty, acceptance rate, frequency, title)

**Features:**
- Pagination (page, size, sort)
- Multiple filters combinable
- Include user's progress status (if authenticated)
- Full-text search
- Similar questions recommendation

---

### Step 5: Progress Tracking ✅
**Priority:** CRITICAL
**Complexity:** HIGH

**Components to Create:**
1. ProgressService.java
2. ProgressController.java
3. ProgressRequest.java
4. ProgressResponse.java
5. ProgressDashboardResponse.java
6. StreakResponse.java

**Endpoints:**
- GET /api/v1/progress - Get all user progress
- POST /api/v1/progress - Create/update progress
- GET /api/v1/progress/dashboard - Get statistics:
  - Total questions attempted
  - Solved count by difficulty
  - Topics progress
  - Patterns mastered
  - Current streak
  - Longest streak
  - Recent activity
- GET /api/v1/progress/question/{id} - Get progress for question
- PUT /api/v1/progress/{id} - Update progress
- DELETE /api/v1/progress/{id} - Delete progress
- GET /api/v1/progress/streak - Get streak details

**Features:**
- Track question status (NOT_STARTED, IN_PROGRESS, SOLVED, REVIEWED)
- Track attempt count
- Track time spent
- Add personal notes
- Update streaks automatically
- Dashboard analytics

---

## Database Relationships

### Existing Schema:
```
users ──┐
        │
        ├─→ progress ──→ questions ──┬─→ topics
        │                            │
        └─→ refresh_tokens           ├─→ patterns (via junction table)
                                     │
                                     └─→ companies (via junction table)
```

### Missing Junction Tables:

We need to create junction tables for many-to-many relationships:

#### 1. question_patterns (Questions ↔ Patterns)
```sql
CREATE TABLE question_patterns (
    question_id UUID REFERENCES questions(id) ON DELETE CASCADE,
    pattern_id UUID REFERENCES patterns(id) ON DELETE CASCADE,
    PRIMARY KEY (question_id, pattern_id)
);
```

#### 2. question_companies (Questions ↔ Companies)
```sql
CREATE TABLE question_companies (
    question_id UUID REFERENCES questions(id) ON DELETE CASCADE,
    company_id UUID REFERENCES companies(id) ON DELETE CASCADE,
    frequency DECIMAL(5,2),  -- How often this company asks this question
    PRIMARY KEY (question_id, company_id)
);
```

---

## DTOs to Create

### Response DTOs:

1. **TopicResponse.java**
   ```java
   {
     "id": "uuid",
     "name": "Arrays",
     "description": "...",
     "displayOrder": 1,
     "questionCount": 150  // Calculated
   }
   ```

2. **PatternResponse.java**
   ```java
   {
     "id": "uuid",
     "name": "Two Pointers",
     "description": "...",
     "difficulty": "MEDIUM",
     "questionCount": 45  // Calculated
   }
   ```

3. **CompanyResponse.java**
   ```java
   {
     "id": "uuid",
     "name": "Google",
     "logoUrl": "...",
     "questionCount": 200  // Calculated
   }
   ```

4. **QuestionResponse.java** (List view)
   ```java
   {
     "id": "uuid",
     "title": "Two Sum",
     "difficulty": "EASY",
     "topicName": "Arrays",
     "acceptanceRate": 49.5,
     "frequency": 85.2,
     "isPremium": false,
     "userStatus": "SOLVED"  // null if not authenticated
   }
   ```

5. **QuestionDetailResponse.java** (Detail view)
   ```java
   {
     "id": "uuid",
     "title": "Two Sum",
     "description": "...",
     "difficulty": "EASY",
     "topic": { "id": "...", "name": "Arrays" },
     "patterns": [
       { "id": "...", "name": "Hash Table" },
       { "id": "...", "name": "Array" }
     ],
     "companies": [
       { "id": "...", "name": "Google", "frequency": 85.2 }
     ],
     "leetcodeLink": "...",
     "leetcodeNumber": 1,
     "isPremium": false,
     "acceptanceRate": 49.5,
     "frequency": 85.2,
     "userProgress": {
       "status": "SOLVED",
       "attemptCount": 3,
       "timeSpentSeconds": 1800,
       "notes": "...",
       "lastAttemptedAt": "..."
     }
   }
   ```

6. **ProgressDashboardResponse.java**
   ```java
   {
     "totalAttempted": 150,
     "totalSolved": 120,
     "easyCount": { "attempted": 50, "solved": 45 },
     "mediumCount": { "attempted": 75, "solved": 60 },
     "hardCount": { "attempted": 25, "solved": 15 },
     "currentStreak": 7,
     "longestStreak": 21,
     "topicProgress": [
       {
         "topic": "Arrays",
         "total": 150,
         "solved": 80,
         "percentage": 53.3
       }
     ],
     "recentActivity": [
       {
         "questionId": "...",
         "title": "Two Sum",
         "status": "SOLVED",
         "attemptedAt": "..."
       }
     ]
   }
   ```

7. **PagedResponse.java** (Generic)
   ```java
   {
     "content": [ /* items */ ],
     "page": 0,
     "size": 20,
     "totalElements": 1500,
     "totalPages": 75,
     "first": true,
     "last": false,
     "hasNext": true,
     "hasPrevious": false
   }
   ```

### Request DTOs:

1. **QuestionFilterRequest.java**
   ```java
   {
     "difficulty": "EASY",  // Optional
     "topicId": "uuid",  // Optional
     "patternId": "uuid",  // Optional
     "companyId": "uuid",  // Optional
     "status": "SOLVED",  // Optional (for authenticated users)
     "isPremium": false,  // Optional
     "page": 0,
     "size": 20,
     "sortBy": "difficulty",  // title, difficulty, acceptance, frequency
     "sortDirection": "ASC"  // ASC, DESC
   }
   ```

2. **ProgressRequest.java**
   ```java
   {
     "questionId": "uuid",
     "status": "SOLVED",  // NOT_STARTED, IN_PROGRESS, SOLVED, REVIEWED
     "notes": "Solved using hash map...",
     "timeSpentSeconds": 1800
   }
   ```

---

## Caching Strategy

Use Spring Cache for frequently accessed data:

```java
@Cacheable(value = "topics", unless = "#result == null")
public List<TopicResponse> getAllTopics()

@Cacheable(value = "patterns", unless = "#result == null")
public List<PatternResponse> getAllPatterns()

@Cacheable(value = "companies", unless = "#result == null")
public List<CompanyResponse> getAllCompanies()

@Cacheable(value = "questions:detail", key = "#id")
public QuestionDetailResponse getQuestionById(UUID id)
```

**Cache Eviction:**
- Topics/Patterns/Companies: Rarely change, long TTL (1 hour)
- Questions: Moderate changes, medium TTL (30 minutes)
- Progress: User-specific, short TTL (5 minutes) or no cache

---

## API Features

### 1. Pagination
```
GET /api/v1/questions?page=0&size=20&sort=difficulty,asc
```

### 2. Filtering
```
GET /api/v1/questions/filter?difficulty=EASY&topicId={uuid}&status=SOLVED
```

### 3. Search
```
GET /api/v1/questions/search?q=two+sum
```

### 4. Sorting
```
sort=title,asc
sort=difficulty,desc
sort=acceptanceRate,desc
sort=frequency,desc
```

### 5. Including Relations
```
GET /api/v1/questions/{id}?includeProgress=true
```

---

## Testing Plan

### Unit Tests:
- Service layer logic
- DTO mapping
- Validation

### Integration Tests:
- API endpoints
- Database queries
- Caching behavior

### Manual Testing:
- Postman collection
- Curl commands
- End-to-end flows

---

## Success Criteria

- [  ] All endpoints implemented and working
- [  ] Pagination working correctly
- [  ] Filtering and search functional
- [  ] Progress tracking accurate
- [  ] Dashboard statistics correct
- [  ] Caching implemented
- [  ] Documentation complete
- [  ] All tests passing
- [  ] Performance acceptable (<500ms response time)

---

## Implementation Timeline

**Estimated Time:** 4-6 hours

1. Topics APIs: 30 minutes
2. Patterns APIs: 30 minutes
3. Companies APIs: 30 minutes
4. Questions APIs: 2 hours (most complex)
5. Progress APIs: 2 hours (second most complex)
6. Testing & Documentation: 1 hour

---

## Ready to Start!

Let's begin with **Topic Management APIs** 🚀
