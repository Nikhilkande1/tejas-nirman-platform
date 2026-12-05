package com.tejasnirman.construction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<ProjectEntity, UUID> {
    List<ProjectEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<ProjectEntity> findByCustomerUserIdOrderByCreatedAtDesc(UUID customerUserId);
    Optional<ProjectEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    Optional<ProjectEntity> findByIdAndCustomerUserId(UUID id, UUID customerUserId);
    boolean existsByOrganizationIdAndCodeIgnoreCase(UUID organizationId, String code);
}
