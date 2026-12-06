package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceEnquiryRepository extends JpaRepository<ServiceEnquiryEntity, UUID> {
    List<ServiceEnquiryEntity> findByRequesterUserIdOrderByCreatedAtDesc(UUID requesterUserId);
    List<ServiceEnquiryEntity> findAllByOrderByCreatedAtDesc();
}
