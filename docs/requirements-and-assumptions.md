# Requirements & Assumptions

## Project Requirements

### Functional Requirements
1. Coordinators can create Companies and publish Placement Drives with eligibility criteria.
2. Students can create and update profiles (name, programme, CGPA, backlogs, skills).
3. Students can check eligibility against any drive — result is deterministic and code-computed.
4. Eligible students can apply to open drives before the deadline.
5. Coordinators can transition applications through a defined status lifecycle.
6. Students can consult the AI assistant for eligibility explanations, prep guidance, and FAQ.

### Non-Functional Requirements
See `application.properties` and service implementations for NFR enforcement:

| ID | Requirement | Implementation |
|---|---|---|
| NFR-01 | Maintainability | Strict package separation, single responsibility |
| NFR-02 | Correctness | Strategy pattern for deterministic eligibility |
| NFR-03 | Validation | `@Valid` + business validation in services |
| NFR-04 | Consistency | `ConcurrentHashMap` + composite index |
| NFR-05 | Availability | Chat failures isolated; placement APIs unaffected |
| NFR-06 | Configurability | All Ollama settings in `application.properties` |
| NFR-07 | Observability | SLF4J throughout, no PII in logs |
| NFR-08 | Performance | Timeout-bounded chat calls |
| NFR-09 | Safety | `advisory: true` always in chat; no write-capable LLM path |

## Assumptions & Design Decisions

### Storage
- In-memory `ConcurrentHashMap` — data resets on restart (documented limitation).
- Deliberate choice: maximizes portability; swappable to JPA without service changes.

### Authentication
- Intentionally excluded per scope. Student/Coordinator distinction not enforced at API level.
- Future: Spring Security + JWT roles (COORDINATOR, STUDENT).

### Eligibility Override
- Design decision: no override flag. If a student is ineligible, the application is rejected cleanly with reasons. Coordinators can adjust drive criteria to loosen requirements.

### IneligibleApplicationException → 400 (not 409)
- `409 Conflict` implies a resource conflict. Ineligible applications fail business validation (the request is correctly formed but the student doesn't qualify) → `400 Bad Request` is more appropriate.

### Ollama Model
- Default: `llama3.2:3b` (fits most laptops). Change via `ollama.model` in `application.properties`.
- `stream=false` used to get a single synchronous response.

### Email Immutability
- Email is the student's unique identifier. UpdateStudentRequest intentionally excludes email to prevent breaking the uniqueness index after creation.

### Drive Status Default
- New drives default to `OPEN` if status not provided in CreateDriveRequest.

### Skill Matching
- Case-insensitive (e.g., "java" matches "Java"). Substring matching not used — exact word match.

### maxActiveBacklogs = -1
- Sentinel value meaning "not enforced". `-1` chosen to avoid ambiguity with `0` (zero backlogs allowed).

### Postman Collection
- Located at `postman/CareerConnectAI.postman_collection.json`.
- Pre-conditions: run seed data from `CommandLineRunner` first, or use the collection's test scripts to chain IDs.
