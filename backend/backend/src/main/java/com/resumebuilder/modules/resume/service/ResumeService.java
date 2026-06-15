package com.resumebuilder.modules.resume.service;

import com.resumebuilder.common.exception.ResourceNotFoundException;
import com.resumebuilder.modules.auth.model.User;
import com.resumebuilder.modules.auth.repository.UserRepository;
import com.resumebuilder.modules.resume.dto.ResumeRequest;
import com.resumebuilder.modules.resume.dto.ResumeResponse;
import com.resumebuilder.modules.resume.model.Resume;
import com.resumebuilder.modules.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    public List<ResumeResponse> getUserResumes(UUID userId) {
        return resumeRepository.findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    public ResumeResponse getResume(UUID id, UUID userId) {
        Resume resume = findResume(id, userId);
        return toResponse(resume);
    }

    public ResumeResponse createResume(ResumeRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Resume resume = Resume.builder()
                .user(user)
                .title(request.getTitle())
                .templateId(request.getTemplateId() != null ? request.getTemplateId() : "modern")
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .location(request.getLocation())
                .linkedinUrl(request.getLinkedinUrl())
                .websiteUrl(request.getWebsiteUrl())
                .summary(request.getSummary())
                .workExperience(request.getWorkExperience())
                .education(request.getEducation())
                .skills(request.getSkills())
                .certifications(request.getCertifications())
                .status("DRAFT")
                .build();
        resume = resumeRepository.save(resume);
        return toResponse(resume);
    }

    public ResumeResponse updateResume(UUID id, ResumeRequest request, UUID userId) {
        Resume resume = findResume(id, userId);
        if (request.getTitle() != null) resume.setTitle(request.getTitle());
        if (request.getTemplateId() != null) resume.setTemplateId(request.getTemplateId());
        if (request.getFullName() != null) resume.setFullName(request.getFullName());
        if (request.getEmail() != null) resume.setEmail(request.getEmail());
        if (request.getPhone() != null) resume.setPhone(request.getPhone());
        if (request.getLocation() != null) resume.setLocation(request.getLocation());
        if (request.getLinkedinUrl() != null) resume.setLinkedinUrl(request.getLinkedinUrl());
        if (request.getWebsiteUrl() != null) resume.setWebsiteUrl(request.getWebsiteUrl());
        if (request.getSummary() != null) resume.setSummary(request.getSummary());
        if (request.getWorkExperience() != null) resume.setWorkExperience(request.getWorkExperience());
        if (request.getEducation() != null) resume.setEducation(request.getEducation());
        if (request.getSkills() != null) resume.setSkills(request.getSkills());
        if (request.getCertifications() != null) resume.setCertifications(request.getCertifications());
        resume.setUpdatedAt(LocalDateTime.now());
        resume = resumeRepository.save(resume);
        return toResponse(resume);
    }

    public void deleteResume(UUID id, UUID userId) {
        Resume resume = findResume(id, userId);
        resume.setDeletedAt(LocalDateTime.now());
        resumeRepository.save(resume);
    }

    public void updateAtsScore(UUID id, int score) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", id));
        resume.setAtsScore(score);
        resume.setStatus("ATS_OPTIMIZED");
        resumeRepository.save(resume);
    }

    private Resume findResume(UUID id, UUID userId) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", id));
        if (!resume.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Resume does not belong to current user");
        }
        return resume;
    }

    private ResumeResponse toResponse(Resume r) {
        return ResumeResponse.builder()
                .id(r.getId())
                .title(r.getTitle())
                .templateId(r.getTemplateId())
                .status(r.getStatus())
                .fullName(r.getFullName())
                .email(r.getEmail())
                .phone(r.getPhone())
                .location(r.getLocation())
                .linkedinUrl(r.getLinkedinUrl())
                .websiteUrl(r.getWebsiteUrl())
                .summary(r.getSummary())
                .workExperience(r.getWorkExperience())
                .education(r.getEducation())
                .skills(r.getSkills())
                .certifications(r.getCertifications())
                .atsScore(r.getAtsScore())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
