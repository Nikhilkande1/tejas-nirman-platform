package com.tejasnirman.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransactionEntity, UUID> {
    List<PaymentTransactionEntity> findByPaymentOrderIdInOrderByCreatedAtDesc(Collection<UUID> orderIds);
    Optional<PaymentTransactionEntity> findByProviderEventId(String providerEventId);
}
