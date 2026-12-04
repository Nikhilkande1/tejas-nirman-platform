package com.tejasnirman.design;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DesignFloorRepository extends JpaRepository<DesignFloorEntity, UUID> {
    List<DesignFloorEntity> findByDesignProjectIdOrderByLevelIndexAsc(UUID designProjectId);
    void deleteByDesignProjectId(UUID designProjectId);
}
