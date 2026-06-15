package com.resumebuilder.modules.resume.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResumeRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String templateId;
    private String fullName;
    private String email;
    private String phone;
    private String location;
    private String linkedinUrl;
    private String websiteUrl;
    private String summary;
    private String workExperience;
    private String education;
    private String skills;
    private String certifications;
}
