package com.careerconnect.ai.chat.exception;

/**
 * Thrown when the Ollama chat service times out.
 * Maps to HTTP 503.
 */
public class ChatTimeoutException extends RuntimeException {

    public ChatTimeoutException(String message) {
        super(message);
    }

    public ChatTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
