package com.tejasnirman.procurement;

import com.tejasnirman.authorization.AuthenticatedUser;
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
public class ProcurementController {
    private final ProcurementService procurementService;

    public ProcurementController(ProcurementService procurementService) {
        this.procurementService = procurementService;
    }

    @GetMapping("/boqs")
    public ApiResponse<List<ProcurementDtos.BoqView>> listBoqs(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @RequestParam(required = false) UUID projectId
    ) {
        return ApiResponse.ok(procurementService.listBoqs(user.userId(), orgId, projectId));
    }

    @PostMapping("/projects/{projectId}/boqs")
    public ResponseEntity<ApiResponse<ProcurementDtos.BoqView>> createBoq(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody ProcurementDtos.CreateBoqRequest req,
            HttpServletRequest httpReq
    ) {
        var created = procurementService.createBoq(
                user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/boqs/{boqId}/items/{itemId}")
    public ApiResponse<ProcurementDtos.BoqItemView> updateBoqItem(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID boqId,
            @PathVariable UUID itemId,
            @Valid @RequestBody ProcurementDtos.UpdateBoqItemRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(procurementService.updateBoqItem(
                user.userId(), user.email(), orgId, boqId, itemId, req, httpReq.getRemoteAddr()
        ));
    }

    @PostMapping("/boqs/{boqId}/lock")
    public ApiResponse<ProcurementDtos.BoqView> lockBoq(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID boqId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(procurementService.lockBoq(user.userId(), user.email(), orgId, boqId, httpReq.getRemoteAddr()));
    }

    @GetMapping("/rfqs")
    public ApiResponse<List<ProcurementDtos.RfqView>> listRfqs(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(procurementService.listRfqs(user.userId(), orgId));
    }

    @PostMapping("/rfqs")
    public ResponseEntity<ApiResponse<ProcurementDtos.RfqView>> createRfq(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProcurementDtos.CreateRfqRequest req,
            HttpServletRequest httpReq
    ) {
        var created = procurementService.createRfq(
                user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }
}
