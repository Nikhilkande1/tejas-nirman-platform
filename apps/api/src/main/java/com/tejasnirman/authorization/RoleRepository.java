package com.tejasnirman.authorization;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {
    Optional<RoleEntity> findByOrganizationIdIsNullAndCode(String code);

    @Query("SELECT r FROM RoleEntity r WHERE (r.organizationId IS NULL OR r.organizationId = :orgId) AND r.scope = 'ORGANIZATION' ORDER BY r.systemRole DESC, r.name ASC")
    List<RoleEntity> findAvailableForOrganization(@Param("orgId") UUID organizationId);

    Optional<RoleEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByOrganizationIdAndCode(UUID organizationId, String code);
}
