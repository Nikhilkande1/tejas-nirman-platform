package com.tejasnirman.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationTeamRepository extends JpaRepository<OrganizationTeamEntity, UUID> {
    List<OrganizationTeamEntity> findByOrganizationIdOrderByNameAsc(UUID organizationId);
    Optional<OrganizationTeamEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    boolean existsByOrganizationIdAndNameIgnoreCase(UUID organizationId, String name);
    long countByOrganizationId(UUID organizationId);
}
