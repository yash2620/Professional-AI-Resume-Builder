package com.resumebuilder.modules.linkedin.api;

import com.resumebuilder.common.dto.ApiResponse;
import com.resumebuilder.modules.linkedin.dto.LinkedinRequest;
import com.resumebuilder.modules.linkedin.dto.LinkedinResponse;
import com.resumebuilder.modules.linkedin.service.LinkedinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/linkedin")
@RequiredArgsConstructor
public class LinkedinController {

    private final LinkedinService linkedinService;

    @PostMapping("/optimize")
    public ResponseEntity<ApiResponse<LinkedinResponse>> optimize(
            @Valid @RequestBody LinkedinRequest request, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                linkedinService.optimize(request, userId)));
    }

    @GetMapping("/optimizations")
    public ResponseEntity<ApiResponse<List<LinkedinResponse>>> getOptimizations(Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                linkedinService.getOptimizations(userId)));
    }
}
