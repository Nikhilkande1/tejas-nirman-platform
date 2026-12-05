package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ImplTaskCommentRepository extends JpaRepository<ImplTaskCommentEntity, UUID> {
    List<ImplTaskCommentEntity> findByTaskIdOrderByCreatedAtDesc(UUID taskId);
}
