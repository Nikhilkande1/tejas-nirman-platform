package com.tejasnirman.identity;

import java.util.List;
import java.util.UUID;

public interface MembershipSummaryPort {
    List<OrgMembershipView> listMembershipsForUser(UUID userId);

    record OrgMembershipView(
            UUID organizationId,
            String organizationName,
            String organizationSlug,
            String orgType,
            String roleCode,
            String roleName,
            List<String> permissions
    ) {}
}
