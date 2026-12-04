package com.tejasnirman.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RfqItemRepository extends JpaRepository<RfqItemEntity, UUID> {
    List<RfqItemEntity> findByRfqId(UUID rfqId);
}
