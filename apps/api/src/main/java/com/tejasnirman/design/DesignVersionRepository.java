package com.tejasnirman.design;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DesignVersionRepository extends JpaRepository<DesignVersionEntity, UUID> {
    List<DesignVersionEntity> findByDesignProjectIdOrderByVersionNumberDesc(UUID designProjectId);
    Optional<DesignVersionEntity> findByIdAndDesignProjectId(UUID id, UUID designProjectId);
    Optional<DesignVersionEntity> findTopByDesignProjectIdOrderByVersionNumberDesc(UUID designProjectId);
}
