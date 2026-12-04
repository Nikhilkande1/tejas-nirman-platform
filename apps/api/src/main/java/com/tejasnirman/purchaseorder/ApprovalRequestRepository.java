package com.tejasnirman.purchaseorder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequestEntity, UUID> {
    List<ApprovalRequestEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<ApprovalRequestEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
