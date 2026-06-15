package com.resumebuilder.modules.ats.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;

@Data
public class AtsAnalysisRequest {
    private UUID resumeId;

    @NotBlank(message = "Job description is required")
    private String jobDescription;
}
