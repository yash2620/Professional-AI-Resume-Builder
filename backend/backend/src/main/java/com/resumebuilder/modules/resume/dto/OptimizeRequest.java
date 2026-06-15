package com.resumebuilder.modules.resume.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OptimizeRequest {
    @NotBlank(message = "Job description is required")
    private String jobDescription;
}
