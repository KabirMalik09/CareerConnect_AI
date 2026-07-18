package com.careerconnect.ai.service;

import com.careerconnect.ai.chat.ChatClient;
import com.careerconnect.ai.chat.ChatRequest;
import com.careerconnect.ai.chat.ChatResponse;
import com.careerconnect.ai.chat.exception.ChatServiceUnavailableException;
import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;
import com.careerconnect.ai.repository.DriveRepository;
import com.careerconnect.ai.repository.StudentRepository;
import com.careerconnect.ai.web.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CareerAssistantService.
 * Verifies:
 * 1. Context is built from real repository data (grounded).
 * 2. ChatServiceUnavailableException bubbles correctly (NFR-05).
 * 3. Write-intent requests are intercepted without hitting the LLM.
 * 4. Advisory flag is always true.
 */
@DisplayName("CareerAssistantService Tests")
@ExtendWith(MockitoExtension.class)
class CareerAssistantServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private DriveRepository driveRepository;
    @Mock
    private EligibilityPolicy eligibilityPolicy;
    @Mock
    private ChatClient chatClient;

    @InjectMocks
    private CareerAssistantService careerAssistantService;

    private Student student;
    private PlacementDrive drive;

    @BeforeEach
    void setUp() {
        student = new Student("STU-001", "Alice", "alice@test.com", "B.Tech", 2025,
                7.5, 0, Set.of("Java", "SQL"));
        drive = PlacementDrive.builder()
                .id("DRV-001")
                .companyId("COMP-001")
                .role("Software Engineer")
                .location("Bengaluru")
                .packageLpa(15.0)
                .deadline(LocalDateTime.now().plusDays(10))
                .requiredSkills(Set.of("Java", "Spring Boot"))
                .minCgpa(7.0)
                .maxActiveBacklogs(0)
                .allowedProgrammes(Set.of("B.Tech"))
                .graduationYear(2025)
                .status(DriveStatus.OPEN)
                .build();
    }

    @Nested
    @DisplayName("Context Grounding")
    class ContextGrounding {

        @Test
        @DisplayName("T-14: Chat request context includes real student and drive data")
        void shouldPassGroundedContextToLLM() {
            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-001")).thenReturn(Optional.of(drive));
            when(eligibilityPolicy.evaluate(student, drive))
                    .thenReturn(EligibilityResult.eligible());

            ChatResponse chatResponse = ChatResponse.builder()
                    .answer("Great news! You are eligible.")
                    .model("llama3.2:3b")
                    .advisory(true)
                    .build();
            when(chatClient.send(any(ChatRequest.class))).thenReturn(chatResponse);

            ArgumentCaptor<ChatRequest> requestCaptor = ArgumentCaptor.forClass(ChatRequest.class);

            ChatResponse result = careerAssistantService.ask("STU-001", "DRV-001", "Am I eligible?");

            verify(chatClient).send(requestCaptor.capture());
            ChatRequest capturedRequest = requestCaptor.getValue();

            // Verify context contains real data from repositories
            String userContent = capturedRequest.getMessages().get(1).getContent();
            assertThat(userContent).contains("Alice");
            assertThat(userContent).contains("B.Tech");
            assertThat(userContent).contains("7.50");
            assertThat(userContent).contains("Software Engineer");
            assertThat(userContent).contains("Eligible: true");

            assertThat(result.isAdvisory()).isTrue();
            assertThat(result.getAnswer()).isEqualTo("Great news! You are eligible.");
        }

        @Test
        @DisplayName("T-15: Eligibility context reflects deterministic result, not LLM guess")
        void shouldEmbedDeterministicEligibilityInContext() {
            EligibilityResult ineligible = EligibilityResult.ineligible(
                    List.of("Missing required skills: [Spring Boot].",
                            "CGPA 6.50 is below the minimum required CGPA of 7.00."));

            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-001")).thenReturn(Optional.of(drive));
            when(eligibilityPolicy.evaluate(student, drive)).thenReturn(ineligible);

            ChatResponse chatResponse = ChatResponse.builder()
                    .answer("You are not eligible because...")
                    .model("llama3.2:3b")
                    .advisory(true)
                    .build();
            when(chatClient.send(any(ChatRequest.class))).thenReturn(chatResponse);

            ArgumentCaptor<ChatRequest> captor = ArgumentCaptor.forClass(ChatRequest.class);

            careerAssistantService.ask("STU-001", "DRV-001", "Why am I not eligible?");

            verify(chatClient).send(captor.capture());
            String userContent = captor.getValue().getMessages().get(1).getContent();

            assertThat(userContent).contains("Eligible: false");
            assertThat(userContent).contains("Spring Boot");
        }

        @Test
        @DisplayName("T-16: Skills gap analysis is included in context for prep guidance")
        void shouldIncludeSkillsGapInContext() {
            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-001")).thenReturn(Optional.of(drive));
            when(eligibilityPolicy.evaluate(any(), any())).thenReturn(EligibilityResult.eligible());
            when(chatClient.send(any())).thenReturn(ChatResponse.builder()
                    .answer("Learn Spring Boot!").model("llama3.2:3b").advisory(true).build());

            ArgumentCaptor<ChatRequest> captor = ArgumentCaptor.forClass(ChatRequest.class);
            careerAssistantService.ask("STU-001", "DRV-001", "What skills should I improve?");

            verify(chatClient).send(captor.capture());
            String userContent = captor.getValue().getMessages().get(1).getContent();

            // Student has Java+SQL, drive requires Java+Spring Boot → Spring Boot missing
            assertThat(userContent).contains("Skills Gap");
            assertThat(userContent).containsIgnoringCase("Spring Boot");
        }
    }

    @Nested
    @DisplayName("Write-Intent Guard")
    class WriteIntentGuard {

        @Test
        @DisplayName("Write-intent message intercepted — LLM not called")
        void shouldInterceptWriteIntentWithoutCallingLLM() {
            ChatResponse response = careerAssistantService.ask(
                    "STU-001", "DRV-001", "Please approve my application");

            assertThat(response.isAdvisory()).isTrue();
            assertThat(response.getAnswer()).containsIgnoringCase("cannot approve");
            verifyNoInteractions(chatClient);
            verifyNoInteractions(studentRepository);
            verifyNoInteractions(driveRepository);
        }

        @Test
        @DisplayName("Reject request detected — LLM not called")
        void shouldInterceptRejectRequest() {
            ChatResponse response = careerAssistantService.ask(
                    "STU-001", "DRV-001", "Can you reject my application?");

            assertThat(response.isAdvisory()).isTrue();
            verifyNoInteractions(chatClient);
        }
    }

    @Nested
    @DisplayName("Error Propagation (NFR-05)")
    class ErrorPropagation {

        @Test
        @DisplayName("T-17: ChatServiceUnavailableException bubbles up correctly")
        void shouldPropagateChatUnavailableException() {
            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-001")).thenReturn(Optional.of(drive));
            when(eligibilityPolicy.evaluate(any(), any())).thenReturn(EligibilityResult.eligible());
            when(chatClient.send(any())).thenThrow(
                    new ChatServiceUnavailableException("Ollama is down"));

            assertThatThrownBy(() ->
                    careerAssistantService.ask("STU-001", "DRV-001", "Help me prepare"))
                    .isInstanceOf(ChatServiceUnavailableException.class)
                    .hasMessageContaining("Ollama is down");
        }

        @Test
        @DisplayName("ResourceNotFoundException thrown when student not found")
        void shouldThrow404WhenStudentNotFound() {
            when(studentRepository.findById("GHOST")).thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    careerAssistantService.ask("GHOST", "DRV-001", "Hello"))
                    .isInstanceOf(ResourceNotFoundException.class);

            verifyNoInteractions(chatClient);
        }
    }
}
