package com.resumebuilder.modules.resume.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeResponse {
    private UUID id;
    private String title;
    private String templateId;
    private String status;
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
    private Integer atsScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
