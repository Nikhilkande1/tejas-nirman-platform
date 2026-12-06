package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceSubcategoryRepository extends JpaRepository<ServiceSubcategoryEntity, UUID> {
    List<ServiceSubcategoryEntity> findByCategoryIdAndActiveTrueOrderBySortOrderAsc(UUID categoryId);
}
