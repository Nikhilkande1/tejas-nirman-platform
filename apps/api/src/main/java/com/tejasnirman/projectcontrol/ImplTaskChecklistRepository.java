package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImplTaskChecklistRepository extends JpaRepository<ImplTaskChecklistEntity, UUID> {
    List<ImplTaskChecklistEntity> findByTaskIdOrderBySortOrderAsc(UUID taskId);
    List<ImplTaskChecklistEntity> findByTaskIdIn(List<UUID> taskIds);
    Optional<ImplTaskChecklistEntity> findByIdAndTaskId(UUID id, UUID taskId);
}
