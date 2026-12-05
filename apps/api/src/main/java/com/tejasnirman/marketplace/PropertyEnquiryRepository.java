package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PropertyEnquiryRepository extends JpaRepository<PropertyEnquiryEntity, UUID> {
    List<PropertyEnquiryEntity> findByPropertyIdOrderByCreatedAtDesc(UUID propertyId);
}
