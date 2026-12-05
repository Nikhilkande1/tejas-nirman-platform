package com.tejasnirman.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface FinanceProductRepository extends JpaRepository<FinanceProductEntity, UUID> {
    List<FinanceProductEntity> findByFinancePartnerIdAndActiveTrueOrderByIndicativeRateMinAsc(UUID partnerId);
    List<FinanceProductEntity> findByActiveTrueOrderByIndicativeRateMinAsc();
}
