package com.careerconnect.ai.chat;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * Model-agnostic chat request. Contains a list of messages (role + content pairs).
 * Services build this; OllamaChatClient translates it to Ollama's JSON shape.
 */
@Getter
@Builder
public class ChatRequest {

    private final String model;
    private final List<Message> messages;

    @Getter
    @Builder
    public static class Message {
        private final String role;   // "system" or "user" or "assistant"
        private final String content;
    }
}
