package com.careerconnect.ai.web.controller;

import com.careerconnect.ai.chat.ChatResponse;
import com.careerconnect.ai.service.CareerAssistantService;
import com.careerconnect.ai.web.dto.request.ChatRequestDto;
import com.careerconnect.ai.web.dto.response.ChatResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for the AI career assistant chat endpoint.
 *
 * Important: this controller does NOT catch chat exceptions — they bubble to
 * GlobalExceptionHandler which maps them to 503. This ensures that chat failures
 * do not affect any other endpoint (NFR-05).
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final CareerAssistantService careerAssistantService;

    /**
     * POST /api/chat
     * Ask the AI career assistant a question about eligibility, preparation, or general advice.
     *
     * The LLM response is always advisory — it never determines eligibility or modifies state.
     * If Ollama is unreachable, GlobalExceptionHandler returns 503.
     * All other endpoints remain unaffected.
     */
    @PostMapping
    public ResponseEntity<ChatResponseDto> chat(@Valid @RequestBody ChatRequestDto request) {
        log.info("Chat request received: studentId={}, driveId={}", request.getStudentId(), request.getDriveId());

        ChatResponse response = careerAssistantService.ask(
                request.getStudentId(),
                request.getDriveId(),
                request.getMessage()
        );

        ChatResponseDto dto = ChatResponseDto.builder()
                .answer(response.getAnswer())
                .model(response.getModel())
                .advisory(response.isAdvisory())
                .build();

        log.info("Chat response returned for studentId={}", request.getStudentId());
        return ResponseEntity.ok(dto);
    }
}
