package com.tejasnirman.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationInvitationRepository extends JpaRepository<OrganizationInvitationEntity, UUID> {
    List<OrganizationInvitationEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<OrganizationInvitationEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    Optional<OrganizationInvitationEntity> findByTokenHash(String tokenHash);
    long countByOrganizationIdAndStatus(UUID organizationId, String status);
    boolean existsByOrganizationIdAndEmailIgnoreCaseAndStatus(UUID organizationId, String email, String status);
}
