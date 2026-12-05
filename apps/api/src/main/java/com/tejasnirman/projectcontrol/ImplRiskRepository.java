package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplRiskRepository extends JpaRepository<ImplRiskEntity, UUID> {
    List<ImplRiskEntity> findByImplementationProjectIdOrderByCreatedAtDesc(UUID projectId);
    Optional<ImplRiskEntity> findByIdAndImplementationProjectId(UUID id, UUID projectId);
}
