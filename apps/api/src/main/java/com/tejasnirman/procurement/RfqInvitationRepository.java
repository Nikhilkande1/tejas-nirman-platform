package com.tejasnirman.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RfqInvitationRepository extends JpaRepository<RfqInvitationEntity, UUID> {
    List<RfqInvitationEntity> findByRfqId(UUID rfqId);
    List<RfqInvitationEntity> findBySupplierProfileIdOrderByInvitedAtDesc(UUID supplierProfileId);
    Optional<RfqInvitationEntity> findByRfqIdAndSupplierProfileId(UUID rfqId, UUID supplierProfileId);
}
