package com.resumebuilder.modules.linkedin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;

@Data
public class LinkedinRequest {
    private UUID resumeId;

    @NotBlank(message = "Target role is required")
    private String targetRole;
}
