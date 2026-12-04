package com.tejasnirman.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnitOfMeasureRepository extends JpaRepository<UnitOfMeasureEntity, String> {
    List<UnitOfMeasureEntity> findAllByOrderByCodeAsc();
}
