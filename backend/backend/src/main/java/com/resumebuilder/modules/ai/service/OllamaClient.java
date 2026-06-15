package com.resumebuilder.modules.ai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.modules.ai.dto.AiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

public class OllamaClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaClient.class);
    private final String baseUrl;
    private final String model;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public OllamaClient(String baseUrl, String model) {
        this.baseUrl = baseUrl;
        this.model = model;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public String generate(String systemPrompt, String userPrompt) {
        return generate(systemPrompt, userPrompt, false);
    }

    public String generateJson(String systemPrompt, String userPrompt) {
        return generate(systemPrompt, userPrompt, true);
    }

    @SuppressWarnings("unchecked")
    public <T> T generateStructured(String systemPrompt, String userPrompt, Class<T> responseClass) {
        String json = generate(systemPrompt, userPrompt, true);
        try {
            if (responseClass == String.class) return (T) json;
            return objectMapper.readValue(json, responseClass);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response as {}: {}", responseClass.getSimpleName(), json);
            throw new RuntimeException("Failed to parse AI response: " + e.getMessage());
        }
    }

    public <T> T generateStructured(String systemPrompt, String userPrompt, TypeReference<T> typeRef) {
        String json = generate(systemPrompt, userPrompt, true);
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response as {}: {}", typeRef.getType(), json);
            throw new RuntimeException("Failed to parse AI response: " + e.getMessage());
        }
    }

    private String generate(String systemPrompt, String userPrompt, boolean jsonMode) {
        try {
            List<Map<String, String>> messages = List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", userPrompt)
            );

            Map<String, Object> request = new java.util.HashMap<>();
            request.put("model", model);
            request.put("messages", messages);
            request.put("stream", false);
            if (jsonMode) {
                request.put("format", "json");
            }

            String url = baseUrl + "/api/chat";
            log.debug("Sending request to Ollama: model={}, jsonMode={}", model, jsonMode);

            AiResponse response = restTemplate.postForObject(url, request, AiResponse.class);
            if (response == null || response.getMessage() == null) {
                throw new RuntimeException("Empty response from Ollama");
            }

            String content = response.getMessage().getContent().trim();
            if (jsonMode) {
                content = extractJson(content);
            }
            return content;

        } catch (Exception e) {
            log.error("Ollama request failed", e);
            throw new RuntimeException("AI service unavailable: " + e.getMessage());
        }
    }

    private String extractJson(String text) {
        int objStart = text.indexOf('{');
        int objEnd = text.lastIndexOf('}');
        int arrStart = text.indexOf('[');
        int arrEnd = text.lastIndexOf(']');
        
        int start = -1;
        int end = -1;
        
        if (objStart != -1 && arrStart != -1) {
            start = Math.min(objStart, arrStart);
        } else {
            start = Math.max(objStart, arrStart);
        }
        
        if (objEnd != -1 && arrEnd != -1) {
            end = Math.max(objEnd, arrEnd);
        } else {
            end = Math.max(objEnd, arrEnd);
        }
        
        if (start != -1 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
}
