package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ImplActivityEventRepository extends JpaRepository<ImplActivityEventEntity, UUID> {
    List<ImplActivityEventEntity> findTop100ByImplementationProjectIdOrderByCreatedAtDesc(UUID projectId);
}
