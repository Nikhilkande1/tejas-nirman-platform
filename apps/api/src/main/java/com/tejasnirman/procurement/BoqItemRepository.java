package com.tejasnirman.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BoqItemRepository extends JpaRepository<BoqItemEntity, UUID> {
    List<BoqItemEntity> findByBoqSectionIdIn(Collection<UUID> sectionIds);
    Optional<BoqItemEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
