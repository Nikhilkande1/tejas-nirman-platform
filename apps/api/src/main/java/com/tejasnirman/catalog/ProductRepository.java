package com.tejasnirman.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
    List<ProductEntity> findBySupplierProfileIdOrderByCreatedAtDesc(UUID supplierProfileId);
    Optional<ProductEntity> findByIdAndSupplierProfileId(UUID id, UUID supplierProfileId);
    boolean existsBySupplierProfileIdAndSkuIgnoreCase(UUID supplierProfileId, String sku);
    List<ProductEntity> findByStatusAndSupplierProfileIdInOrderByCreatedAtDesc(String status, Collection<UUID> supplierProfileIds);
}
