# CareerConnect AI — API Contract & Architecture

## API Endpoints

### Students

#### POST /api/students
**Purpose:** Create a new student profile.

**Request:**
```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "programme": "B.Tech",
  "graduationYear": 2025,
  "cgpa": 8.2,
  "activeBacklogs": 0,
  "skills": ["Java", "Spring Boot", "SQL"]
}
```
**Response (201):**
```json
{
  "id": "STU-001",
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "programme": "B.Tech",
  "graduationYear": 2025,
  "cgpa": 8.2,
  "activeBacklogs": 0,
  "skills": ["Java", "Spring Boot", "SQL"]
}
```
**Errors:** `400` (validation), `409` (duplicate email)

---

### Companies

#### POST /api/companies
**Request:**
```json
{
  "name": "Google India",
  "sector": "Technology",
  "description": "Global technology leader."
}
```
**Response (201):** `{ "id": "COMP-001", "name": "Google India", "sector": "Technology", "description": "..." }`

**Errors:** `400`, `409`

---

### Placement Drives

#### POST /api/drives
**Request:**
```json
{
  "companyId": "COMP-001",
  "role": "Software Engineer",
  "location": "Bengaluru",
  "packageLpa": 18.0,
  "deadline": "2026-09-01T23:59:59",
  "requiredSkills": ["Java", "Spring Boot", "SQL"],
  "minCgpa": 7.5,
  "maxActiveBacklogs": 0,
  "allowedProgrammes": ["B.Tech", "M.Tech"],
  "graduationYear": 2025,
  "status": "OPEN"
}
```
**Response (201):** Full drive object with `deadlinePassed` computed field.

**Errors:** `400`, `404` (company not found)

#### GET /api/drives?companyId=&role=&status=OPEN&location=
**Response (200):** Array of drive objects (filtered).

#### GET /api/drives/{driveId}/eligibility/{studentId}
**Response (200):**
```json
{
  "studentId": "STU-001",
  "driveId": "DRV-001",
  "eligible": false,
  "reasons": [
    "CGPA 6.50 is below the minimum required CGPA of 7.50.",
    "Missing required skills: [Spring Boot]."
  ]
}
```

---

### Applications

#### POST /api/drives/{driveId}/applications
**Request:** `{ "studentId": "STU-001" }`

**Response (201):**
```json
{
  "id": "APP-001",
  "studentId": "STU-001",
  "driveId": "DRV-001",
  "status": "SUBMITTED",
  "submittedAt": "2026-07-16T14:00:00",
  "statusHistory": [
    { "status": "SUBMITTED", "timestamp": "2026-07-16T14:00:00", "remark": "Application submitted." }
  ]
}
```
**Errors:** `400` (ineligible, deadline passed), `404` (student/drive not found), `409` (duplicate)

#### PATCH /api/applications/{applicationId}/status
**Request:** `{ "status": "UNDER_REVIEW", "remark": "Screening started" }`

**State Machine:**
```
SUBMITTED → UNDER_REVIEW → SHORTLISTED → SELECTED
SUBMITTED, UNDER_REVIEW → REJECTED
SUBMITTED, UNDER_REVIEW → WITHDRAWN
```
**Errors:** `409` (invalid transition)

---

### Chat Assistant

#### POST /api/chat
**Request:**
```json
{
  "studentId": "STU-001",
  "driveId": "DRV-001",
  "message": "Why am I not eligible and what should I improve?"
}
```
**Response (200):**
```json
{
  "answer": "You currently do not meet the CGPA requirement...",
  "model": "llama3.2:3b",
  "advisory": true
}
```
**Errors:** `400` (validation), `404` (student/drive not found), `503` (Ollama unavailable)

---

## Standard Error Response Format

All errors return:
```json
{
  "timestamp": "2026-07-20T11:30:00",
  "status": 409,
  "code": "DUPLICATE_APPLICATION",
  "message": "Student STU-001 has already applied to drive DRV-101.",
  "path": "/api/drives/DRV-101/applications"
}
```

---

## High-Level Architecture (HLD)

### Component Overview

```
Client (curl / Postman)
        │
        ▼
┌─────────────────────────┐
│   Spring Boot App        │  port 8080
│  ┌──────────────────┐   │
│  │  REST Controllers │   │
│  └────────┬─────────┘   │
│           │              │
│  ┌────────▼─────────┐   │
│  │    Services       │   │
│  │ (Orchestration)   │   │
│  └──┬─────┬──────┬──┘   │
│     │     │      │       │
│  Policy  Repo  ChatClient│
│  (Strategy)(Repo) (Adapter)
│                   │      │
└───────────────────┼──────┘
                    │
                    ▼
           Ollama (localhost:11434)
           llama3.2:3b model
```

### Scalability Notes

- **Read-heavy endpoints** (drive listing, eligibility): Stateless, horizontally scalable.
- **Write endpoints** (application submission): Consistency-sensitive. `ConcurrentHashMap` + composite index prevents race-condition duplicates in single-instance mode. In production, use DB transactions.
- **Chat**: Isolated failure domain. `ChatServiceUnavailableException` → 503, never propagates to placement APIs (NFR-05).

### Caching Strategy (Future)

| Endpoint | Cache TTL | Invalidation |
|---|---|---|
| `GET /api/drives` | 30s | On drive creation |
| `GET /api/companies/{id}` | 5min | Never (immutable) |
| Chat FAQ responses | 60s | None needed (advisory) |

### Database Recommendation

**Production:** PostgreSQL with JPA/Hibernate.
- Applications/eligibility require transactional integrity (ACID).
- Swap in-memory repositories without touching services or controllers (Repository pattern pays off here).

### CAP Trade-offs

| Operation | Priority | Reason |
|---|---|---|
| Application submission | Consistency (CP) | No duplicate applications allowed |
| Status transitions | Consistency (CP) | State machine integrity |
| Chat FAQ | Availability (AP) | Staleness tolerable; advisory only |
| Drive listing | Availability (AP) | Read-heavy, stale data acceptable |

### Partitioning (Future)

Partition key candidate: `graduationYear` or `campus`. Watch for hot-partition risk on popular drives. Consider read replicas for drive listing.
