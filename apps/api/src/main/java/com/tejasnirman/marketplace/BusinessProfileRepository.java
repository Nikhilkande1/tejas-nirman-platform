package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BusinessProfileRepository extends JpaRepository<BusinessProfileEntity, UUID> {
    List<BusinessProfileEntity> findByVerificationStatusOrderByCreatedAtDesc(String verificationStatus);
    List<BusinessProfileEntity> findByOwnerUserIdOrderByCreatedAtDesc(UUID ownerUserId);
    List<BusinessProfileEntity> findAllByOrderByCreatedAtDesc();
    Optional<BusinessProfileEntity> findBySlug(String slug);
}
