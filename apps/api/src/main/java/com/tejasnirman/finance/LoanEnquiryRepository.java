package com.tejasnirman.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanEnquiryRepository extends JpaRepository<LoanEnquiryEntity, UUID> {
    Optional<LoanEnquiryEntity> findByReferenceCodeIgnoreCase(String referenceCode);
    List<LoanEnquiryEntity> findByAssignedFinancePartnerIdOrderByCreatedAtDesc(UUID partnerId);
    List<LoanEnquiryEntity> findByRequesterUserIdOrderByCreatedAtDesc(UUID userId);
    List<LoanEnquiryEntity> findByApplicantEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    List<LoanEnquiryEntity> findAllByOrderByCreatedAtDesc();
}
