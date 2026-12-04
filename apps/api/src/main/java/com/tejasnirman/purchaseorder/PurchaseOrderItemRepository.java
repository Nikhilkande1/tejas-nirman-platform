package com.tejasnirman.purchaseorder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItemEntity, UUID> {
    List<PurchaseOrderItemEntity> findByPurchaseOrderIdIn(Collection<UUID> purchaseOrderIds);
    List<PurchaseOrderItemEntity> findByPurchaseOrderId(UUID purchaseOrderId);
}
