package com.tejasnirman.fulfilment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class FulfilmentDtos {
    private FulfilmentDtos() {}

    public record DeliveryItemInput(
            @NotNull UUID purchaseOrderItemId,
            @NotNull @DecimalMin("0.0001") BigDecimal deliveredQty
    ) {}

    public record RecordDeliveryRequest(
            @NotBlank @Size(max = 64) String deliveryNoteNumber,
            @NotEmpty List<@Valid DeliveryItemInput> items
    ) {}

    public record InspectItemInput(
            @NotNull UUID deliveryItemId,
            @NotNull @DecimalMin("0.0000") BigDecimal acceptedQty,
            @NotNull @DecimalMin("0.0000") BigDecimal rejectedQty,
            @Size(max = 300) String rejectionReason
    ) {}

    public record InspectDeliveryRequest(
            @Size(max = 1000) String notes,
            @NotEmpty List<@Valid InspectItemInput> items
    ) {}

    public record DeliveryItemView(
            UUID id,
            UUID purchaseOrderItemId,
            String description,
            String uomCode,
            BigDecimal deliveredQty,
            BigDecimal acceptedQty,
            BigDecimal rejectedQty,
            String rejectionReason
    ) {}

    public record InspectionView(
            UUID id,
            UUID inspectorUserId,
            String status,
            String notes,
            OffsetDateTime inspectedAt
    ) {}

    public record DeliveryView(
            UUID id,
            UUID purchaseOrderId,
            String poNumber,
            String deliveryNoteNumber,
            OffsetDateTime receivedAt,
            String status,
            List<DeliveryItemView> items,
            InspectionView inspection
    ) {}

    public record SubmitInvoiceRequest(
            @NotBlank @Size(max = 64) String invoiceNumber,
            @NotNull LocalDate invoiceDate,
            @NotNull @DecimalMin("0.01") BigDecimal subtotalAmount,
            @NotNull @DecimalMin("0.00") BigDecimal taxAmount,
            UUID fileId
    ) {}

    public record SupplierInvoiceView(
            UUID id,
            UUID purchaseOrderId,
            String poNumber,
            UUID supplierProfileId,
            String supplierLegalName,
            String invoiceNumber,
            LocalDate invoiceDate,
            BigDecimal subtotalAmount,
            BigDecimal taxAmount,
            BigDecimal totalAmount,
            String reconciliationStatus,
            String reconciliationNotes,
            UUID fileId,
            OffsetDateTime createdAt
    ) {}
}
