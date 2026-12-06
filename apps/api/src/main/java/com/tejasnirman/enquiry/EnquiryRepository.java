package com.tejasnirman.enquiry;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EnquiryRepository extends JpaRepository<EnquiryEntity, UUID> {
    List<EnquiryEntity> findByAssignedOrganizationIdOrAssignedOrganizationIdIsNullOrderByCreatedAtDesc(UUID assignedOrganizationId);
    List<EnquiryEntity> findByAssignedOrganizationIdOrderByCreatedAtDesc(UUID assignedOrganizationId);
    List<EnquiryEntity> findByRequesterUserIdOrderByCreatedAtDesc(UUID requesterUserId);
}
