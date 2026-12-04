package com.tejasnirman.authorization;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RoleService {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;

    public RoleService(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService
    ) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<RoleDtos.PermissionResponse> listAllPermissions(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "role:read");
        return permissionRepository.findAllByOrderByModuleAscCodeAsc()
                .stream()
                .map(RoleDtos.PermissionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoleDtos.RoleResponse> listOrganizationRoles(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "role:read");
        return roleRepository.findAvailableForOrganization(orgId)
                .stream()
                .map(RoleDtos.RoleResponse::from)
                .toList();
    }

    @Transactional
    public RoleDtos.RoleResponse createCustomRole(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            RoleDtos.CreateRoleRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "role:manage");
        String code = req.code().trim().toUpperCase();
        if (roleRepository.existsByOrganizationIdAndCode(orgId, code)
                || roleRepository.findByOrganizationIdIsNullAndCode(code).isPresent()) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Role code already exists: " + code);
        }

        List<PermissionEntity> permissions = resolvePermissions(req.permissionCodes());
        RoleEntity role = new RoleEntity();
        role.setId(UUID.randomUUID());
        role.setOrganizationId(orgId);
        role.setScope("ORGANIZATION");
        role.setCode(code);
        role.setName(req.name().trim());
        role.setDescription(req.description() != null ? req.description().trim() : null);
        role.setSystemRole(false);
        role.setCreatedAt(OffsetDateTime.now());
        role.setPermissions(new HashSet<>(permissions));
        roleRepository.save(role);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "ROLE_CREATED",
                "ROLE",
                role.getId().toString(),
                ipAddress,
                Map.of("code", code, "permissionCount", permissions.size())
        );

        return RoleDtos.RoleResponse.from(role);
    }

    @Transactional
    public RoleDtos.RoleResponse updateCustomRolePermissions(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID roleId,
            RoleDtos.UpdateRolePermissionsRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "role:manage");
        RoleEntity role = roleRepository.findByIdAndOrganizationId(roleId, orgId)
                .orElseThrow(() -> new DomainException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Custom organization role not found (system roles cannot be modified)"
                ));

        List<PermissionEntity> permissions = resolvePermissions(req.permissionCodes());
        role.setPermissions(new HashSet<>(permissions));
        roleRepository.save(role);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "ROLE_PERMISSIONS_UPDATED",
                "ROLE",
                role.getId().toString(),
                ipAddress,
                Map.of("code", role.getCode(), "permissions", req.permissionCodes())
        );
        return RoleDtos.RoleResponse.from(role);
    }

    private List<PermissionEntity> resolvePermissions(List<String> codes) {
        List<PermissionEntity> found = permissionRepository.findByCodeIn(codes);
        if (found.size() != new HashSet<>(codes).size()) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "One or more permission codes are invalid");
        }
        return found;
    }
}
