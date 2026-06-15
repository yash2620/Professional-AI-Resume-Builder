package com.resumebuilder.modules.ats.model;

import com.resumebuilder.modules.auth.model.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ats_analyses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AtsAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private UUID resumeId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String jobDescription;

    private Integer atsScore;
    private Integer keywordMatchPercentage;

    @Column(columnDefinition = "TEXT")
    private String matchedKeywords;

    @Column(columnDefinition = "TEXT")
    private String missingKeywords;

    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
