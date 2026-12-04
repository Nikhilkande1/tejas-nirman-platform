package com.tejasnirman.supplier;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierProfileRepository extends JpaRepository<SupplierProfileEntity, UUID> {
    Optional<SupplierProfileEntity> findByOrganizationId(UUID organizationId);
    List<SupplierProfileEntity> findByOnboardingStatusOrderByUpdatedAtDesc(String onboardingStatus);
    List<SupplierProfileEntity> findAllByOrderByUpdatedAtDesc();
}
