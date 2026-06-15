package com.resumebuilder.modules.interview.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QuestionRequest {
    @NotBlank(message = "Job description is required")
    private String jobDescription;

    @NotBlank(message = "Question type is required")
    private String questionType;

    @Min(value = 1, message = "Count must be at least 1")
    private int count = 5;

    private String difficulty;
}
