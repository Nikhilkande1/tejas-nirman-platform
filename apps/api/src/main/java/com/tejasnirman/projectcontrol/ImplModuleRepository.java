package com.tejasnirman.projectcontrol;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ImplModuleRepository extends JpaRepository<ImplModuleEntity, UUID> {
    List<ImplModuleEntity> findByImplementationProjectIdOrderByCodeAsc(UUID projectId);
}
