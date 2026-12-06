package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SiteSafetyRecordRepository extends JpaRepository<SiteSafetyRecordEntity, UUID> {
    List<SiteSafetyRecordEntity> findByOrganizationIdAndProjectIdOrderByRecordedAtDesc(UUID organizationId, UUID projectId);
}
