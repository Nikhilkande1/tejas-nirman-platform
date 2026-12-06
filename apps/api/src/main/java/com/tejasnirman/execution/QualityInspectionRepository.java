package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QualityInspectionRepository extends JpaRepository<QualityInspectionEntity, UUID> {
    List<QualityInspectionEntity> findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(UUID organizationId, UUID projectId);
    Optional<QualityInspectionEntity> findByIdAndOrganizationIdAndProjectId(UUID id, UUID organizationId, UUID projectId);
}
