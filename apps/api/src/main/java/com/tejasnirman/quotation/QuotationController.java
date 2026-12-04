package com.tejasnirman.quotation;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.procurement.ProcurementDtos;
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
public class QuotationController {
    private final QuotationService quotationService;

    public QuotationController(QuotationService quotationService) {
        this.quotationService = quotationService;
    }

    @GetMapping("/supplier/rfqs")
    public ApiResponse<List<ProcurementDtos.RfqView>> listSupplierRfqs(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        return ApiResponse.ok(quotationService.listInvitedRfqsForSupplier(user.userId(), resolveOrg(user, orgId)));
    }

    @GetMapping("/supplier/quotations")
    public ApiResponse<List<QuotationDtos.QuotationView>> listSupplierQuotations(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        return ApiResponse.ok(quotationService.listSupplierQuotations(user.userId(), resolveOrg(user, orgId)));
    }

    @PostMapping("/supplier/rfqs/{rfqId}/quotations")
    public ResponseEntity<ApiResponse<QuotationDtos.QuotationView>> submitQuotation(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID rfqId,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody QuotationDtos.SubmitQuotationRequest req,
            HttpServletRequest httpReq
    ) {
        var created = quotationService.submitQuotation(
                user.userId(), user.email(), resolveOrg(user, orgId), rfqId, req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/orgs/{orgId}/rfqs/{rfqId}/compare")
    public ApiResponse<List<QuotationDtos.QuotationView>> compareQuotations(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID rfqId
    ) {
        return ApiResponse.ok(quotationService.compareQuotationsForRfq(user.userId(), orgId, rfqId));
    }

    @GetMapping("/orgs/{orgId}/quotations")
    public ApiResponse<List<QuotationDtos.QuotationView>> listOrgQuotations(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(quotationService.listOrgQuotations(user.userId(), orgId));
    }

    private UUID resolveOrg(AuthenticatedUser user, UUID orgId) {
        UUID resolved = orgId != null ? orgId : user.activeOrganizationId();
        if (resolved == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Active organization context is required");
        }
        return resolved;
    }
}
