# Checkpoint Log

## Build Checkpoints

| Step | Status | Notes |
|---|---|---|
| 1 | ✅ | `pom.xml`, `CareerConnectAiApplication.java`, `application.properties` created |
| 2 | ✅ | `domain.enums`, `domain.entity`, `domain.value` created |
| 3 | ✅ | Repository interfaces + InMemory implementations (ConcurrentHashMap) |
| 4 | ✅ | Policy Strategy pattern: EligibilityPolicy, CompositeEligibilityPolicy, 5 criteria |
| 5 | ✅ | Service layer: Student/Company/Drive/Eligibility/Application/CareerAssistant |
| 6 | ✅ | Web layer: DTOs, GlobalExceptionHandler, all controllers |
| 7 | ✅ | Chat package: ChatClient, OllamaChatClient adapter, exceptions, config |
| 8 | ✅ | Tests: CompositeEligibilityPolicyTest, ApplicationServiceTest, CareerAssistantServiceTest, ApplicationControllerIntegrationTest |
| 9 | ✅ | Docs: api-contract.md, requirements-and-assumptions.md, sequence diagrams, class diagram |
| 10 | ✅ | Postman collection, README.md |
| 11 | ✅ | Seed data CommandLineRunner in CareerConnectAiApplication |

## Design Decisions Log

| Decision | Choice | Rationale |
|---|---|---|
| Eligibility override flag | Not implemented | Keep rules clean; adjust drive criteria instead |
| IneligibleApplicationException HTTP code | 400 | Business validation failure, not resource conflict |
| Email update | Not allowed | Email is unique key; immutable after creation |
| ConcurrentHashMap | Thread-safe | Prevents race conditions on concurrent applications |
| Composite index (studentId:driveId) | Yes | O(1) duplicate detection without full table scan |
| LLM write-intent guard | Pre-LLM interception | Enforce NFR-09 in code, not documentation |
| Chat exceptions | Bubble to GlobalExceptionHandler | Ensures 503 format matches standard error body |
