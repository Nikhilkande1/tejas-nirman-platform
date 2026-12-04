package com.tejasnirman.supplier;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SupplierReviewRepository extends JpaRepository<SupplierReviewEntity, UUID> {
    List<SupplierReviewEntity> findBySupplierProfileIdOrderByDecidedAtDesc(UUID supplierProfileId);
}
