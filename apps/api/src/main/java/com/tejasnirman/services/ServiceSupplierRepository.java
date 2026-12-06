package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceSupplierRepository extends JpaRepository<ServiceSupplierEntity, UUID> {
    List<ServiceSupplierEntity> findByServiceIdAndActiveTrueOrderByUnitPriceInrAsc(UUID serviceId);
}
