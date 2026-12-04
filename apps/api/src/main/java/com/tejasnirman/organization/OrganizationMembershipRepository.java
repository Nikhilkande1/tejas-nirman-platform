package com.tejasnirman.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationMembershipRepository extends JpaRepository<OrganizationMembershipEntity, UUID> {
    Optional<OrganizationMembershipEntity> findByOrganizationIdAndUserIdAndStatus(UUID organizationId, UUID userId, String status);
    Optional<OrganizationMembershipEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    List<OrganizationMembershipEntity> findByUserIdAndStatus(UUID userId, String status);
    List<OrganizationMembershipEntity> findByOrganizationIdAndStatusOrderByJoinedAtAsc(UUID organizationId, String status);
    long countByOrganizationIdAndStatus(UUID organizationId, String status);
    long countByOrganizationIdAndRoleIdAndStatus(UUID organizationId, UUID roleId, String status);
    boolean existsByOrganizationIdAndUserIdAndStatus(UUID organizationId, UUID userId, String status);
}
