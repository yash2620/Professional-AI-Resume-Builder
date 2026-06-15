package com.resumebuilder.modules.interview.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.modules.ai.service.OllamaClient;
import com.resumebuilder.modules.interview.dto.QuestionRequest;
import com.resumebuilder.modules.interview.dto.QuestionResponse;
import com.resumebuilder.modules.interview.model.InterviewQuestion;
import com.resumebuilder.modules.interview.repository.InterviewQuestionRepository;
import com.resumebuilder.modules.auth.model.User;
import com.resumebuilder.modules.auth.repository.UserRepository;
import com.resumebuilder.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private static final Logger log = LoggerFactory.getLogger(InterviewService.class);
    private final InterviewQuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final OllamaClient ollamaClient;
    private final ObjectMapper objectMapper;

    public QuestionResponse generateQuestions(QuestionRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String systemPrompt = String.format("""
            You are an expert interview coach. Generate %d %s interview questions
            for the given job description. For each question provide:
            - question: the question text
            - category: the topic category
            - difficulty: easy/medium/hard
            - answer: a concise model answer
            - explanation: why this is asked and key points to cover
            Return VALID JSON array only.
            """, request.getCount(), request.getQuestionType());

        String userPrompt = "Job Description:\n" + request.getJobDescription();

        try {
            String json = ollamaClient.generateJson(systemPrompt, userPrompt);
            List<Map<String, Object>> questions;
            try {
                questions = objectMapper.readValue(json,
                        new TypeReference<List<Map<String, Object>>>() {});
            } catch (Exception e) {
                Map<String, Object> wrapped = objectMapper.readValue(json,
                        new TypeReference<Map<String, Object>>() {});
                questions = wrapped.values().stream()
                        .filter(v -> v instanceof List)
                        .map(v -> (List<Map<String, Object>>) v)
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("No questions array found in response"));
            }

            InterviewQuestion entity = InterviewQuestion.builder()
                    .user(user)
                    .questionType(request.getQuestionType())
                    .jobDescription(request.getJobDescription())
                    .questionsData(objectMapper.writeValueAsString(questions))
                    .build();
            entity = questionRepository.save(entity);

            return QuestionResponse.builder()
                    .id(entity.getId())
                    .questionType(entity.getQuestionType())
                    .questions(questions)
                    .createdAt(entity.getCreatedAt())
                    .build();

        } catch (Exception e) {
            log.error("Question generation failed", e);
            throw new RuntimeException("Failed to generate questions: " + e.getMessage());
        }
    }

    public List<QuestionResponse> getQuestions(UUID userId) {
        return questionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    private QuestionResponse toResponse(InterviewQuestion q) {
        try {
            List<Map<String, Object>> questions = objectMapper.readValue(
                    q.getQuestionsData(),
                    new TypeReference<List<Map<String, Object>>>() {});
            return QuestionResponse.builder()
                    .id(q.getId())
                    .questionType(q.getQuestionType())
                    .questions(questions)
                    .createdAt(q.getCreatedAt())
                    .build();
        } catch (Exception e) {
            return QuestionResponse.builder()
                    .id(q.getId())
                    .questionType(q.getQuestionType())
                    .questions(List.of())
                    .createdAt(q.getCreatedAt())
                    .build();
        }
    }
}
