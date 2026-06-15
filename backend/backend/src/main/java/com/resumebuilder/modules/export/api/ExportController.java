package com.resumebuilder.modules.export.api;

import com.resumebuilder.modules.coverletter.model.CoverLetter;
import com.resumebuilder.modules.coverletter.repository.CoverLetterRepository;
import com.resumebuilder.modules.export.service.DocxExportService;
import com.resumebuilder.modules.export.service.PdfExportService;
import com.resumebuilder.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/export")
@RequiredArgsConstructor
public class ExportController {

    private final PdfExportService pdfExportService;
    private final DocxExportService docxExportService;
    private final CoverLetterRepository coverLetterRepository;

    @GetMapping("/resume/{id}/pdf")
    public ResponseEntity<byte[]> exportResumePdf(@PathVariable UUID id, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        byte[] data = pdfExportService.exportResumePdf(id, userId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=resume.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }

    @GetMapping("/resume/{id}/docx")
    public ResponseEntity<byte[]> exportResumeDocx(@PathVariable UUID id, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        byte[] data = docxExportService.exportResumeDocx(id, userId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=resume.docx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(data);
    }

    @GetMapping("/cover-letter/{id}/pdf")
    public ResponseEntity<byte[]> exportCoverLetterPdf(@PathVariable UUID id, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        CoverLetter letter = coverLetterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CoverLetter", "id", id));
        if (!letter.getUser().getId().equals(userId)) throw new IllegalArgumentException("Not authorized");
        byte[] data = pdfExportService.exportCoverLetterPdf(letter.getContent(), userId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cover-letter.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }
}
