package com.tejasnirman.execution;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SiteDailyLogRepository extends JpaRepository<SiteDailyLogEntity, UUID> {
    List<SiteDailyLogEntity> findByOrganizationIdAndProjectIdOrderByLogDateDescCreatedAtDesc(UUID organizationId, UUID projectId);
}
