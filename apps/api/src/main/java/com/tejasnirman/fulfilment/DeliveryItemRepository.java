package com.tejasnirman.fulfilment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface DeliveryItemRepository extends JpaRepository<DeliveryItemEntity, UUID> {
    List<DeliveryItemEntity> findByDeliveryIdIn(Collection<UUID> deliveryIds);
    List<DeliveryItemEntity> findByDeliveryId(UUID deliveryId);
}
