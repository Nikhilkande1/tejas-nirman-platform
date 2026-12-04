package com.tejasnirman.design;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.procurement.ProcurementDtos;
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
@RequestMapping("/api/v1/orgs/{orgId}/designs")
public class DesignController {
    private final DesignService designService;
    private final DesignBoqSyncService syncService;

    public DesignController(DesignService designService, DesignBoqSyncService syncService) {
        this.designService = designService;
        this.syncService = syncService;
    }

    @GetMapping
    public ApiResponse<List<DesignDtos.DesignSummaryView>> listDesigns(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(designService.listDesigns(user.userId(), orgId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DesignDtos.DesignDetailView>> createDesign(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody DesignDtos.CreateDesignRequest req,
            HttpServletRequest httpReq
    ) {
        var created = designService.createDesign(
                user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/{designId}")
    public ApiResponse<DesignDtos.DesignDetailView> getDesign(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID designId
    ) {
        return ApiResponse.ok(designService.getDesign(user.userId(), orgId, designId));
    }

    @PutMapping("/{designId}")
    public ApiResponse<DesignDtos.DesignDetailView> saveDesign(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID designId,
            @Valid @RequestBody DesignDtos.SaveDesignPayload payload,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(designService.saveDesign(
                user.userId(), user.email(), orgId, designId, payload, httpReq.getRemoteAddr()
        ));
    }

    @PostMapping("/{designId}/versions")
    public ResponseEntity<ApiResponse<DesignDtos.DesignVersionSummary>> createVersion(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID designId,
            @Valid @RequestBody DesignDtos.CreateVersionRequest req,
            HttpServletRequest httpReq
    ) {
        var created = designService.createVersionSnapshot(
                user.userId(), user.email(), orgId, designId, req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/{designId}/versions/{versionId}/restore")
    public ApiResponse<DesignDtos.DesignDetailView> restoreVersion(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID designId,
            @PathVariable UUID versionId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(designService.restoreVersion(
                user.userId(), user.email(), orgId, designId, versionId, httpReq.getRemoteAddr()
        ));
    }

    @GetMapping("/{designId}/boq-sync-history")
    public ApiResponse<List<DesignDtos.DesignBoqSyncLogView>> listBoqSyncHistory(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID designId
    ) {
        return ApiResponse.ok(syncService.listSyncHistory(user.userId(), orgId, designId));
    }

    @PostMapping("/{designId}/boq-sync")
    public ApiResponse<ProcurementDtos.BoqView> syncToBoq(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID designId,
            @Valid @RequestBody DesignDtos.SyncDesignToBoqRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(syncService.syncDesignToBoq(
                user.userId(), user.email(), orgId, designId, req, httpReq.getRemoteAddr()
        ));
    }
}
