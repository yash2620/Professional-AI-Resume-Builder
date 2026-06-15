package com.resumebuilder.modules.ats.repository;

import com.resumebuilder.modules.ats.model.AtsAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AtsAnalysisRepository extends JpaRepository<AtsAnalysis, UUID> {
    List<AtsAnalysis> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
