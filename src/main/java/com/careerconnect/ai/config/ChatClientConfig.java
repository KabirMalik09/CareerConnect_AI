package com.careerconnect.ai.config;

import com.careerconnect.ai.chat.ChatClient;
import com.careerconnect.ai.chat.OllamaChatClient;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Binds the ChatClient interface to the OllamaChatClient implementation.
 * Swapping to a different LLM provider only requires changing this class.
 */
@Configuration
@RequiredArgsConstructor
public class ChatClientConfig {

    private final OllamaConfig ollamaConfig;
    private final RestTemplate ollamaRestTemplate;

    @Bean
    public ChatClient chatClient() {
        return new OllamaChatClient(ollamaConfig, ollamaRestTemplate);
    }
}
