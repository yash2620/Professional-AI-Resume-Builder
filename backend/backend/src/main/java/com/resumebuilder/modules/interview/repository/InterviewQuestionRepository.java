package com.resumebuilder.modules.interview.repository;

import com.resumebuilder.modules.interview.model.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, UUID> {
    List<InterviewQuestion> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
