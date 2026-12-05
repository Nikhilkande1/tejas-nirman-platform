package com.tejasnirman.projectcontrol;

import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.authorization.TenantAccessPort;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
public class ProjectControlAuthSupport {
    private static final Set<String> OWNER_ROLES = Set.of("ORG_OWNER", "PROJECT_DIRECTOR");

    private final TenantAuthorizationService tenantAuth;
    private final PlatformAuthorizationService platformAuth;

    public ProjectControlAuthSupport(
            TenantAuthorizationService tenantAuth,
            PlatformAuthorizationService platformAuth
    ) {
        this.tenantAuth = tenantAuth;
        this.platformAuth = platformAuth;
    }

    public TenantAccessPort.MembershipGrant requireReadAccess(UUID userId, UUID orgId) {
        if (platformAuth.hasAnyRole(userId, "PLATFORM_ADMIN")) {
            return tenantAuth.hasMembership(userId, orgId)
                    ? tenantAuth.requireMembership(userId, orgId)
                    : null;
        }
        return tenantAuth.requirePermission(userId, orgId, "project_control:read");
    }

    public TenantAccessPort.MembershipGrant requireManageAccess(UUID userId, UUID orgId) {
        if (platformAuth.hasAnyRole(userId, "PLATFORM_ADMIN")) {
            return tenantAuth.hasMembership(userId, orgId)
                    ? tenantAuth.requireMembership(userId, orgId)
                    : null;
        }
        return tenantAuth.requirePermission(userId, orgId, "project_control:manage");
    }

    public boolean canOverrideCompletionGate(UUID userId, UUID orgId) {
        if (platformAuth.hasAnyRole(userId, "PLATFORM_ADMIN")) {
            return true;
        }
        TenantAccessPort.MembershipGrant grant = tenantAuth.requirePermission(userId, orgId, "project_control:manage");
        return OWNER_ROLES.contains(grant.roleCode());
    }

    public void requireProjectBelongsToOrg(ImplProjectEntity project, UUID orgId) {
        if (!project.getOrganizationId().equals(orgId)) {
            throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Project Control workspace does not belong to organization");
        }
    }
}
