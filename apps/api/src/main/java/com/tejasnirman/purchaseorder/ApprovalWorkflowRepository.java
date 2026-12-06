package com.tejasnirman.purchaseorder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflowEntity, UUID> {
    List<ApprovalWorkflowEntity> findByOrganizationIdAndActiveTrueOrderByMinAmountAsc(UUID organizationId);
}
