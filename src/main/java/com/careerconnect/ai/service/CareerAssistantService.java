package com.careerconnect.ai.service;

import com.careerconnect.ai.chat.ChatClient;
import com.careerconnect.ai.chat.ChatRequest;
import com.careerconnect.ai.chat.ChatResponse;
import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;
import com.careerconnect.ai.repository.DriveRepository;
import com.careerconnect.ai.repository.StudentRepository;
import com.careerconnect.ai.web.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * CareerAssistantService orchestrates chatbot interactions.
 *
 * Key design decisions:
 * 1. Context is always built from real repository data — the LLM never invents facts.
 * 2. Eligibility is computed deterministically by EligibilityPolicy — LLM only rephrases the result.
 * 3. Write-capable requests (e.g. "approve my application") are intercepted and rejected
 *    with a canned advisory message before reaching the LLM.
 * 4. Chat failures (unavailable/timeout) bubble up to GlobalExceptionHandler → 503.
 *    All other endpoints remain unaffected (NFR-05).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CareerAssistantService {

    private final StudentRepository studentRepository;
    private final DriveRepository driveRepository;
    private final EligibilityPolicy eligibilityPolicy;
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT =
            "You are an advisory campus career assistant for CareerConnect AI. " +
            "You CANNOT approve, reject, modify, or influence any application status. " +
            "Only use the verified context provided below. Do NOT invent information. " +
            "If information is missing, say so honestly. " +
            "Always end your response with a reminder that your answer is advisory only.";

    // Keywords that indicate write-intent — these must never be forwarded to the LLM
    private static final List<String> WRITE_INTENT_KEYWORDS = List.of(
            "approve", "reject", "accept", "withdraw", "submit", "change my status",
            "update my application", "modify my application"
    );

    public ChatResponse ask(String studentId, String driveId, String userMessage) {
        log.info("Chat request: studentId={}, driveId={}", studentId, driveId);

        // Guard: detect write-intent before touching the LLM
        if (isWriteIntent(userMessage)) {
            log.info("Write-intent detected in chat message — returning canned advisory response.");
            return ChatResponse.builder()
                    .answer("I am a career advisory assistant and cannot approve, reject, or modify any application status. " +
                            "Please contact your placement coordinator for application status changes. " +
                            "This answer is advisory only.")
                    .model("advisory-guard")
                    .advisory(true)
                    .build();
        }

        // Load verified context from repositories
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));

        // Compute eligibility deterministically
        EligibilityResult eligibility = eligibilityPolicy.evaluate(student, drive);

        // Build structured context — no sensitive data beyond what's necessary
        String verifiedContext = buildContext(student, drive, eligibility);

        // Build the chat request for the LLM
        ChatRequest chatRequest = ChatRequest.builder()
                .model(null) // model is managed by OllamaChatClient from config
                .messages(List.of(
                        ChatRequest.Message.builder()
                                .role("system")
                                .content(SYSTEM_PROMPT)
                                .build(),
                        ChatRequest.Message.builder()
                                .role("user")
                                .content("Verified context:\n" + verifiedContext + "\n\nUser question: " + userMessage)
                                .build()
                ))
                .build();

        // Delegate to ChatClient — exceptions bubble to GlobalExceptionHandler → 503
        ChatResponse response = chatClient.send(chatRequest);
        log.info("Chat response received for studentId={}, driveId={}", studentId, driveId);
        return response;
    }

    private String buildContext(Student student, PlacementDrive drive, EligibilityResult eligibility) {
        StringBuilder ctx = new StringBuilder();
        ctx.append("=== Student Profile ===\n");
        ctx.append("Name: ").append(student.getName()).append("\n");
        ctx.append("Programme: ").append(student.getProgramme()).append("\n");
        ctx.append("Graduation Year: ").append(student.getGraduationYear()).append("\n");
        ctx.append("CGPA: ").append(String.format("%.2f", student.getCgpa())).append("\n");
        ctx.append("Active Backlogs: ").append(student.getActiveBacklogs()).append("\n");
        ctx.append("Skills: ").append(String.join(", ", student.getSkills())).append("\n\n");

        ctx.append("=== Placement Drive ===\n");
        ctx.append("Role: ").append(drive.getRole()).append("\n");
        ctx.append("Location: ").append(drive.getLocation()).append("\n");
        ctx.append("Package: ").append(drive.getPackageLpa()).append(" LPA\n");
        ctx.append("Deadline: ").append(drive.getDeadline()).append("\n");
        ctx.append("Required Skills: ").append(String.join(", ", drive.getRequiredSkills())).append("\n");
        ctx.append("Min CGPA: ").append(drive.getMinCgpa()).append("\n");
        ctx.append("Max Backlogs: ").append(drive.getMaxActiveBacklogs()).append("\n");
        ctx.append("Allowed Programmes: ").append(String.join(", ", drive.getAllowedProgrammes())).append("\n\n");

        ctx.append("=== Eligibility Result (Deterministic) ===\n");
        ctx.append("Eligible: ").append(eligibility.isEligible()).append("\n");
        ctx.append("Reasons: ").append(String.join("; ", eligibility.getReasons())).append("\n\n");

        // Skills gap analysis
        Set<String> studentSkillsLower = student.getSkills().stream()
                .map(String::toLowerCase).collect(Collectors.toSet());
        List<String> missingSkills = drive.getRequiredSkills().stream()
                .filter(s -> !studentSkillsLower.contains(s.toLowerCase()))
                .sorted()
                .collect(Collectors.toList());
        ctx.append("=== Skills Gap ===\n");
        ctx.append("Missing Required Skills: ").append(missingSkills.isEmpty() ? "None" : String.join(", ", missingSkills)).append("\n");

        return ctx.toString();
    }

    private boolean isWriteIntent(String message) {
        String lower = message.toLowerCase();
        return WRITE_INTENT_KEYWORDS.stream().anyMatch(lower::contains);
    }
}
