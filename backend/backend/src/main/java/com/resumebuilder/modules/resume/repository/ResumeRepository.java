package com.resumebuilder.modules.resume.repository;

import com.resumebuilder.modules.resume.model.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ResumeRepository extends JpaRepository<Resume, UUID> {
    List<Resume> findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(UUID userId);
}
