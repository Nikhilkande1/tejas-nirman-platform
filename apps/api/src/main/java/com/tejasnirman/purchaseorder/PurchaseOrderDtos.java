package com.tejasnirman.purchaseorder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class PurchaseOrderDtos {
    private PurchaseOrderDtos() {}

    public record CreatePoFromQuotationRequest(
            @NotNull UUID quotationId
    ) {}

    public record ApprovalDecisionRequest(
            @NotBlank @Pattern(regexp = "^(APPROVE|REJECT)$") String decision,
            @Size(max = 1000) String comments,
            UUID delegatedFromUserId
    ) {}

    public record RevisePoItemInput(
            @NotNull UUID poItemId,
            @NotNull @DecimalMin("0.0001") BigDecimal orderedQty,
            @NotNull @DecimalMin("0.01") BigDecimal unitPrice
    ) {}

    public record RevisePoRequest(
            @NotEmpty List<@Valid RevisePoItemInput> items,
            @NotNull @DecimalMin("0.00") BigDecimal shippingAmount,
            @Size(max = 500) String reason
    ) {}

    public record PoItemView(
            UUID id,
            UUID boqItemId,
            UUID productVariantId,
            String description,
            String uomCode,
            BigDecimal orderedQty,
            BigDecimal receivedQty,
            BigDecimal rejectedQty,
            BigDecimal unitPrice,
            BigDecimal taxRate,
            BigDecimal lineTotal
    ) {}

    public record ApprovalStepView(
            UUID id,
            int stepOrder,
            UUID approverUserId,
            UUID delegatedFromUserId,
            String decision,
            String comments,
            OffsetDateTime decidedAt
    ) {}

    public record ApprovalRequestView(
            UUID id,
            String resourceType,
            UUID resourceId,
            BigDecimal amount,
            String status,
            OffsetDateTime createdAt,
            OffsetDateTime decidedAt,
            List<ApprovalStepView> steps
    ) {}

    public record ApprovalWorkflowView(
            UUID id,
            String name,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            String requiredPermission,
            boolean active
    ) {}

    public record CreateApprovalWorkflowRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @NotNull @DecimalMin("0.00") BigDecimal minAmount,
            @DecimalMin("0.01") BigDecimal maxAmount,
            @NotBlank @Size(max = 80) String requiredPermission
    ) {}

    public record PurchaseOrderView(
            UUID id,
            UUID organizationId,
            UUID projectId,
            String projectName,
            UUID quotationId,
            UUID supplierProfileId,
            String supplierLegalName,
            String poNumber,
            int revisionNumber,
            UUID approvalRequestId,
            String approvalStatus,
            String status,
            BigDecimal subtotalAmount,
            BigDecimal taxAmount,
            BigDecimal shippingAmount,
            BigDecimal totalAmount,
            OffsetDateTime issuedAt,
            OffsetDateTime createdAt,
            List<PoItemView> items
    ) {}
}
