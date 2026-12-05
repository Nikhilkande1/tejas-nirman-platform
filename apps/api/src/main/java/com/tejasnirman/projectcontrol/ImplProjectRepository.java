package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplProjectRepository extends JpaRepository<ImplProjectEntity, UUID> {
    List<ImplProjectEntity> findByOrganizationIdOrderByCreatedAtAsc(UUID organizationId);
    Optional<ImplProjectEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
