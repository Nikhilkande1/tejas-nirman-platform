package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplBlockerRepository extends JpaRepository<ImplBlockerEntity, UUID> {
    List<ImplBlockerEntity> findByImplementationProjectIdOrderByCreatedAtDesc(UUID projectId);
    Optional<ImplBlockerEntity> findByIdAndImplementationProjectId(UUID id, UUID projectId);
}
