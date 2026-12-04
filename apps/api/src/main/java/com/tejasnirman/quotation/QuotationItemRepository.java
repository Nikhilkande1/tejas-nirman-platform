package com.tejasnirman.quotation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface QuotationItemRepository extends JpaRepository<QuotationItemEntity, UUID> {
    List<QuotationItemEntity> findByQuotationIdIn(Collection<UUID> quotationIds);
    List<QuotationItemEntity> findByQuotationId(UUID quotationId);
}
