package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplSprintRepository extends JpaRepository<ImplSprintEntity, UUID> {
    List<ImplSprintEntity> findByImplementationProjectIdOrderByStartDateAsc(UUID projectId);
    Optional<ImplSprintEntity> findByIdAndImplementationProjectId(UUID id, UUID projectId);
}
