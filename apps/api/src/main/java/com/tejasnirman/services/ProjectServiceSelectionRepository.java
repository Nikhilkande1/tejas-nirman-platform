package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectServiceSelectionRepository extends JpaRepository<ProjectServiceSelectionEntity, UUID> {
    List<ProjectServiceSelectionEntity> findByProjectIdOrderByCreatedAtDesc(UUID projectId);
    Optional<ProjectServiceSelectionEntity> findByIdAndProjectId(UUID id, UUID projectId);
}
