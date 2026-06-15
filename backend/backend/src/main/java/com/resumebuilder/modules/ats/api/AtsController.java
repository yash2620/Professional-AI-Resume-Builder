package com.resumebuilder.modules.ats.api;

import com.resumebuilder.common.dto.ApiResponse;
import com.resumebuilder.modules.ats.dto.AtsAnalysisRequest;
import com.resumebuilder.modules.ats.dto.AtsAnalysisResponse;
import com.resumebuilder.modules.ats.service.AtsAnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ats")
@RequiredArgsConstructor
public class AtsController {

    private final AtsAnalysisService atsService;

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<AtsAnalysisResponse>> analyze(
            @Valid @RequestBody AtsAnalysisRequest request, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(atsService.analyze(request, userId)));
    }

    @GetMapping("/analyses")
    public ResponseEntity<ApiResponse<List<AtsAnalysisResponse>>> getAnalyses(Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(atsService.getAnalyses(userId)));
    }
}
