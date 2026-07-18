package com.careerconnect.ai.chat;

import com.careerconnect.ai.chat.exception.ChatServiceUnavailableException;
import com.careerconnect.ai.chat.exception.ChatTimeoutException;
import com.careerconnect.ai.config.OllamaConfig;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.net.SocketTimeoutException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Adapter that translates internal ChatRequest/ChatResponse into Ollama's specific HTTP/JSON shape.
 *
 * This is the ONLY class that knows about Ollama. Business services and controllers
 * depend only on the ChatClient interface.
 *
 * Error handling:
 *   - Connection refused / unreachable → ChatServiceUnavailableException
 *   - Socket timeout → ChatTimeoutException
 *   - Other HTTP errors → ChatServiceUnavailableException with context
 */
@Slf4j
public class OllamaChatClient implements ChatClient {

    private final OllamaConfig ollamaConfig;
    private final RestTemplate restTemplate;

    public OllamaChatClient(OllamaConfig ollamaConfig, RestTemplate restTemplate) {
        this.ollamaConfig = ollamaConfig;
        this.restTemplate = restTemplate;
    }

    @Override
    public ChatResponse send(ChatRequest request) {
        String url = ollamaConfig.getBaseUrl() + "/api/chat";

        // Build Ollama-specific request body
        OllamaRequestBody body = new OllamaRequestBody(
                ollamaConfig.getModel(),
                request.getMessages().stream()
                        .map(m -> new OllamaMessage(m.getRole(), m.getContent()))
                        .collect(Collectors.toList()),
                false  // stream=false: single response, not SSE
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<OllamaRequestBody> entity = new HttpEntity<>(body, headers);

        log.debug("Sending chat request to Ollama at {} with model={}", url, ollamaConfig.getModel());

        try {
            ResponseEntity<OllamaResponseBody> response = restTemplate.postForEntity(
                    url, entity, OllamaResponseBody.class
            );

            OllamaResponseBody responseBody = response.getBody();
            if (responseBody == null || responseBody.getMessage() == null) {
                throw new ChatServiceUnavailableException("Ollama returned an empty response.");
            }

            String answer = responseBody.getMessage().getContent();
            log.debug("Received chat response from Ollama (length={})", answer != null ? answer.length() : 0);

            return ChatResponse.builder()
                    .answer(answer)
                    .model(ollamaConfig.getModel())
                    .advisory(true)
                    .build();

        } catch (ResourceAccessException e) {
            Throwable cause = e.getCause();
            if (cause instanceof SocketTimeoutException) {
                log.warn("Ollama chat request timed out after {}s read timeout.", ollamaConfig.getReadTimeoutSeconds());
                throw new ChatTimeoutException(
                        "Ollama did not respond within the timeout of " + ollamaConfig.getReadTimeoutSeconds() + "s.", e);
            }
            log.warn("Ollama is unavailable: {}", e.getMessage());
            throw new ChatServiceUnavailableException(
                    "Unable to connect to Ollama at " + url + ". Is Ollama running?", e);
        } catch (RestClientException e) {
            log.warn("Ollama request failed: {}", e.getMessage());
            throw new ChatServiceUnavailableException(
                    "Chat service request failed: " + e.getMessage(), e);
        }
    }

    // ---- Ollama-specific internal DTOs (never exposed outside this class) ----

    record OllamaRequestBody(
            String model,
            List<OllamaMessage> messages,
            boolean stream
    ) {}

    record OllamaMessage(String role, String content) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class OllamaResponseBody {
        @JsonProperty("message")
        private OllamaMessageResponse message;

        public OllamaMessageResponse getMessage() { return message; }
        public void setMessage(OllamaMessageResponse message) { this.message = message; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class OllamaMessageResponse {
        @JsonProperty("content")
        private String content;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}
