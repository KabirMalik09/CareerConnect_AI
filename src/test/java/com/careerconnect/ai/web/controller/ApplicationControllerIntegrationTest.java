package com.careerconnect.ai.web.controller;

import com.careerconnect.ai.CareerConnectAiApplication;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ApplicationController using the full Spring context.
 * Tests verify the complete HTTP layer: routing, status codes, error format, state machine.
 *
 * DirtiesContext resets the in-memory store between tests to ensure isolation.
 */
@SpringBootTest(classes = CareerConnectAiApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "ollama.base-url=http://localhost:19999",  // non-existent → Ollama always unavailable in tests
                "ollama.connect-timeout-seconds=1"
        })
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("ApplicationController Integration Tests")
class ApplicationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    // IDs created in tests (shared via instance fields after setup)
    private String studentId;
    private String companyId;
    private String driveId;

    @BeforeEach
    void setUp() throws Exception {
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        // Create company
        String companyJson = objectMapper.writeValueAsString(Map.of(
                "name", "TechCorp Integration Test",
                "sector", "Technology",
                "description", "Integration test company"
        ));
        MvcResult companyResult = mockMvc.perform(post("/api/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(companyJson))
                .andExpect(status().isCreated())
                .andReturn();
        companyId = objectMapper.readTree(companyResult.getResponse().getContentAsString()).get("id").asText();

        // Create student
        String studentJson = objectMapper.writeValueAsString(Map.of(
                "name", "Integration Student",
                "email", "integration@test.com",
                "programme", "B.Tech",
                "graduationYear", 2025,
                "cgpa", 8.5,
                "activeBacklogs", 0,
                "skills", Set.of("Java", "Spring Boot", "SQL")
        ));
        MvcResult studentResult = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(status().isCreated())
                .andReturn();
        studentId = objectMapper.readTree(studentResult.getResponse().getContentAsString()).get("id").asText();

        // Create drive
        Map<String, Object> driveMap = Map.of(
                "companyId", companyId,
                "role", "Backend Engineer",
                "location", "Bengaluru",
                "packageLpa", 12.0,
                "deadline", LocalDateTime.now().plusDays(30).toString(),
                "requiredSkills", Set.of("Java", "Spring Boot"),
                "minCgpa", 7.0,
                "maxActiveBacklogs", 0,
                "allowedProgrammes", Set.of("B.Tech", "M.Tech"),
                "graduationYear", 2025
        );
        MvcResult driveResult = mockMvc.perform(post("/api/drives")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(driveMap)))
                .andExpect(status().isCreated())
                .andReturn();
        driveId = objectMapper.readTree(driveResult.getResponse().getContentAsString()).get("id").asText();
    }

    // ---- T-01, T-02: Student creation ----

    @Test
    @Order(1)
    @DisplayName("T-01: POST /api/students — valid student returns 201")
    void shouldCreateStudentSuccessfully() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Bob Smith",
                                "email", "bob@example.com",
                                "programme", "M.Tech",
                                "graduationYear", 2025,
                                "cgpa", 9.1,
                                "activeBacklogs", 0,
                                "skills", Set.of("Python", "ML")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value("bob@example.com"));
    }

    @Test
    @Order(2)
    @DisplayName("T-02: POST /api/students — duplicate email returns 409")
    void shouldRejectDuplicateEmail() throws Exception {
        // First creation
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Charlie",
                                "email", "charlie@example.com",
                                "programme", "B.Tech",
                                "graduationYear", 2025,
                                "cgpa", 7.0,
                                "activeBacklogs", 0
                        ))))
                .andExpect(status().isCreated());

        // Duplicate
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Charlie Duplicate",
                                "email", "charlie@example.com",
                                "programme", "B.Tech",
                                "graduationYear", 2025,
                                "cgpa", 7.0,
                                "activeBacklogs", 0
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_STUDENT_EMAIL"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @Order(3)
    @DisplayName("T-13: POST /api/students — blank name returns 400 with field error")
    void shouldRejectBlankNameWith400() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "",
                                "email", "valid@example.com",
                                "programme", "B.Tech",
                                "graduationYear", 2025,
                                "cgpa", 7.0,
                                "activeBacklogs", 0
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    // ---- T-03: Drive with unknown company ----

    @Test
    @Order(4)
    @DisplayName("T-03: POST /api/drives — unknown company returns 404")
    void shouldReturn404ForUnknownCompany() throws Exception {
        mockMvc.perform(post("/api/drives")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "companyId", "COMP-DOES-NOT-EXIST",
                                "role", "Engineer",
                                "location", "Mumbai",
                                "packageLpa", 10.0,
                                "deadline", LocalDateTime.now().plusDays(10).toString(),
                                "minCgpa", 7.0,
                                "maxActiveBacklogs", 0
                        ))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ---- T-04, T-05: Eligibility ----

    @Test
    @Order(5)
    @DisplayName("T-04: GET /eligibility — eligible student returns eligible=true")
    void shouldReturnEligibleForQualifyingStudent() throws Exception {
        mockMvc.perform(get("/api/drives/{driveId}/eligibility/{studentId}", driveId, studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.reasons").isArray());
    }

    @Test
    @Order(6)
    @DisplayName("T-05: GET /eligibility — ineligible student returns eligible=false with reasons")
    void shouldReturnIneligibleWithReasons() throws Exception {
        // Create ineligible student
        String ineligibleStudentJson = objectMapper.writeValueAsString(Map.of(
                "name", "Low CGPA",
                "email", "lowcgpa@test.com",
                "programme", "BCA",    // wrong programme
                "graduationYear", 2025,
                "cgpa", 4.0,           // below minimum 7.0
                "activeBacklogs", 3,   // too many backlogs
                "skills", Set.of("Photoshop")
        ));
        MvcResult result = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ineligibleStudentJson))
                .andExpect(status().isCreated())
                .andReturn();
        String ineligibleId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/drives/{driveId}/eligibility/{studentId}", driveId, ineligibleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(false))
                .andExpect(jsonPath("$.reasons").isArray())
                .andExpect(jsonPath("$.reasons", hasSize(greaterThanOrEqualTo(3))));
    }

    // ---- T-06, T-07, T-08: Application submission ----

    @Test
    @Order(7)
    @DisplayName("T-06: POST /drives/{driveId}/applications — eligible application returns 201")
    void shouldSubmitApplicationSuccessfully() throws Exception {
        mockMvc.perform(post("/api/drives/{driveId}/applications", driveId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", studentId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.studentId").value(studentId))
                .andExpect(jsonPath("$.driveId").value(driveId))
                .andExpect(jsonPath("$.statusHistory").isArray());
    }

    @Test
    @Order(8)
    @DisplayName("T-07: POST /drives/{driveId}/applications — duplicate returns 409")
    void shouldReturn409ForDuplicateApplication() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("studentId", studentId));

        mockMvc.perform(post("/api/drives/{driveId}/applications", driveId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/drives/{driveId}/applications", driveId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_APPLICATION"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @Order(9)
    @DisplayName("T-08: POST /drives/{driveId}/applications — ineligible student returns 400")
    void shouldReturn400ForIneligibleStudent() throws Exception {
        // Create ineligible student
        String ineligibleStudentJson = objectMapper.writeValueAsString(Map.of(
                "name", "Ineligible One",
                "email", "ineligible@test.com",
                "programme", "B.Tech",
                "graduationYear", 2025,
                "cgpa", 2.0,  // way below minimum
                "activeBacklogs", 5,
                "skills", Set.of()
        ));
        MvcResult result = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ineligibleStudentJson))
                .andExpect(status().isCreated())
                .andReturn();
        String ineligibleId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/drives/{driveId}/applications", driveId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", ineligibleId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INELIGIBLE_APPLICATION"));
    }

    @Test
    @Order(10)
    @DisplayName("T-12: GET /api/applications/{id} — unknown ID returns 404")
    void shouldReturn404ForUnknownApplication() throws Exception {
        mockMvc.perform(get("/api/applications/APP-DOES-NOT-EXIST"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.path").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    // ---- T-10, T-11: Status transitions ----

    @Test
    @Order(11)
    @DisplayName("T-10: PATCH /status — valid transition SUBMITTED→UNDER_REVIEW returns 200")
    void shouldAllowValidStatusTransition() throws Exception {
        // Submit first
        MvcResult applyResult = mockMvc.perform(post("/api/drives/{driveId}/applications", driveId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", studentId))))
                .andExpect(status().isCreated())
                .andReturn();
        String applicationId = objectMapper.readTree(applyResult.getResponse().getContentAsString()).get("id").asText();

        // Transition
        mockMvc.perform(patch("/api/applications/{id}/status", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "UNDER_REVIEW",
                                "remark", "Screening started"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.statusHistory", hasSize(2)));
    }

    @Test
    @Order(12)
    @DisplayName("T-11: PATCH /status — invalid transition SELECTED→SUBMITTED returns 409")
    void shouldReturn409ForInvalidTransition() throws Exception {
        // Submit and advance to SELECTED
        MvcResult applyResult = mockMvc.perform(post("/api/drives/{driveId}/applications", driveId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", studentId))))
                .andExpect(status().isCreated())
                .andReturn();
        String applicationId = objectMapper.readTree(applyResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(patch("/api/applications/{id}/status", applicationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("status", "UNDER_REVIEW")))).andReturn();
        mockMvc.perform(patch("/api/applications/{id}/status", applicationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("status", "SHORTLISTED")))).andReturn();
        mockMvc.perform(patch("/api/applications/{id}/status", applicationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("status", "SELECTED")))).andReturn();

        // Now try invalid: SELECTED → SUBMITTED
        mockMvc.perform(patch("/api/applications/{id}/status", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "SUBMITTED"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));
    }

    // ---- T-17: NFR-05 — Chat unavailable, other endpoints unaffected ----

    @Test
    @Order(13)
    @DisplayName("T-17: POST /api/chat — Ollama unavailable returns 503; GET /api/drives still works")
    void shouldReturn503WhenOllamaUnavailableAndOtherEndpointsStillWork() throws Exception {
        // Chat returns 503
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentId,
                                "driveId", driveId,
                                "message", "What should I prepare?"
                        ))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value(containsString("CHAT_SERVICE")));

        // Other endpoints still work perfectly
        mockMvc.perform(get("/api/drives/{driveId}", driveId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(driveId));

        mockMvc.perform(get("/api/students/{studentId}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(studentId));
    }
}
