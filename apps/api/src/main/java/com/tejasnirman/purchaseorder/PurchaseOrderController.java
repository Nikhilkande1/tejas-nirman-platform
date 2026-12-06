package com.tejasnirman.purchaseorder;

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
public class PurchaseOrderController {
    private final PurchaseOrderService poService;

    public PurchaseOrderController(PurchaseOrderService poService) {
        this.poService = poService;
    }

    @GetMapping("/orgs/{orgId}/purchase-orders")
    public ApiResponse<List<PurchaseOrderDtos.PurchaseOrderView>> listOrgPos(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(poService.listOrgPurchaseOrders(user.userId(), orgId));
    }

    @PostMapping("/orgs/{orgId}/purchase-orders")
    public ResponseEntity<ApiResponse<PurchaseOrderDtos.PurchaseOrderView>> createPo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody PurchaseOrderDtos.CreatePoFromQuotationRequest req,
            HttpServletRequest httpReq
    ) {
        var created = poService.createFromQuotation(
                user.userId(), user.email(), orgId, req.quotationId(), httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/orgs/{orgId}/purchase-orders/{poId}/submit-for-approval")
    public ApiResponse<PurchaseOrderDtos.PurchaseOrderView> submitForApproval(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID poId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(poService.submitForApproval(
                user.userId(), user.email(), orgId, poId, httpReq.getRemoteAddr()
        ));
    }

    @GetMapping("/orgs/{orgId}/approvals")
    public ApiResponse<List<PurchaseOrderDtos.ApprovalRequestView>> listApprovals(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(poService.listApprovalRequests(user.userId(), orgId));
    }

    @GetMapping("/orgs/{orgId}/approval-workflows")
    public ApiResponse<List<PurchaseOrderDtos.ApprovalWorkflowView>> listWorkflows(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(poService.listApprovalWorkflows(user.userId(), orgId));
    }

    @PostMapping("/orgs/{orgId}/approval-workflows")
    public ResponseEntity<ApiResponse<PurchaseOrderDtos.ApprovalWorkflowView>> createWorkflow(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody PurchaseOrderDtos.CreateApprovalWorkflowRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                poService.createApprovalWorkflow(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr())
        ));
    }

    @PostMapping("/orgs/{orgId}/approvals/{approvalRequestId}/decide")
    public ApiResponse<PurchaseOrderDtos.ApprovalRequestView> decideApproval(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID approvalRequestId,
            @Valid @RequestBody PurchaseOrderDtos.ApprovalDecisionRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(poService.decideApproval(
                user.userId(), user.email(), orgId, approvalRequestId, req, httpReq.getRemoteAddr()
        ));
    }

    @PostMapping("/orgs/{orgId}/purchase-orders/{poId}/issue")
    public ApiResponse<PurchaseOrderDtos.PurchaseOrderView> issuePo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID poId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(poService.issuePurchaseOrder(
                user.userId(), user.email(), orgId, poId, httpReq.getRemoteAddr()
        ));
    }

    @PostMapping("/orgs/{orgId}/purchase-orders/{poId}/revise")
    public ApiResponse<PurchaseOrderDtos.PurchaseOrderView> revisePo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID poId,
            @Valid @RequestBody PurchaseOrderDtos.RevisePoRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(poService.revisePurchaseOrder(
                user.userId(), user.email(), orgId, poId, req, httpReq.getRemoteAddr()
        ));
    }

    @GetMapping("/supplier/orders")
    public ApiResponse<List<PurchaseOrderDtos.PurchaseOrderView>> listSupplierOrders(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        UUID resolved = orgId != null ? orgId : user.activeOrganizationId();
        if (resolved == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Active organization context is required");
        }
        return ApiResponse.ok(poService.listSupplierPurchaseOrders(user.userId(), resolved));
    }
}
