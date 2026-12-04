package com.tejasnirman.design;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DesignLayerRepository extends JpaRepository<DesignLayerEntity, UUID> {
    List<DesignLayerEntity> findByDesignProjectIdOrderBySortOrderAsc(UUID designProjectId);
    void deleteByDesignProjectId(UUID designProjectId);
}
