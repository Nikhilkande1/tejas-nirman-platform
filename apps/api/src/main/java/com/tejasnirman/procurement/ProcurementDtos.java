package com.tejasnirman.procurement;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ProcurementDtos {
    private ProcurementDtos() {}

    public record BoqItemInput(
            @NotBlank @Size(max = 40) String itemCode,
            @NotBlank @Size(min = 2, max = 300) String description,
            @NotNull UUID categoryId,
            @NotBlank String uomCode,
            @NotNull @DecimalMin("0.0001") BigDecimal estimatedQty,
            @NotNull @DecimalMin("0.00") @DecimalMax("50.00") BigDecimal wastagePercent,
            @NotNull @DecimalMin("0.01") BigDecimal targetUnitRate
    ) {}

    public record BoqSectionInput(
            @NotBlank @Size(max = 32) String code,
            @NotBlank @Size(min = 2, max = 160) String title,
            @NotEmpty List<@Valid BoqItemInput> items
    ) {}

    public record CreateBoqRequest(
            @NotBlank @Size(min = 2, max = 180) String title,
            @Size(max = 1000) String notes,
            @NotEmpty List<@Valid BoqSectionInput> sections
    ) {}

    public record UpdateBoqItemRequest(
            @NotNull @DecimalMin("0.0001") BigDecimal estimatedQty,
            @NotNull @DecimalMin("0.00") @DecimalMax("50.00") BigDecimal wastagePercent,
            @NotNull @DecimalMin("0.01") BigDecimal targetUnitRate
    ) {}

    public record BoqItemView(
            UUID id,
            String itemCode,
            String description,
            UUID categoryId,
            String categoryName,
            String uomCode,
            BigDecimal estimatedQty,
            BigDecimal wastagePercent,
            BigDecimal targetUnitRate,
            boolean isEstimate,
            String sourceComponentKey,
            UUID mappedProductId
    ) {}

    public record BoqSectionView(
            UUID id,
            String code,
            String title,
            int sortOrder,
            List<BoqItemView> items
    ) {}

    public record BoqView(
            UUID id,
            UUID projectId,
            String projectName,
            String title,
            int versionNumber,
            String status,
            String notes,
            long version,
            OffsetDateTime createdAt,
            UUID sourceDesignId,
            Integer sourceDesignVersionNumber,
            List<BoqSectionView> sections
    ) {}

    public record CreateRfqRequest(
            @NotNull UUID projectId,
            @NotNull UUID boqId,
            @NotBlank @Size(min = 2, max = 180) String title,
            @NotNull OffsetDateTime submissionDeadline,
            @NotEmpty List<UUID> boqItemIds,
            @NotEmpty List<UUID> supplierProfileIds
    ) {}

    public record RfqItemView(
            UUID id,
            UUID boqItemId,
            String description,
            String uomCode,
            BigDecimal requestedQty
    ) {}

    public record RfqInvitationView(
            UUID id,
            UUID supplierProfileId,
            String supplierLegalName,
            String status,
            OffsetDateTime invitedAt,
            OffsetDateTime respondedAt
    ) {}

    public record AddBoqItemRequest(
            @NotBlank @Size(max = 32) String sectionCode,
            @NotBlank @Size(min = 2, max = 160) String sectionTitle,
            @NotBlank @Size(max = 40) String itemCode,
            @NotBlank @Size(min = 2, max = 300) String description,
            @NotNull UUID categoryId,
            @NotBlank String uomCode,
            @NotNull @DecimalMin("0.0001") BigDecimal estimatedQty,
            @NotNull @DecimalMin("0.00") @DecimalMax("50.00") BigDecimal wastagePercent,
            @NotNull @DecimalMin("0.01") BigDecimal targetUnitRate
    ) {}

    public record QuantityLedgerRow(
            UUID boqId,
            String boqTitle,
            String boqStatus,
            UUID boqItemId,
            String itemCode,
            String description,
            String uomCode,
            BigDecimal estimatedQty,
            BigDecimal approvedQty,
            BigDecimal orderedQty,
            BigDecimal deliveredQty,
            BigDecimal consumedQty,
            BigDecimal wastedQty,
            BigDecimal remainingQty,
            BigDecimal targetUnitRate
    ) {}

    public record RfqView(
            UUID id,
            UUID projectId,
            String projectName,
            UUID boqId,
            String rfqNumber,
            String title,
            OffsetDateTime submissionDeadline,
            String status,
            OffsetDateTime createdAt,
            List<RfqItemView> items,
            List<RfqInvitationView> invitations
    ) {}
}
