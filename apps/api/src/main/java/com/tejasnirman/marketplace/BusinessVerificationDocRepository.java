package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BusinessVerificationDocRepository extends JpaRepository<BusinessVerificationDocEntity, UUID> {
    List<BusinessVerificationDocEntity> findByBusinessProfileIdOrderByCreatedAtDesc(UUID businessProfileId);
}
