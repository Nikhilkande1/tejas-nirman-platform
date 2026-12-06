package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategoryEntity, UUID> {
    List<ServiceCategoryEntity> findByActiveTrueOrderBySortOrderAsc();
    Optional<ServiceCategoryEntity> findBySlugAndActiveTrue(String slug);
    boolean existsBySlugIgnoreCase(String slug);
    boolean existsByCodeIgnoreCase(String code);
}
