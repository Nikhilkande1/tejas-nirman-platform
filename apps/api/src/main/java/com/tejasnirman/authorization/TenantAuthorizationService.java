package com.tejasnirman.authorization;

import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TenantAuthorizationService {
    private final TenantAccessPort tenantAccessPort;

    public TenantAuthorizationService(TenantAccessPort tenantAccessPort) {
        this.tenantAccessPort = tenantAccessPort;
    }

    @Transactional(readOnly = true)
    public boolean hasMembership(UUID userId, UUID organizationId) {
        return tenantAccessPort.findActiveMembership(userId, organizationId).isPresent();
    }

    @Transactional(readOnly = true)
    public TenantAccessPort.MembershipGrant requireMembership(UUID userId, UUID organizationId) {
        return tenantAccessPort.findActiveMembership(userId, organizationId)
                .orElseThrow(() -> new DomainException(
                        ErrorCode.TENANT_ACCESS_DENIED,
                        "You do not belong to the requested organization"
                ));
    }

    @Transactional(readOnly = true)
    public TenantAccessPort.MembershipGrant requirePermission(UUID userId, UUID organizationId, String permissionCode) {
        TenantAccessPort.MembershipGrant grant = requireMembership(userId, organizationId);
        if (!grant.permissions().contains(permissionCode)) {
            throw new DomainException(
                    ErrorCode.PERMISSION_DENIED,
                    "Missing required permission: " + permissionCode
            );
        }
        return grant;
    }
}
