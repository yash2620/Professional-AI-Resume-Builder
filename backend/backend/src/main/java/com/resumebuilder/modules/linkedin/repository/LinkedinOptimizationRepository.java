package com.resumebuilder.modules.linkedin.repository;

import com.resumebuilder.modules.linkedin.model.LinkedinOptimization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LinkedinOptimizationRepository extends JpaRepository<LinkedinOptimization, UUID> {
    List<LinkedinOptimization> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
