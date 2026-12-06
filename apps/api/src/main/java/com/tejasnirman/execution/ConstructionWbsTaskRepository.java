package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConstructionWbsTaskRepository extends JpaRepository<ConstructionWbsTaskEntity, UUID> {
    List<ConstructionWbsTaskEntity> findByOrganizationIdAndProjectIdOrderBySortOrderAscCreatedAtAsc(UUID organizationId, UUID projectId);
    Optional<ConstructionWbsTaskEntity> findByIdAndOrganizationIdAndProjectId(UUID id, UUID organizationId, UUID projectId);
}
