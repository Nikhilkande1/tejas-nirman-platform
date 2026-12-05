package com.tejasnirman.calculation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MaterialConsumptionRuleRepository extends JpaRepository<MaterialConsumptionRuleEntity, UUID> {
    List<MaterialConsumptionRuleEntity> findByActiveTrueOrderByWorkCategoryAscRuleCodeAsc();
}
