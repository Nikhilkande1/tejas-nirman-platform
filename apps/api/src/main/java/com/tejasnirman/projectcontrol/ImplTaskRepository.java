package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplTaskRepository extends JpaRepository<ImplTaskEntity, UUID> {
    List<ImplTaskEntity> findByImplementationProjectIdOrderByTaskCodeAsc(UUID projectId);
    Optional<ImplTaskEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    List<ImplTaskEntity> findByIdInAndOrganizationId(List<UUID> ids, UUID organizationId);
    long countByImplementationProjectId(UUID projectId);
}
