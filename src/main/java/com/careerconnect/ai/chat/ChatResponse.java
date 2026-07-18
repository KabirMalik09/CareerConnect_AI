package com.careerconnect.ai.chat;

import lombok.Builder;
import lombok.Getter;

/**
 * Model-agnostic chat response. Services work with this; OllamaChatClient maps from Ollama's JSON.
 */
@Getter
@Builder
public class ChatResponse {

    private final String answer;
    private final String model;
    private final boolean advisory;
}
