package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ImplTaskAssigneeRepository extends JpaRepository<ImplTaskAssigneeEntity, UUID> {
    List<ImplTaskAssigneeEntity> findByTaskId(UUID taskId);
    List<ImplTaskAssigneeEntity> findByTaskIdIn(List<UUID> taskIds);
    void deleteByTaskId(UUID taskId);
}
