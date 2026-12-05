package com.tejasnirman.calculation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversionUnitRepository extends JpaRepository<ConversionUnitEntity, UUID> {
    List<ConversionUnitEntity> findByActiveTrueOrderByCategoryAscCodeAsc();
    Optional<ConversionUnitEntity> findByCodeAndActiveTrue(String code);
}
