package com.tejasnirman.fulfilment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryRepository extends JpaRepository<DeliveryEntity, UUID> {
    List<DeliveryEntity> findByOrganizationIdOrderByReceivedAtDesc(UUID organizationId);
    List<DeliveryEntity> findByPurchaseOrderIdOrderByReceivedAtDesc(UUID purchaseOrderId);
    Optional<DeliveryEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
