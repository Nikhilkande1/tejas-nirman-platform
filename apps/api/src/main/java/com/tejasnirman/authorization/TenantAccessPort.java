package com.tejasnirman.authorization;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TenantAccessPort {
    Optional<MembershipGrant> findActiveMembership(UUID userId, UUID organizationId);

    record MembershipGrant(UUID membershipId, UUID organizationId, String roleCode, Set<String> permissions) {}
}
