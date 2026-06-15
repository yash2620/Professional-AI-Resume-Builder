package com.resumebuilder.modules.coverletter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;

@Data
public class CoverLetterRequest {
    private UUID resumeId;

    @NotBlank(message = "Job description is required")
    private String jobDescription;

    @NotBlank(message = "Company name is required")
    private String companyName;

    private String tone;
}
