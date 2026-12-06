package com.tejasnirman.services;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceBomTemplateRepository extends JpaRepository<ServiceBomTemplateEntity, UUID> {
    List<ServiceBomTemplateEntity> findByServiceIdOrderBySortOrderAsc(UUID serviceId);
}
