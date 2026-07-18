package com.careerconnect.ai.chat;

/**
 * Adapter interface — model-agnostic chat contract.
 * Business logic and controllers depend only on this interface,
 * never on the Ollama-specific adapter.
 */
public interface ChatClient {

    /**
     * Sends a chat request and returns the model's response.
     *
     * @param request the structured chat request
     * @return the chat response
     * @throws com.careerconnect.ai.chat.exception.ChatServiceUnavailableException if the chat service cannot be reached
     * @throws com.careerconnect.ai.chat.exception.ChatTimeoutException            if the chat service times out
     */
    ChatResponse send(ChatRequest request);
}
