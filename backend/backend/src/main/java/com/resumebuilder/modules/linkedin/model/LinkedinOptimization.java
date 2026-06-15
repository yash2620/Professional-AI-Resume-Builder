package com.resumebuilder.modules.linkedin.model;

import com.resumebuilder.modules.auth.model.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "linkedin_optimizations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkedinOptimization {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT")
    private String headline;

    @Column(columnDefinition = "TEXT")
    private String aboutSection;

    @Column(columnDefinition = "TEXT")
    private String recommendedSkills;

    @Column(columnDefinition = "TEXT")
    private String targetRole;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
