package com.resumebuilder.modules.coverletter.service;

import com.resumebuilder.modules.ai.service.OllamaClient;
import com.resumebuilder.modules.coverletter.dto.CoverLetterRequest;
import com.resumebuilder.modules.coverletter.dto.CoverLetterResponse;
import com.resumebuilder.modules.coverletter.model.CoverLetter;
import com.resumebuilder.modules.coverletter.repository.CoverLetterRepository;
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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CoverLetterService {

    private static final Logger log = LoggerFactory.getLogger(CoverLetterService.class);
    private final CoverLetterRepository coverLetterRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final OllamaClient ollamaClient;

    public CoverLetterResponse generate(CoverLetterRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String resumeText = "";
        if (request.getResumeId() != null) {
            Resume resume = resumeRepository.findById(request.getResumeId()).orElse(null);
            if (resume != null) resumeText = buildResumeText(resume);
        }

        String tone = request.getTone() != null ? request.getTone() : "professional";
        String systemPrompt = String.format("""
            You are an expert cover letter writer. Write a compelling, %s cover letter
            for the given company and job description, incorporating details from the resume.
            Return the full cover letter as plain text.
            """, tone);

        String userPrompt = String.format("""
            Company: %s
            Job Description: %s
            Resume: %s
            Write a complete, ready-to-send cover letter.
            """, request.getCompanyName(), request.getJobDescription(), resumeText);

        try {
            String content = ollamaClient.generate(systemPrompt, userPrompt);

            CoverLetter entity = CoverLetter.builder()
                    .user(user)
                    .resumeId(request.getResumeId())
                    .jobDescription(request.getJobDescription())
                    .companyName(request.getCompanyName())
                    .tone(tone)
                    .content(content)
                    .build();
            entity = coverLetterRepository.save(entity);

            return toResponse(entity);
        } catch (Exception e) {
            log.error("Cover letter generation failed", e);
            throw new RuntimeException("Failed to generate cover letter: " + e.getMessage());
        }
    }

    public CoverLetterResponse update(UUID id, String content, UUID userId) {
        CoverLetter letter = coverLetterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CoverLetter", "id", id));
        if (!letter.getUser().getId().equals(userId))
            throw new IllegalArgumentException("Not authorized");
        letter.setContent(content);
        letter = coverLetterRepository.save(letter);
        return toResponse(letter);
    }

    public List<CoverLetterResponse> getCoverLetters(UUID userId) {
        return coverLetterRepository.findByUserIdOrderByCreatedAtDesc(userId)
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

    private CoverLetterResponse toResponse(CoverLetter c) {
        return CoverLetterResponse.builder()
                .id(c.getId())
                .content(c.getContent())
                .companyName(c.getCompanyName())
                .tone(c.getTone())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
