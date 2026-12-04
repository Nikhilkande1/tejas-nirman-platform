package com.tejasnirman.fulfilment;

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
public class FulfilmentController {
    private final FulfilmentService fulfilmentService;

    public FulfilmentController(FulfilmentService fulfilmentService) {
        this.fulfilmentService = fulfilmentService;
    }

    @GetMapping("/orgs/{orgId}/deliveries")
    public ApiResponse<List<FulfilmentDtos.DeliveryView>> listDeliveries(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(fulfilmentService.listOrgDeliveries(user.userId(), orgId));
    }

    @PostMapping("/orgs/{orgId}/purchase-orders/{poId}/deliveries")
    public ResponseEntity<ApiResponse<FulfilmentDtos.DeliveryView>> recordDelivery(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID poId,
            @Valid @RequestBody FulfilmentDtos.RecordDeliveryRequest req,
            HttpServletRequest httpReq
    ) {
        var created = fulfilmentService.recordDelivery(
                user.userId(), user.email(), orgId, poId, req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/orgs/{orgId}/deliveries/{deliveryId}/inspect")
    public ApiResponse<FulfilmentDtos.DeliveryView> inspectDelivery(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID deliveryId,
            @Valid @RequestBody FulfilmentDtos.InspectDeliveryRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(fulfilmentService.inspectDelivery(
                user.userId(), user.email(), orgId, deliveryId, req, httpReq.getRemoteAddr()
        ));
    }

    @GetMapping("/orgs/{orgId}/invoices")
    public ApiResponse<List<FulfilmentDtos.SupplierInvoiceView>> listOrgInvoices(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(fulfilmentService.listOrgInvoices(user.userId(), orgId));
    }

    @PostMapping("/orgs/{orgId}/invoices/{invoiceId}/reconcile")
    public ApiResponse<FulfilmentDtos.SupplierInvoiceView> reconcileInvoice(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID invoiceId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(fulfilmentService.reconcileInvoice(
                user.userId(), user.email(), orgId, invoiceId, httpReq.getRemoteAddr()
        ));
    }

    @GetMapping("/supplier/invoices")
    public ApiResponse<List<FulfilmentDtos.SupplierInvoiceView>> listSupplierInvoices(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        UUID resolved = orgId != null ? orgId : user.activeOrganizationId();
        if (resolved == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Active organization context is required");
        }
        return ApiResponse.ok(fulfilmentService.listSupplierInvoices(user.userId(), resolved));
    }

    @PostMapping("/supplier/orders/{poId}/invoices")
    public ResponseEntity<ApiResponse<FulfilmentDtos.SupplierInvoiceView>> submitInvoice(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID poId,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody FulfilmentDtos.SubmitInvoiceRequest req,
            HttpServletRequest httpReq
    ) {
        UUID resolved = orgId != null ? orgId : user.activeOrganizationId();
        if (resolved == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Active organization context is required");
        }
        var created = fulfilmentService.submitSupplierInvoice(
                user.userId(), user.email(), resolved, poId, req, httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }
}
