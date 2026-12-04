package com.tejasnirman.quotation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuotationRepository extends JpaRepository<QuotationEntity, UUID> {
    List<QuotationEntity> findByRfqIdOrderByTotalAmountAscLeadTimeDaysAsc(UUID rfqId);
    List<QuotationEntity> findByOrganizationIdOrderBySubmittedAtDesc(UUID organizationId);
    List<QuotationEntity> findBySupplierProfileIdOrderBySubmittedAtDesc(UUID supplierProfileId);
    Optional<QuotationEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    boolean existsByRfqIdAndSupplierProfileId(UUID rfqId, UUID supplierProfileId);
}
