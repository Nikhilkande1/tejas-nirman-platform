package com.tejasnirman.quotation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class QuotationDtos {
    private QuotationDtos() {}

    public record QuotationItemInput(
            @NotNull UUID rfqItemId,
            UUID productVariantId,
            @NotNull @DecimalMin("0.01") BigDecimal unitPrice,
            @NotNull @DecimalMin("0.00") @DecimalMax("28.00") BigDecimal taxRate,
            @NotNull @DecimalMin("0.0001") BigDecimal quotedQty,
            @Size(max = 300) String remarks
    ) {}

    public record SubmitQuotationRequest(
            @NotNull LocalDate validUntil,
            @Min(1) @Max(365) int leadTimeDays,
            @NotNull @DecimalMin("0.00") BigDecimal shippingAmount,
            @NotEmpty List<@Valid QuotationItemInput> items
    ) {}

    public record QuotationItemView(
            UUID id,
            UUID rfqItemId,
            String description,
            String uomCode,
            UUID productVariantId,
            BigDecimal unitPrice,
            BigDecimal taxRate,
            BigDecimal quotedQty,
            BigDecimal lineTotal,
            String remarks
    ) {}

    public record QuotationView(
            UUID id,
            UUID rfqId,
            String rfqNumber,
            String rfqTitle,
            UUID supplierProfileId,
            String supplierLegalName,
            String quoteNumber,
            LocalDate validUntil,
            int leadTimeDays,
            BigDecimal subtotalAmount,
            BigDecimal taxAmount,
            BigDecimal shippingAmount,
            BigDecimal totalAmount,
            String status,
            OffsetDateTime submittedAt,
            List<QuotationItemView> items,
            BigDecimal availableStockQty,
            int fulfilmentScore,
            int weightedScore,
            String recommendationTag
    ) {}
}
