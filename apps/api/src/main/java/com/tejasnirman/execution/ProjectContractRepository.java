package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProjectContractRepository extends JpaRepository<ProjectContractEntity, UUID> {
    List<ProjectContractEntity> findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(UUID organizationId, UUID projectId);
    boolean existsByOrganizationIdAndContractNumberIgnoreCase(UUID organizationId, String contractNumber);
}
