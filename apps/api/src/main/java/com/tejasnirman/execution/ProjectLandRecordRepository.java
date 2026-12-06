package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectLandRecordRepository extends JpaRepository<ProjectLandRecordEntity, UUID> {
    List<ProjectLandRecordEntity> findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(UUID organizationId, UUID projectId);
    Optional<ProjectLandRecordEntity> findByIdAndOrganizationIdAndProjectId(UUID id, UUID organizationId, UUID projectId);
}
