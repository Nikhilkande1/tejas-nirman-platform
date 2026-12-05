package com.tejasnirman.finance;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Home Loans & Finance Partners", description = "EMI calculation, partner categories, consent-backed loan enquiries & finance partner workbench")
public class FinanceController {
    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @PostMapping("/marketplace/emi-calculate")
    @Operation(summary = "Calculate indicative home loan EMI using reducing-balance formula")
    public ApiResponse<FinanceDtos.EmiCalculateResponse> calculateEmi(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody FinanceDtos.EmiCalculateRequest req
    ) {
        return ApiResponse.ok(financeService.calculateEmi(user != null ? user.userId() : null, req));
    }

    @GetMapping("/marketplace/finance-partners")
    @Operation(summary = "List authorized/demo finance partners and loan product categories")
    public ApiResponse<List<FinanceDtos.FinancePartnerView>> listFinancePartners(
            @RequestParam(required = false) String loanCategory
    ) {
        return ApiResponse.ok(financeService.listAuthorizedPartners(loanCategory));
    }

    @PostMapping("/marketplace/loan-enquiries")
    @Operation(summary = "Submit a consent-backed customer loan assistance enquiry")
    public ResponseEntity<ApiResponse<FinanceDtos.LoanEnquiryView>> submitLoanEnquiry(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody FinanceDtos.LoanEnquiryCreateRequest req,
            HttpServletRequest httpReq
    ) {
        var created = financeService.submitConsentBackedLoanEnquiry(
                user != null ? user.userId() : null,
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/marketplace/loan-enquiries/track")
    @Operation(summary = "Track loan enquiry status by reference code and applicant email")
    public ApiResponse<FinanceDtos.LoanEnquiryView> trackLoanEnquiry(
            @RequestParam String referenceCode,
            @RequestParam String email
    ) {
        return ApiResponse.ok(financeService.trackLoanEnquiry(referenceCode, email));
    }

    @GetMapping("/my/loan-enquiries")
    @Operation(summary = "List loan enquiries submitted by authenticated user")
    public ApiResponse<List<FinanceDtos.LoanEnquiryView>> listMyLoanEnquiries(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(financeService.listMyEnquiries(user.userId(), user.email()));
    }

    @GetMapping("/finance-partner/dashboard")
    @Operation(summary = "Finance partner tenant-isolated dashboard and enquiry inbox")
    public ApiResponse<FinanceDtos.FinanceDashboardView> getPartnerDashboard(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        return ApiResponse.ok(financeService.getPartnerDashboard(user.userId(), orgId));
    }

    @PatchMapping("/finance-partner/enquiries/{enquiryId}")
    @Operation(summary = "Finance partner update enquiry status, document requests & follow-up notes")
    public ApiResponse<FinanceDtos.LoanEnquiryView> updatePartnerEnquiry(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID enquiryId,
            @Valid @RequestBody FinanceDtos.LoanEnquiryUpdateRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(financeService.updatePartnerEnquiry(user.userId(), user.email(), enquiryId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/finance-partner/enquiries/{enquiryId}/assign")
    @Operation(summary = "Assign loan enquiry within finance partner organization")
    public ApiResponse<FinanceDtos.LoanEnquiryView> assignPartnerEnquiry(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID enquiryId,
            @Valid @RequestBody FinanceDtos.AssignLoanEnquiryRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(financeService.assignPartnerEnquiry(user.userId(), user.email(), enquiryId, req, httpReq.getRemoteAddr()));
    }
}
