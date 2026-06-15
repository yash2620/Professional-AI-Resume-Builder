package com.resumebuilder.modules.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AiResponse {
    private String model;
    private long createdAt;
    private Message message;
    private boolean done;

    @Data
    public static class Message {
        private String role;
        private String content;
    }
}
