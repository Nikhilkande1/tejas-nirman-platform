package com.tejasnirman.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface FinancePartnerAssignmentRepository extends JpaRepository<FinancePartnerAssignmentEntity, UUID> {
    List<FinancePartnerAssignmentEntity> findByLoanEnquiryIdOrderByAssignedAtDesc(UUID loanEnquiryId);
}
