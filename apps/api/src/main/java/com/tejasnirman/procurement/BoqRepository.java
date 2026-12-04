package com.tejasnirman.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BoqRepository extends JpaRepository<BoqEntity, UUID> {
    List<BoqEntity> findByOrganizationIdAndProjectIdOrderByVersionNumberDesc(UUID organizationId, UUID projectId);
    List<BoqEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<BoqEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    Optional<BoqEntity> findTopByProjectIdOrderByVersionNumberDesc(UUID projectId);
}
