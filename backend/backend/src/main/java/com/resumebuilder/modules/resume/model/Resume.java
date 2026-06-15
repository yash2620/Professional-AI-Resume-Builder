package com.resumebuilder.modules.resume.model;

import com.resumebuilder.modules.auth.model.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "resumes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    private String templateId;

    @Builder.Default
    private String status = "DRAFT";

    @Column(columnDefinition = "TEXT")
    private String fullName;

    private String email;
    private String phone;
    private String location;
    private String linkedinUrl;
    private String websiteUrl;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String workExperience; // JSON

    @Column(columnDefinition = "TEXT")
    private String education; // JSON

    @Column(columnDefinition = "TEXT")
    private String skills; // JSON

    @Column(columnDefinition = "TEXT")
    private String certifications; // JSON

    private Integer atsScore;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
