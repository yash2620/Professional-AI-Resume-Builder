package com.resumebuilder.modules.coverletter.dto;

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
public class CoverLetterResponse {
    private UUID id;
    private String content;
    private String companyName;
    private String tone;
    private LocalDateTime createdAt;
}
