package com.tejasnirman.supplier;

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
@RequestMapping("/api/v1")
public class SupplierOnboardingController {
    private final SupplierService supplierService;

    public SupplierOnboardingController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping("/suppliers/approved")
    public ApiResponse<List<SupplierDtos.SupplierSummaryView>> listApprovedSuppliers() {
        return ApiResponse.ok(supplierService.listApprovedSuppliers());
    }

    @GetMapping("/supplier/profile")
    public ApiResponse<SupplierDtos.SupplierDetailView> getMySupplierProfile(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        UUID resolvedOrg = resolveOrg(user, orgId);
        return ApiResponse.ok(supplierService.getMySupplierDetail(user.userId(), resolvedOrg));
    }

    @PutMapping("/supplier/profile")
    public ApiResponse<SupplierDtos.SupplierDetailView> upsertMySupplierProfile(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody SupplierDtos.UpsertSupplierProfileRequest req,
            HttpServletRequest httpReq
    ) {
        UUID resolvedOrg = resolveOrg(user, orgId);
        return ApiResponse.ok(supplierService.upsertProfile(
                user.userId(),
                user.email(),
                resolvedOrg,
                req,
                httpReq.getRemoteAddr()
        ));
    }

    @PostMapping("/supplier/documents")
    public ResponseEntity<ApiResponse<SupplierDtos.SupplierDocumentView>> attachDocument(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody SupplierDtos.AttachSupplierDocumentRequest req,
            HttpServletRequest httpReq
    ) {
        UUID resolvedOrg = resolveOrg(user, orgId);
        var saved = supplierService.attachDocument(
                user.userId(),
                user.email(),
                resolvedOrg,
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(saved));
    }

    @PostMapping("/supplier/submit")
    public ApiResponse<SupplierDtos.SupplierDetailView> submitApplication(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody(required = false) SupplierDtos.SubmitApplicationRequest req,
            HttpServletRequest httpReq
    ) {
        UUID resolvedOrg = resolveOrg(user, orgId);
        return ApiResponse.ok(supplierService.submitApplication(
                user.userId(),
                user.email(),
                resolvedOrg,
                req,
                httpReq.getRemoteAddr()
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
