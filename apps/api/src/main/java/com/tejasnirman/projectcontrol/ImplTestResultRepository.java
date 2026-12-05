package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplTestResultRepository extends JpaRepository<ImplTestResultEntity, UUID> {
    List<ImplTestResultEntity> findByImplementationProjectIdOrderByExecutedAtDesc(UUID projectId);
    Optional<ImplTestResultEntity> findByIdAndImplementationProjectId(UUID id, UUID projectId);
}
