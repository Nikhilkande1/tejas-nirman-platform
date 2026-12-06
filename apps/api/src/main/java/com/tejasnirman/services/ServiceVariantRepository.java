package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceVariantRepository extends JpaRepository<ServiceVariantEntity, UUID> {
    List<ServiceVariantEntity> findByServiceIdOrderByIndicativePriceInrAsc(UUID serviceId);
}
