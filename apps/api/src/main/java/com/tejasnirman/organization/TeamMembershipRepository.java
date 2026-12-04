package com.tejasnirman.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TeamMembershipRepository extends JpaRepository<TeamMembershipEntity, TeamMembershipEntity.TeamMemberId> {
    List<TeamMembershipEntity> findByOrganizationId(UUID organizationId);
    void deleteByOrganizationIdAndUserId(UUID organizationId, UUID userId);
    void deleteByTeamIdAndUserId(UUID teamId, UUID userId);
}
