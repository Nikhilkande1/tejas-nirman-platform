package com.tejasnirman.design;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DesignComponentRepository extends JpaRepository<DesignComponentEntity, UUID> {
    List<DesignComponentEntity> findByDesignProjectId(UUID designProjectId);
    void deleteByDesignProjectId(UUID designProjectId);
}
