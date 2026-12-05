package com.tejasnirman.calculation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BoqFormulaVersionRepository extends JpaRepository<BoqFormulaVersionEntity, UUID> {
    List<BoqFormulaVersionEntity> findByActiveTrueOrderByWorkCategoryAscFormulaCodeAsc();
    Optional<BoqFormulaVersionEntity> findFirstByFormulaCodeAndActiveTrueOrderByVersionNumberDesc(String formulaCode);
}
