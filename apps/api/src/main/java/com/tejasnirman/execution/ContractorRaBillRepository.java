package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractorRaBillRepository extends JpaRepository<ContractorRaBillEntity, UUID> {
    List<ContractorRaBillEntity> findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(UUID organizationId, UUID projectId);
    Optional<ContractorRaBillEntity> findByIdAndOrganizationIdAndProjectId(UUID id, UUID organizationId, UUID projectId);
    boolean existsByOrganizationIdAndBillNumberIgnoreCase(UUID organizationId, String billNumber);
}
