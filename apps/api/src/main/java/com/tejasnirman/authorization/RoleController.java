package com.tejasnirman.authorization;

import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}")
public class RoleController {
    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/permissions")
    public ApiResponse<List<RoleDtos.PermissionResponse>> listPermissions(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(roleService.listAllPermissions(user.userId(), orgId));
    }

    @GetMapping("/roles")
    public ApiResponse<List<RoleDtos.RoleResponse>> listRoles(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(roleService.listOrganizationRoles(user.userId(), orgId));
    }

    @PostMapping("/roles")
    public ResponseEntity<ApiResponse<RoleDtos.RoleResponse>> createRole(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody RoleDtos.CreateRoleRequest req,
            HttpServletRequest httpReq
    ) {
        RoleDtos.RoleResponse created = roleService.createCustomRole(
                user.userId(),
                user.email(),
                orgId,
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PutMapping("/roles/{roleId}/permissions")
    public ApiResponse<RoleDtos.RoleResponse> updateRolePermissions(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID roleId,
            @Valid @RequestBody RoleDtos.UpdateRolePermissionsRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(roleService.updateCustomRolePermissions(
                user.userId(),
                user.email(),
                orgId,
                roleId,
                req,
                httpReq.getRemoteAddr()
        ));
    }
}
