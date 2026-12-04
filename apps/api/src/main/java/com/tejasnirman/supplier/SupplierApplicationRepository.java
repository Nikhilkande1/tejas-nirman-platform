package com.tejasnirman.supplier;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierApplicationRepository extends JpaRepository<SupplierApplicationEntity, UUID> {
    List<SupplierApplicationEntity> findBySupplierProfileIdOrderByVersionNumDesc(UUID supplierProfileId);
    Optional<SupplierApplicationEntity> findTopBySupplierProfileIdOrderByVersionNumDesc(UUID supplierProfileId);
}
