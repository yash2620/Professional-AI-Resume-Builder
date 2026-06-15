package com.resumebuilder.modules.ats.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.modules.ai.service.OllamaClient;
import com.resumebuilder.modules.ats.dto.AtsAnalysisRequest;
import com.resumebuilder.modules.ats.dto.AtsAnalysisResponse;
import com.resumebuilder.modules.ats.model.AtsAnalysis;
import com.resumebuilder.modules.ats.repository.AtsAnalysisRepository;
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

@SuppressWarnings("unchecked")

@Service
@RequiredArgsConstructor
public class AtsAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AtsAnalysisService.class);
    private final AtsAnalysisRepository analysisRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final OllamaClient ollamaClient;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_PROMPT = """
        You are an expert ATS (Applicant Tracking System) analyst. 
        Analyze the resume against the job description and return VALID JSON only (no markdown, no code blocks):
        {
            "ats_score": <number 0-100>,
            "keyword_match_percentage": <number 0-100>,
            "matched_keywords": [<string>],
            "missing_keywords": [<string>],
            "recommendations": [<string>]
        }
        """;

    public AtsAnalysisResponse analyze(AtsAnalysisRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String resumeText = "";
        if (request.getResumeId() != null) {
            Resume resume = resumeRepository.findById(request.getResumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", request.getResumeId()));
            resumeText = buildResumeText(resume);
        }

        String userPrompt = "Job Description:\n" + request.getJobDescription() +
                "\n\nResume:\n" + (resumeText.isEmpty() ? "No resume provided" : resumeText);

        try {
            Map<String, Object> parsed = ollamaClient.generateStructured(
                    SYSTEM_PROMPT, userPrompt,
                    new TypeReference<Map<String, Object>>() {}
            );

            AtsAnalysis analysis = AtsAnalysis.builder()
                    .user(user)
                    .resumeId(request.getResumeId())
                    .jobDescription(request.getJobDescription())
                    .atsScore(((Number) parsed.getOrDefault("ats_score", 0)).intValue())
                    .keywordMatchPercentage(((Number) parsed.getOrDefault("keyword_match_percentage", 0)).intValue())
                    .matchedKeywords(serializeList(parsed.get("matched_keywords")))
                    .missingKeywords(serializeList(parsed.get("missing_keywords")))
                    .recommendations(serializeList(parsed.get("recommendations")))
                    .build();

            analysis = analysisRepository.save(analysis);

            if (request.getResumeId() != null) {
                Resume resume = resumeRepository.findById(request.getResumeId()).orElse(null);
                if (resume != null) {
                    resume.setAtsScore(analysis.getAtsScore());
                    resume.setStatus("ATS_OPTIMIZED");
                    resumeRepository.save(resume);
                }
            }

            return toResponse(analysis, parsed);

        } catch (Exception e) {
            log.error("ATS analysis failed", e);
            return AtsAnalysisResponse.builder()
                    .atsScore(0)
                    .keywordMatchPercentage(0)
                    .matchedKeywords(List.of())
                    .missingKeywords(List.of("AI service unavailable: " + e.getMessage()))
                    .recommendations(List.of("Ensure Ollama is running (docker-compose up ollama)"))
                    .build();
        }
    }

    public List<AtsAnalysisResponse> getAnalyses(UUID userId) {
        return analysisRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @SuppressWarnings("unchecked")
    private AtsAnalysisResponse toResponse(AtsAnalysis a) {
        List<String> matched = deserializeList(a.getMatchedKeywords());
        List<String> missing = deserializeList(a.getMissingKeywords());
        List<String> recs = deserializeList(a.getRecommendations());
        return AtsAnalysisResponse.builder()
                .id(a.getId())
                .atsScore(a.getAtsScore())
                .keywordMatchPercentage(a.getKeywordMatchPercentage())
                .matchedKeywords(matched)
                .missingKeywords(missing)
                .recommendations(recs)
                .createdAt(a.getCreatedAt())
                .build();
    }

    private AtsAnalysisResponse toResponse(AtsAnalysis a, Map<String, Object> parsed) {
        return AtsAnalysisResponse.builder()
                .id(a.getId())
                .atsScore(a.getAtsScore())
                .keywordMatchPercentage(a.getKeywordMatchPercentage())
                .matchedKeywords(toList(parsed.get("matched_keywords")))
                .missingKeywords(toList(parsed.get("missing_keywords")))
                .recommendations(toList(parsed.get("recommendations")))
                .createdAt(a.getCreatedAt())
                .build();
    }

    private String buildResumeText(Resume r) {
        StringBuilder sb = new StringBuilder();
        if (r.getFullName() != null) sb.append("Name: ").append(r.getFullName()).append("\n");
        if (r.getSummary() != null) sb.append("Summary: ").append(r.getSummary()).append("\n");
        if (r.getSkills() != null) sb.append("Skills: ").append(r.getSkills()).append("\n");
        if (r.getWorkExperience() != null) sb.append("Experience: ").append(r.getWorkExperience()).append("\n");
        if (r.getEducation() != null) sb.append("Education: ").append(r.getEducation()).append("\n");
        if (r.getCertifications() != null) sb.append("Certifications: ").append(r.getCertifications()).append("\n");
        return sb.toString();
    }

    private String serializeList(Object obj) {
        try { return objectMapper.writeValueAsString(obj); }
        catch (Exception e) { return "[]"; }
    }

    private List<String> deserializeList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try { return objectMapper.readValue(json, new TypeReference<List<String>>() {}); }
        catch (Exception e) { return List.of(); }
    }

    @SuppressWarnings("unchecked")
    private List<String> toList(Object obj) {
        if (obj instanceof List) return (List<String>) obj;
        return List.of();
    }
}
