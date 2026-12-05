package com.tejasnirman.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinancePartnerRepository extends JpaRepository<FinancePartnerEntity, UUID> {
    Optional<FinancePartnerEntity> findByOrganizationId(UUID organizationId);
    List<FinancePartnerEntity> findByVerificationStatusInOrderByPartnerNameAsc(List<String> statuses);
}
