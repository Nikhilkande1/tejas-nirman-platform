package com.tejasnirman.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrderEntity, UUID> {
    List<PaymentOrderEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<PaymentOrderEntity> findByCustomerUserIdOrderByCreatedAtDesc(UUID customerUserId);
    Optional<PaymentOrderEntity> findByIdempotencyKey(String idempotencyKey);
    Optional<PaymentOrderEntity> findByOrderReference(String orderReference);
    Optional<PaymentOrderEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
