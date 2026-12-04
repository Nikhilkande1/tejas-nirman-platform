package com.tejasnirman.fulfilment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierInvoiceRepository extends JpaRepository<SupplierInvoiceEntity, UUID> {
    List<SupplierInvoiceEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<SupplierInvoiceEntity> findBySupplierProfileIdOrderByCreatedAtDesc(UUID supplierProfileId);
    Optional<SupplierInvoiceEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    boolean existsBySupplierProfileIdAndInvoiceNumberIgnoreCase(UUID supplierProfileId, String invoiceNumber);
}
