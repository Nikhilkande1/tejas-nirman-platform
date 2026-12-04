package com.tejasnirman.audit;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.shared.ApiResponse;
import com.tejasnirman.shared.PageMeta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/audit-events")
public class AuditController {
    private final AuditService auditService;
    private final TenantAuthorizationService tenantAuthorizationService;

    public AuditController(AuditService auditService, TenantAuthorizationService tenantAuthorizationService) {
        this.auditService = auditService;
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

    @GetMapping
    public ApiResponse<List<AuditEventDto>> listAuditEvents(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        tenantAuthorizationService.requirePermission(user.userId(), orgId, "audit:read");
        int boundedSize = Math.min(Math.max(size, 1), 100);
        int boundedPage = Math.max(page, 0);
        Page<AuditEventDto> result = auditService.listByOrganization(orgId, PageRequest.of(boundedPage, boundedSize));
        return ApiResponse.ok(
                result.getContent(),
                new PageMeta(result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages())
        );
    }
}
