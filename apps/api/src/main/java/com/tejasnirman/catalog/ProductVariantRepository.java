package com.tejasnirman.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ProductVariantRepository extends JpaRepository<ProductVariantEntity, UUID> {
    List<ProductVariantEntity> findByProductIdIn(Collection<UUID> productIds);
    List<ProductVariantEntity> findByProductId(UUID productId);
}
