package com.resumebuilder.modules.linkedin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkedinResponse {
    private UUID id;
    private String headline;
    private String aboutSection;
    private List<String> recommendedSkills;
    private LocalDateTime createdAt;
}
