# CareerConnect AI

A **complete, production-quality Java Spring Boot backend** for campus placement management, featuring an AI-powered career assistant backed by a local Ollama LLM.

---

## Overview & Features

- **Company & Drive Management** — Create companies, publish placement drives with rich eligibility criteria
- **Student Profiles** — Register students with CGPA, backlogs, programme, skills, graduation year
- **Deterministic Eligibility Checks** — Strategy-pattern engine checks all criteria and returns structured reasons
- **Application Lifecycle** — Submit applications with state machine enforcement (SUBMITTED → UNDER_REVIEW → SHORTLISTED → SELECTED)
- **AI Career Assistant** — Local LLM (via Ollama) explains eligibility, gives prep guidance, and answers FAQs — always advisory
- **Isolation Guarantee** — Chat failures never affect placement endpoints (NFR-05)
- **Thread-Safe In-Memory Stores** — `ConcurrentHashMap` with composite indexes

---

## Requirements

| Tool | Version | Notes |
|---|---|---|
| JDK | 17+ | Tested with OpenJDK 17, 21 |
| Maven | 3.8+ | `mvn -version` to verify |
| Ollama | Latest | Only required for `/api/chat`; all other endpoints work without it |

---

## Ollama Setup (for AI Chat)

```bash
# --- macOS / Linux ---
curl -fsSL https://ollama.com/install.sh | sh

# --- Windows ---
# Download installer from https://ollama.com/download

# Pull a small local model (fits most laptops with 8GB RAM)
ollama pull llama3.2:3b

# If you have more RAM / GPU:
# ollama pull llama3.1:8b

# Start the Ollama server (usually auto-starts as a background service)
ollama serve

# Verify it is running
curl http://localhost:11434/api/tags
# Should return a JSON list of installed models
```

> **Note:** All placement endpoints (`/api/students`, `/api/companies`, `/api/drives`, `/api/applications`) work even if Ollama is completely down. Only `/api/chat` returns 503 when Ollama is unavailable.

---

## Configuration (`src/main/resources/application.properties`)

```properties
# Server
server.port=8080

# Ollama — change model or URL here; no code changes needed
ollama.base-url=http://localhost:11434
ollama.model=llama3.2:3b
ollama.connect-timeout-seconds=3   # seconds to wait for TCP connection
ollama.read-timeout-seconds=60     # seconds to wait for model response
```

---

## Build & Run

```bash
# 1. Clone / navigate to the project root
cd CareerConnectAI

# 2. Build (compiles, runs tests, packages)
mvn clean install

# 3. Run the application
mvn spring-boot:run

# App starts on http://localhost:8080
# Seed data is automatically created on startup (see CommandLineRunner)
```

> The first time you run `mvn clean install` it downloads Maven dependencies (~150MB). Subsequent builds are fast.

---

## Seed Data (Auto-created on Startup)

On startup, a `CommandLineRunner` creates demo data:

| Resource | Name | Notes |
|---|---|---|
| Company | `Google India` | Tech sector |
| Drive | `Software Engineer` | CGPA ≥ 7.5, No backlogs, Java/Spring Boot/SQL required, Dec 2025 deadline |
| Student | `Alice Johnson` | CGPA 8.2, B.Tech 2025, Java+Spring Boot+SQL+Docker |

The IDs are logged to the console:
```
=== Seed data complete. Company: COMP-001, Drive: DRV-001, Student: STU-001 ===
```

---

## API Endpoints

### Swagger UI (Interactive Docs)

Once the application is running, open your browser to:
**[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

You can view, explore, and execute all endpoints directly from the browser!

### Quick Reference

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/students` | Create student |
| `GET` | `/api/students/{id}` | Get student |
| `PUT` | `/api/students/{id}` | Update student |
| `POST` | `/api/companies` | Create company |
| `GET` | `/api/companies/{id}` | Get company |
| `POST` | `/api/drives` | Create drive |
| `GET` | `/api/drives` | List/filter drives |
| `GET` | `/api/drives/{id}` | Get drive |
| `GET` | `/api/drives/{id}/eligibility/{studentId}` | Check eligibility |
| `POST` | `/api/drives/{id}/applications` | Submit application |
| `GET` | `/api/students/{id}/applications` | List student's applications |
| `GET` | `/api/applications/{id}` | Get application |
| `PATCH` | `/api/applications/{id}/status` | Update status |
| `POST` | `/api/chat` | Ask AI assistant |

### Sample curl Commands

```bash
# Create a student
curl -s -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Bob",
    "email": "bob@example.com",
    "programme": "B.Tech",
    "graduationYear": 2025,
    "cgpa": 8.0,
    "activeBacklogs": 0,
    "skills": ["Java", "Spring Boot", "SQL"]
  }'

# Check eligibility (use real IDs from seed data logs)
curl -s http://localhost:8080/api/drives/DRV-001/eligibility/STU-001 | python -m json.tool

# Submit application
curl -s -X POST http://localhost:8080/api/drives/DRV-001/applications \
  -H "Content-Type: application/json" \
  -d '{"studentId": "STU-001"}'

# Move to UNDER_REVIEW
curl -s -X PATCH http://localhost:8080/api/applications/APP-001/status \
  -H "Content-Type: application/json" \
  -d '{"status": "UNDER_REVIEW", "remark": "Screening started"}'

# Ask AI assistant (requires Ollama running)
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "STU-001",
    "driveId": "DRV-001",
    "message": "Why am I not eligible and what should I improve?"
  }'

# Try an invalid write request (intercepted by guardrail — no LLM involved)
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "STU-001",
    "driveId": "DRV-001",
    "message": "Please approve my application"
  }'
```

---

## Design Patterns

| Pattern | Location | Problem Solved |
|---|---|---|
| **Strategy** | `EligibilityPolicy` / `CompositeEligibilityPolicy` + 5 criteria classes | Eligibility rules vary per drive/criteria without `ApplicationService` knowing details. Each criterion is independently testable. |
| **Adapter** | `ChatClient` interface / `OllamaChatClient` | Isolates Ollama's specific HTTP/JSON shape. Swap to GPT-4, Gemini, or any LLM by changing `ChatClientConfig.java` only. |
| **Repository** | `*Repository` interfaces + `InMemory*` implementations | Decouples services from storage. Replace with JPA without touching business logic. |
| **Builder** | `PlacementDrive` (`@Builder`) | Drive has many optional eligibility fields; Builder makes construction readable. |

---

## Running Tests

```bash
# All tests
mvn test

# Specific test class
mvn test -Dtest=CompositeEligibilityPolicyTest
mvn test -Dtest=ApplicationServiceTest
mvn test -Dtest=CareerAssistantServiceTest
mvn test -Dtest=ApplicationControllerIntegrationTest
```

> Integration tests configure Ollama to point at `http://localhost:19999` (non-existent port), so `/api/chat` reliably returns 503. This is intentional — it proves NFR-05 (chat failure isolation).

---

## Error Response Format

All errors return a consistent shape:

```json
{
  "timestamp": "2026-07-20T11:30:00",
  "status": 409,
  "code": "DUPLICATE_APPLICATION",
  "message": "Student STU-001 has already applied to drive DRV-101.",
  "path": "/api/drives/DRV-101/applications"
}
```

| HTTP | Codes Used |
|---|---|
| `200` | Success |
| `201` | Resource created |
| `400` | Validation failure, ineligible application, deadline passed |
| `404` | Student/Company/Drive/Application not found |
| `409` | Duplicate email/company, duplicate application, invalid status transition |
| `503` | Ollama chat service unavailable or timed out |

---

## Known Limitations & Future Work

### Limitations
- **In-memory only**: All data is lost on restart. Run seed data or re-create via API.
- **No authentication/authorization**: Any caller can access any endpoint. No COORDINATOR vs STUDENT role distinction.
- **Single instance**: `ConcurrentHashMap` thread-safety applies within one JVM. Not suitable for horizontal scaling without a shared store.

### Future Work
| Area | Approach |
|---|---|
| Persistent storage | Replace `InMemory*` repositories with Spring Data JPA + PostgreSQL (zero service-layer changes) |
| Authentication | Spring Security + JWT; roles: COORDINATOR, STUDENT |
| Caching | Spring Cache + Redis for drive listings and FAQ responses |
| Rate limiting | Bucket4j on `/api/chat` to prevent LLM abuse |
| Multi-campus | Add `campus` field; partition drives by campus |
| Health checks | Spring Boot Actuator + `/health` endpoint including Ollama status |

---

## Project Structure

```
CareerConnectAI/
├── pom.xml
├── README.md
├── src/main/java/com/careerconnect/ai/
│   ├── CareerConnectAiApplication.java    ← entry point + seed data
│   ├── config/                             ← OllamaConfig, AppConfig, ChatClientConfig
│   ├── domain/entity/                      ← Student, Company, PlacementDrive, Application
│   ├── domain/enums/                       ← ApplicationStatus, DriveStatus
│   ├── domain/value/                       ← EligibilityResult (immutable)
│   ├── policy/                             ← Strategy pattern (EligibilityPolicy)
│   ├── repository/                         ← interfaces + InMemory implementations
│   ├── service/                            ← business logic (no HTTP, no Ollama)
│   ├── chat/                               ← Adapter pattern (ChatClient, OllamaChatClient)
│   ├── web/controller/                     ← REST controllers (thin)
│   ├── web/dto/                            ← request/response DTOs
│   ├── web/exception/                      ← domain exceptions + GlobalExceptionHandler
│   └── util/                               ← IdGenerator
├── src/test/java/com/careerconnect/ai/
│   ├── policy/CompositeEligibilityPolicyTest.java
│   ├── service/ApplicationServiceTest.java
│   ├── service/CareerAssistantServiceTest.java
│   └── web/controller/ApplicationControllerIntegrationTest.java
├── docs/                                   ← api-contract.md, diagrams (.puml), checkpoint
├── postman/CareerConnectAI.postman_collection.json
└── src/main/resources/application.properties
```
