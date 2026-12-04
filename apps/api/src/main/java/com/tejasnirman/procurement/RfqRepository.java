package com.tejasnirman.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RfqRepository extends JpaRepository<RfqEntity, UUID> {
    List<RfqEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<RfqEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
    boolean existsByBoqId(UUID boqId);
}
