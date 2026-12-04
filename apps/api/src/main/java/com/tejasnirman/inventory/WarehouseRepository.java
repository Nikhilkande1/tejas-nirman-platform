package com.tejasnirman.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WarehouseRepository extends JpaRepository<WarehouseEntity, UUID> {
    List<WarehouseEntity> findBySupplierProfileIdOrderByNameAsc(UUID supplierProfileId);
    Optional<WarehouseEntity> findByIdAndSupplierProfileId(UUID id, UUID supplierProfileId);
}
