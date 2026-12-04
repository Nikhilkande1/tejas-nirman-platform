package com.tejasnirman.inventory;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/supplier")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/warehouses")
    public ApiResponse<List<InventoryService.WarehouseView>> listWarehouses(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        return ApiResponse.ok(inventoryService.listWarehouses(user.userId(), resolveOrg(user, orgId)));
    }

    @PostMapping("/warehouses")
    public ResponseEntity<ApiResponse<InventoryService.WarehouseView>> createWarehouse(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody InventoryService.CreateWarehouseRequest req,
            HttpServletRequest httpReq
    ) {
        var created = inventoryService.createWarehouse(
                user.userId(), user.email(), resolveOrg(user, orgId), req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/inventory")
    public ApiResponse<List<InventoryService.InventoryBalanceView>> listInventory(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        return ApiResponse.ok(inventoryService.listInventory(user.userId(), resolveOrg(user, orgId)));
    }

    @PutMapping("/inventory")
    public ApiResponse<InventoryService.InventoryBalanceView> upsertInventory(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody InventoryService.UpsertInventoryRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(inventoryService.upsertInventory(
                user.userId(), user.email(), resolveOrg(user, orgId), req, httpReq.getRemoteAddr()
        ));
    }

    private UUID resolveOrg(AuthenticatedUser user, UUID orgId) {
        UUID resolved = orgId != null ? orgId : user.activeOrganizationId();
        if (resolved == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Active organization context is required");
        }
        return resolved;
    }
}
