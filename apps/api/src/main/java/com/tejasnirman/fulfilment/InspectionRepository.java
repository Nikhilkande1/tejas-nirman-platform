package com.tejasnirman.fulfilment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface InspectionRepository extends JpaRepository<InspectionEntity, UUID> {
    List<InspectionEntity> findByDeliveryIdIn(Collection<UUID> deliveryIds);
}
