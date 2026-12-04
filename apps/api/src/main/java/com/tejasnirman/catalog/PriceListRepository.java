package com.tejasnirman.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PriceListRepository extends JpaRepository<PriceListEntity, UUID> {
    List<PriceListEntity> findBySupplierProfileIdOrderByCreatedAtDesc(UUID supplierProfileId);
}
