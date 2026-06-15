package com.resumebuilder.modules.coverletter.api;

import com.resumebuilder.common.dto.ApiResponse;
import com.resumebuilder.modules.coverletter.dto.CoverLetterRequest;
import com.resumebuilder.modules.coverletter.dto.CoverLetterResponse;
import com.resumebuilder.modules.coverletter.service.CoverLetterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cover-letters")
@RequiredArgsConstructor
public class CoverLetterController {

    private final CoverLetterService coverLetterService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<CoverLetterResponse>> generate(
            @Valid @RequestBody CoverLetterRequest request, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                coverLetterService.generate(request, userId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CoverLetterResponse>>> getCoverLetters(Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                coverLetterService.getCoverLetters(userId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CoverLetterResponse>> update(
            @PathVariable UUID id, @RequestBody Map<String, String> body, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                coverLetterService.update(id, body.get("content"), userId)));
    }
}
