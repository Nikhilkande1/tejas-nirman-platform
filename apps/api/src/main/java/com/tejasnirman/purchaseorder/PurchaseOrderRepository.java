package com.tejasnirman.purchaseorder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrderEntity, UUID> {
    List<PurchaseOrderEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<PurchaseOrderEntity> findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(UUID organizationId, UUID projectId);
    Optional<PurchaseOrderEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    List<PurchaseOrderEntity> findBySupplierProfileIdAndStatusInOrderByCreatedAtDesc(
            UUID supplierProfileId, Collection<String> statuses);
    Optional<PurchaseOrderEntity> findByIdAndSupplierProfileId(UUID id, UUID supplierProfileId);
}
