package com.tejasnirman.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryBalanceRepository extends JpaRepository<InventoryBalanceEntity, UUID> {
    List<InventoryBalanceEntity> findByWarehouseIdIn(Collection<UUID> warehouseIds);
    Optional<InventoryBalanceEntity> findByWarehouseIdAndProductVariantId(UUID warehouseId, UUID productVariantId);
}
