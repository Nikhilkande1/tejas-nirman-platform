package com.tejasnirman.construction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectMemberRepository extends JpaRepository<ProjectMemberEntity, UUID> {
    List<ProjectMemberEntity> findByProjectIdAndOrganizationIdAndStatusOrderByCreatedAtAsc(
            UUID projectId, UUID organizationId, String status);
    Optional<ProjectMemberEntity> findByProjectIdAndOrganizationIdAndUserId(
            UUID projectId, UUID organizationId, UUID userId);
    Optional<ProjectMemberEntity> findByIdAndProjectIdAndOrganizationId(
            UUID id, UUID projectId, UUID organizationId);
}
