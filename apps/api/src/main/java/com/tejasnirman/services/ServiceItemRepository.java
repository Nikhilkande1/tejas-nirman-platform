package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceItemRepository extends JpaRepository<ServiceItemEntity, UUID> {
    List<ServiceItemEntity> findByActiveTrueOrderBySortOrderAscNameAsc();
    List<ServiceItemEntity> findByCategoryIdAndActiveTrueOrderBySortOrderAsc(UUID categoryId);
    Optional<ServiceItemEntity> findBySlugAndActiveTrue(String slug);
    long countByCategoryIdAndActiveTrue(UUID categoryId);
    boolean existsBySlugIgnoreCase(String slug);
}
