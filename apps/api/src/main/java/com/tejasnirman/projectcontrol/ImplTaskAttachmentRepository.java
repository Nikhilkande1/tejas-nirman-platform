package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ImplTaskAttachmentRepository extends JpaRepository<ImplTaskAttachmentEntity, UUID> {
    List<ImplTaskAttachmentEntity> findByTaskIdOrderByCreatedAtDesc(UUID taskId);
    long countByTaskId(UUID taskId);
}
