package com.tejasnirman.supplier;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/suppliers")
public class AdminSupplierReviewController {
    private final SupplierService supplierService;

    public AdminSupplierReviewController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public ApiResponse<List<SupplierDtos.SupplierSummaryView>> listSuppliers(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok(supplierService.listForAdminReview(user.userId(), status));
    }

    @GetMapping("/{supplierProfileId}")
    public ApiResponse<SupplierDtos.SupplierDetailView> getSupplierDetail(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID supplierProfileId
    ) {
        return ApiResponse.ok(supplierService.getDetailForAdmin(user.userId(), supplierProfileId));
    }

    @PostMapping("/{supplierProfileId}/claim-review")
    public ApiResponse<SupplierDtos.SupplierDetailView> claimReview(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID supplierProfileId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(supplierService.claimReview(
                user.userId(),
                user.email(),
                supplierProfileId,
                httpReq.getRemoteAddr()
        ));
    }

    @PostMapping("/{supplierProfileId}/decision")
    public ApiResponse<SupplierDtos.SupplierDetailView> submitDecision(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID supplierProfileId,
            @Valid @RequestBody SupplierDtos.ReviewDecisionRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(supplierService.submitReviewDecision(
                user.userId(),
                user.email(),
                supplierProfileId,
                req,
                httpReq.getRemoteAddr()
        ));
    }
}
