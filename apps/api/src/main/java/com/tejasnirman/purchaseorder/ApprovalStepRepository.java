package com.tejasnirman.purchaseorder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStepEntity, UUID> {
    List<ApprovalStepEntity> findByApprovalRequestIdOrderByStepOrderAsc(UUID approvalRequestId);
}
