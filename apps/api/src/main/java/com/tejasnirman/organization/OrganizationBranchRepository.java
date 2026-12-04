package com.tejasnirman.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrganizationBranchRepository extends JpaRepository<OrganizationBranchEntity, UUID> {
    List<OrganizationBranchEntity> findByOrganizationIdOrderByHeadquartersDescNameAsc(UUID organizationId);
    long countByOrganizationId(UUID organizationId);
}
