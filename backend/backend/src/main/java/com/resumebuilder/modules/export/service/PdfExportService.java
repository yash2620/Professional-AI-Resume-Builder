package com.resumebuilder.modules.export.service;

import com.resumebuilder.modules.resume.model.Resume;
import com.resumebuilder.modules.resume.repository.ResumeRepository;
import com.resumebuilder.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PdfExportService {

    private static final Logger log = LoggerFactory.getLogger(PdfExportService.class);
    private final ResumeRepository resumeRepository;
    private final TemplateEngine templateEngine;

    public byte[] exportResumePdf(UUID resumeId, UUID userId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
        if (!resume.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized");
        }

        Context context = new Context();
        context.setVariable("resume", resume);

        String html = templateEngine.process("pdf/template-modern", context);

        try {
            // Try using Flying Saucer for PDF conversion
            org.xhtmlrenderer.pdf.ITextRenderer renderer = new org.xhtmlrenderer.pdf.ITextRenderer();
            renderer.setDocumentFromString(html);
            renderer.layout();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            renderer.createPDF(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("PDF generation failed, falling back to HTML", e);
            return html.getBytes();
        }
    }

    public byte[] exportCoverLetterPdf(String content, UUID userId) {
        Context context = new Context();
        context.setVariable("content", content);

        String html = templateEngine.process("pdf/cover-letter", context);

        try {
            org.xhtmlrenderer.pdf.ITextRenderer renderer = new org.xhtmlrenderer.pdf.ITextRenderer();
            renderer.setDocumentFromString(html);
            renderer.layout();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            renderer.createPDF(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("PDF generation failed", e);
            return html.getBytes();
        }
    }
}
