package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplReleaseGateRepository extends JpaRepository<ImplReleaseGateEntity, UUID> {
    List<ImplReleaseGateEntity> findByImplementationProjectIdOrderByGateCodeAsc(UUID projectId);
    Optional<ImplReleaseGateEntity> findByIdAndImplementationProjectId(UUID id, UUID projectId);
}
