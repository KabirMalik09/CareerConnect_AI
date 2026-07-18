package com.careerconnect.ai.chat.exception;

/**
 * Thrown when the Ollama chat service is unreachable (connection refused, network error).
 * Maps to HTTP 503.
 */
public class ChatServiceUnavailableException extends RuntimeException {

    public ChatServiceUnavailableException(String message) {
        super(message);
    }

    public ChatServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
