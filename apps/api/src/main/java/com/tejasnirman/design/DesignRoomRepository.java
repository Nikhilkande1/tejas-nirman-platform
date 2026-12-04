package com.tejasnirman.design;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DesignRoomRepository extends JpaRepository<DesignRoomEntity, UUID> {
    List<DesignRoomEntity> findByDesignProjectId(UUID designProjectId);
    void deleteByDesignProjectId(UUID designProjectId);
}
