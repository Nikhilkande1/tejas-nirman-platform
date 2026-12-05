package com.tejasnirman.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface LoanEnquiryStatusHistoryRepository extends JpaRepository<LoanEnquiryStatusHistoryEntity, UUID> {
    List<LoanEnquiryStatusHistoryEntity> findByLoanEnquiryIdOrderByCreatedAtDesc(UUID loanEnquiryId);
}
