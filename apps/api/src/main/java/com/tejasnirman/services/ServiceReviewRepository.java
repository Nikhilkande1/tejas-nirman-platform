package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceReviewRepository extends JpaRepository<ServiceReviewEntity, UUID> {
    List<ServiceReviewEntity> findByServiceIdAndApprovalStatusOrderByCreatedAtDesc(UUID serviceId, String approvalStatus);
    List<ServiceReviewEntity> findByApprovalStatusOrderByCreatedAtDesc(String approvalStatus);
}
