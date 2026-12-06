package com.tejasnirman.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BoqSectionRepository extends JpaRepository<BoqSectionEntity, UUID> {
    List<BoqSectionEntity> findByBoqIdOrderBySortOrderAsc(UUID boqId);
    Optional<BoqSectionEntity> findByBoqIdAndCodeIgnoreCase(UUID boqId, String code);
}
