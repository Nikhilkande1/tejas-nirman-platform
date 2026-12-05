package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ImplSprintTaskRepository extends JpaRepository<ImplSprintTaskEntity, ImplSprintTaskEntity.SprintTaskId> {
    List<ImplSprintTaskEntity> findBySprintIdIn(List<UUID> sprintIds);
    void deleteBySprintIdAndTaskId(UUID sprintId, UUID taskId);
}
