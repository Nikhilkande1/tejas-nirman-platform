package com.tejasnirman.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface LoanCalculatorScenarioRepository extends JpaRepository<LoanCalculatorScenarioEntity, UUID> {
}
