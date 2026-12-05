package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ConstructionServiceOfferingRepository extends JpaRepository<ConstructionServiceOfferingEntity, UUID> {
    List<ConstructionServiceOfferingEntity> findAllByOrderBySortOrderAsc();
}
