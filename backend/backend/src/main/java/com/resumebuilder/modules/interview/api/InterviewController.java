package com.resumebuilder.modules.interview.api;

import com.resumebuilder.common.dto.ApiResponse;
import com.resumebuilder.modules.interview.dto.QuestionRequest;
import com.resumebuilder.modules.interview.dto.QuestionResponse;
import com.resumebuilder.modules.interview.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<QuestionResponse>> generate(
            @Valid @RequestBody QuestionRequest request, Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                interviewService.generateQuestions(request, userId)));
    }

    @GetMapping("/questions")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getQuestions(Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                interviewService.getQuestions(userId)));
    }
}
