package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EngineeringDrawingRepository extends JpaRepository<EngineeringDrawingEntity, UUID> {
    List<EngineeringDrawingEntity> findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(UUID organizationId, UUID projectId);
    Optional<EngineeringDrawingEntity> findByIdAndOrganizationIdAndProjectId(UUID id, UUID organizationId, UUID projectId);
}
