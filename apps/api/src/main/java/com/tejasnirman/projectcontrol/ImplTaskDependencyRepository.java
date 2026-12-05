package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ImplTaskDependencyRepository extends JpaRepository<ImplTaskDependencyEntity, UUID> {
    List<ImplTaskDependencyEntity> findByTaskId(UUID taskId);
    List<ImplTaskDependencyEntity> findByTaskIdIn(List<UUID> taskIds);
    void deleteByTaskIdAndDependsOnTaskId(UUID taskId, UUID dependsOnTaskId);
}
