package com.tejasnirman.authorization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public final class RoleDtos {
    private RoleDtos() {}

    public record PermissionResponse(
            UUID id,
            String code,
            String module,
            String description
    ) {
        public static PermissionResponse from(PermissionEntity p) {
            return new PermissionResponse(p.getId(), p.getCode(), p.getModule(), p.getDescription());
        }
    }

    public record RoleResponse(
            UUID id,
            String scope,
            String code,
            String name,
            String description,
            boolean isSystem,
            List<String> permissions
    ) {
        public static RoleResponse from(RoleEntity r) {
            List<String> perms = r.getPermissions().stream()
                    .map(PermissionEntity::getCode)
                    .sorted()
                    .toList();
            return new RoleResponse(r.getId(), r.getScope(), r.getCode(), r.getName(), r.getDescription(), r.isSystemRole(), perms);
        }
    }

    public record CreateRoleRequest(
            @NotBlank
            @Pattern(regexp = "^[A-Z][A-Z0-9_]{2,40}$", message = "Role code must be uppercase alphanumeric/underscore (3-41 chars)")
            String code,
            @NotBlank @Size(min = 2, max = 80)
            String name,
            @Size(max = 250)
            String description,
            @NotEmpty
            List<String> permissionCodes
    ) {}

    public record UpdateRolePermissionsRequest(
            @NotEmpty
            List<String> permissionCodes
    ) {}
}
