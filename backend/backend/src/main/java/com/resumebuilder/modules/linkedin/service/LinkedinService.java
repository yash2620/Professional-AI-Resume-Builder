package com.resumebuilder.modules.linkedin.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.modules.ai.service.OllamaClient;
import com.resumebuilder.modules.linkedin.dto.LinkedinRequest;
import com.resumebuilder.modules.linkedin.dto.LinkedinResponse;
import com.resumebuilder.modules.linkedin.model.LinkedinOptimization;
import com.resumebuilder.modules.linkedin.repository.LinkedinOptimizationRepository;
import com.resumebuilder.modules.auth.model.User;
import com.resumebuilder.modules.auth.repository.UserRepository;
import com.resumebuilder.modules.resume.model.Resume;
import com.resumebuilder.modules.resume.repository.ResumeRepository;
import com.resumebuilder.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LinkedinService {

    private static final Logger log = LoggerFactory.getLogger(LinkedinService.class);
    private final LinkedinOptimizationRepository optimizationRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final OllamaClient ollamaClient;
    private final ObjectMapper objectMapper;

    public LinkedinResponse optimize(LinkedinRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String resumeText = "";
        if (request.getResumeId() != null) {
            Resume resume = resumeRepository.findById(request.getResumeId()).orElse(null);
            if (resume != null) resumeText = buildResumeText(resume);
        }

        String systemPrompt = """
            You are a LinkedIn optimization expert. Based on the resume and target role,
            generate optimized LinkedIn content. Return VALID JSON only:
            {
                "headline": "3-5 compelling headline options separated by |",
                "about_section": "a compelling about section (max 2000 chars)",
                "recommended_skills": ["skill1", "skill2", ...]
            }
            """;

        String userPrompt = String.format("""
            Target Role: %s
            Resume: %s
            Generate optimized LinkedIn content.
            """, request.getTargetRole(), resumeText);

        try {
            Map<String, Object> parsed = ollamaClient.generateStructured(
                    systemPrompt, userPrompt,
                    new TypeReference<Map<String, Object>>() {}
            );

            List<String> skills = parsed.get("recommended_skills") instanceof List
                    ? (List<String>) parsed.get("recommended_skills")
                    : List.of();

            LinkedinOptimization entity = LinkedinOptimization.builder()
                    .user(user)
                    .headline((String) parsed.getOrDefault("headline", ""))
                    .aboutSection((String) parsed.getOrDefault("about_section", ""))
                    .recommendedSkills(objectMapper.writeValueAsString(skills))
                    .targetRole(request.getTargetRole())
                    .build();
            entity = optimizationRepository.save(entity);

            return toResponse(entity, skills);

        } catch (Exception e) {
            log.error("LinkedIn optimization failed", e);
            throw new RuntimeException("Failed to optimize LinkedIn: " + e.getMessage());
        }
    }

    public List<LinkedinResponse> getOptimizations(UUID userId) {
        return optimizationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    private String buildResumeText(Resume r) {
        StringBuilder sb = new StringBuilder();
        if (r.getFullName() != null) sb.append("Name: ").append(r.getFullName()).append("\n");
        if (r.getSummary() != null) sb.append("Summary: ").append(r.getSummary()).append("\n");
        if (r.getSkills() != null) sb.append("Skills: ").append(r.getSkills()).append("\n");
        if (r.getWorkExperience() != null) sb.append("Experience: ").append(r.getWorkExperience()).append("\n");
        return sb.toString();
    }

    private LinkedinResponse toResponse(LinkedinOptimization o) {
        List<String> skills = List.of();
        try {
            skills = objectMapper.readValue(o.getRecommendedSkills(),
                    new TypeReference<List<String>>() {});
        } catch (Exception ignored) {}
        return toResponse(o, skills);
    }

    private LinkedinResponse toResponse(LinkedinOptimization o, List<String> skills) {
        return LinkedinResponse.builder()
                .id(o.getId())
                .headline(o.getHeadline())
                .aboutSection(o.getAboutSection())
                .recommendedSkills(skills)
                .createdAt(o.getCreatedAt())
                .build();
    }
}
