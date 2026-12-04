package com.tejasnirman.design;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DesignBoqSyncRepository extends JpaRepository<DesignBoqSyncEntity, UUID> {
    List<DesignBoqSyncEntity> findByDesignProjectIdOrderByCreatedAtDesc(UUID designProjectId);
}
