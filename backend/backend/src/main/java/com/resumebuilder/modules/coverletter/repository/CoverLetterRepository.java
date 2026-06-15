package com.resumebuilder.modules.coverletter.repository;

import com.resumebuilder.modules.coverletter.model.CoverLetter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CoverLetterRepository extends JpaRepository<CoverLetter, UUID> {
    List<CoverLetter> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
