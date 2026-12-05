package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplMilestoneRepository extends JpaRepository<ImplMilestoneEntity, UUID> {
    List<ImplMilestoneEntity> findByImplementationProjectIdOrderByDueDateAsc(UUID projectId);
    Optional<ImplMilestoneEntity> findByIdAndImplementationProjectId(UUID id, UUID projectId);
}
