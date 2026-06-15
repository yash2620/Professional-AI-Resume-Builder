package com.resumebuilder.modules.export.service;

import com.resumebuilder.common.exception.ResourceNotFoundException;
import com.resumebuilder.modules.resume.model.Resume;
import com.resumebuilder.modules.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocxExportService {

    private static final Logger log = LoggerFactory.getLogger(DocxExportService.class);
    private final ResumeRepository resumeRepository;

    public byte[] exportResumeDocx(UUID resumeId, UUID userId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
        if (!resume.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized");
        }

        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            if (resume.getFullName() != null) {
                XWPFParagraph p = document.createParagraph();
                p.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun r = p.createRun();
                r.setBold(true);
                r.setFontSize(24);
                r.setText(resume.getFullName());
            }

            if (resume.getEmail() != null || resume.getPhone() != null) {
                XWPFParagraph p = document.createParagraph();
                p.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun r = p.createRun();
                r.setFontSize(11);
                String contact = (resume.getEmail() != null ? resume.getEmail() : "") +
                        (resume.getEmail() != null && resume.getPhone() != null ? " | " : "") +
                        (resume.getPhone() != null ? resume.getPhone() : "");
                r.setText(contact);
            }

            addSection(document, "Professional Summary", resume.getSummary());
            addSection(document, "Skills", resume.getSkills());
            addSection(document, "Experience", resume.getWorkExperience());
            addSection(document, "Education", resume.getEducation());
            addSection(document, "Certifications", resume.getCertifications());

            document.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate DOCX", e);
            throw new RuntimeException("Failed to generate DOCX document");
        }
    }

    private void addSection(XWPFDocument document, String title, String content) {
        if (content != null && !content.trim().isEmpty()) {
            XWPFParagraph pTitle = document.createParagraph();
            pTitle.setSpacingBefore(300);
            pTitle.setBorderBottom(Borders.SINGLE);
            XWPFRun rTitle = pTitle.createRun();
            rTitle.setBold(true);
            rTitle.setFontSize(14);
            rTitle.setText(title);

            for (String line : content.split("\n")) {
                XWPFParagraph pContent = document.createParagraph();
                XWPFRun rContent = pContent.createRun();
                rContent.setFontSize(11);
                rContent.setText(line.trim());
            }
        }
    }
}
