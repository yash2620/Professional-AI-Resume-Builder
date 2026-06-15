package com.resumebuilder.modules.ats.dto;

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
public class AtsAnalysisResponse {
    private UUID id;
    private Integer atsScore;
    private Integer keywordMatchPercentage;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private List<String> recommendations;
    private LocalDateTime createdAt;
}
