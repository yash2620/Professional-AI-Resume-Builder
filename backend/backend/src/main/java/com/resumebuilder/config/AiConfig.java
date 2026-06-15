package com.resumebuilder.config;

import com.resumebuilder.modules.ai.service.OllamaClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Value("${app.ollama.url}")
    private String ollamaUrl;

    @Value("${app.ollama.model}")
    private String model;

    @Bean
    public OllamaClient ollamaClient() {
        return new OllamaClient(ollamaUrl, model);
    }
}
