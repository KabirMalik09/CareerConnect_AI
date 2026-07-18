package com.careerconnect.ai.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * General application configuration.
 * Provides a RestTemplate bean with timeouts derived from OllamaConfig.
 * Only OllamaChatClient should use this RestTemplate for external calls.
 */
@Configuration
@RequiredArgsConstructor
public class AppConfig {

    private final OllamaConfig ollamaConfig;

    @Bean
    public RestTemplate ollamaRestTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(ollamaConfig.getConnectTimeoutSeconds()))
                .setReadTimeout(Duration.ofSeconds(ollamaConfig.getReadTimeoutSeconds()))
                .build();
    }
}
