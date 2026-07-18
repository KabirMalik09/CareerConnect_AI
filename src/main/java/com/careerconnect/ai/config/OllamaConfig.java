package com.careerconnect.ai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Type-safe binding of all {@code ollama.*} properties from application.properties.
 */
@Component
@ConfigurationProperties(prefix = "ollama")
@Getter
@Setter
public class OllamaConfig {

    /** Base URL of the Ollama server, e.g. http://localhost:11434 */
    private String baseUrl = "http://localhost:11434";

    /** Model to use for chat requests, e.g. llama3.2:3b */
    private String model = "llama3.2:3b";

    /** TCP connect timeout in seconds */
    private int connectTimeoutSeconds = 3;

    /** Socket read timeout in seconds — generous to allow model generation */
    private int readTimeoutSeconds = 60;
}
