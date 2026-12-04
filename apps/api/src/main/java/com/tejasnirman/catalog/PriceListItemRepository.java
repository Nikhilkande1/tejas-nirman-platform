package com.tejasnirman.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PriceListItemRepository extends JpaRepository<PriceListItemEntity, UUID> {
    List<PriceListItemEntity> findByPriceListIdIn(Collection<UUID> priceListIds);
}
