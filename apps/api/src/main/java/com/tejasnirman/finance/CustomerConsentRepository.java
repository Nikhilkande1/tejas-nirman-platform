package com.tejasnirman.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CustomerConsentRepository extends JpaRepository<CustomerConsentEntity, UUID> {
}
