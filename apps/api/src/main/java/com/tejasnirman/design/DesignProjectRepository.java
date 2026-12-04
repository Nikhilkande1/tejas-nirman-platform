package com.tejasnirman.design;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DesignProjectRepository extends JpaRepository<DesignProjectEntity, UUID> {
    List<DesignProjectEntity> findByOrganizationIdOrderByUpdatedAtDesc(UUID organizationId);
    Optional<DesignProjectEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
