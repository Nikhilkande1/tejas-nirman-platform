package com.tejasnirman.services;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ServiceCatalogDtos {
    private ServiceCatalogDtos() {}

    public record ServiceCategoryView(
            UUID id,
            String code,
            String slug,
            String name,
            String description,
            String imageUrl,
            String iconKey,
            String vastuZone,
            String vedicArcheologyNote,
            String costBucket,
            int sortOrder,
            boolean featured,
            boolean sampleData,
            long serviceCount
    ) {}

    public record ServiceSubcategoryView(
            UUID id,
            String slug,
            String name,
            String description,
            String imageUrl
    ) {}

    public record ServiceSummaryView(
            UUID id,
            UUID categoryId,
            String categoryCode,
            String categorySlug,
            String categoryName,
            String costBucket,
            String slug,
            String name,
            String shortDescription,
            String imageUrl,
            String serviceTier,
            String vastuGuidance,
            boolean installationAvailable,
            String estimatedDurationLabel,
            BigDecimal indicativePriceMinInr,
            BigDecimal indicativePriceMaxInr,
            String priceUnitLabel,
            boolean priceVisible,
            boolean featured,
            boolean sampleData
    ) {}

    public record ServiceCategoryDetailView(
            ServiceCategoryView category,
            List<ServiceSubcategoryView> subcategories,
            List<ServiceSummaryView> services
    ) {}

    public record ServiceVariantView(
            UUID id,
            String variantName,
            String sizeSpec,
            String specificationsJson,
            BigDecimal indicativePriceInr,
            String unitCode,
            boolean sampleData
    ) {}

    public record ServiceBomTemplateView(
            UUID id,
            String itemCode,
            String materialName,
            String workCategory,
            String unitCode,
            String formulaExpression,
            BigDecimal defaultQtyPerUnit,
            BigDecimal defaultWastagePercent,
            BigDecimal defaultMaterialRateInr,
            BigDecimal defaultLabourRateInr,
            BigDecimal defaultInstallationChargeInr
    ) {}

    public record ServiceSupplierOfferView(
            UUID id,
            UUID supplierProfileId,
            UUID businessProfileId,
            String supplierDisplayName,
            String brandName,
            String manufacturerName,
            String serviceCity,
            BigDecimal unitPriceInr,
            BigDecimal installationChargeInr,
            BigDecimal deliveryChargeInr,
            BigDecimal gstRate,
            BigDecimal estimatedLandedCostInr,
            int leadTimeDays,
            int warrantyYears,
            boolean sampleData,
            boolean verified
    ) {}

    public record ServiceReviewView(
            UUID id,
            String reviewerName,
            int rating,
            String comment,
            String approvalStatus,
            boolean verifiedCompletion,
            OffsetDateTime createdAt
    ) {}

    public record ServiceDetailView(
            ServiceSummaryView service,
            ServiceCategoryView category,
            String detailedDescription,
            String vedicArcheologyFactor,
            String warrantySummary,
            String maintenanceRequirements,
            List<String> galleryImages,
            List<ServiceVariantView> variants,
            List<ServiceBomTemplateView> bomTemplates,
            List<ServiceSupplierOfferView> supplierOffers,
            List<ServiceReviewView> reviews
    ) {}

    public record CreateServiceEnquiryRequest(
            UUID projectId,
            @NotBlank @Size(min = 2, max = 140) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10-digit Indian mobile number") String phone,
            @NotBlank @Size(min = 2, max = 80) String cityName,
            LocalDate preferredVisitDate,
            @NotBlank @Pattern(regexp = "^(QUOTATION_REQUEST|SITE_VISIT|CONSULTATION|BOOKING_REQUEST)$") String enquiryKind,
            String configuredOptionsJson,
            @Size(max = 2000) String notes
    ) {}

    public record ServiceEnquiryView(
            UUID id,
            String referenceCode,
            UUID serviceId,
            String serviceName,
            UUID projectId,
            String fullName,
            String email,
            String phone,
            String cityName,
            LocalDate preferredVisitDate,
            String enquiryKind,
            String status,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {}

    public record AddProjectServiceSelectionRequest(
            @NotNull UUID serviceId,
            UUID serviceVariantId,
            UUID selectedSupplierId,
            @NotNull @DecimalMin("0.01") BigDecimal quantity,
            String configuredDimensionsJson,
            @Size(max = 1000) String notes
    ) {}

    public record ProjectServiceSelectionView(
            UUID id,
            UUID projectId,
            UUID serviceId,
            String serviceSlug,
            String serviceName,
            String categoryName,
            String imageUrl,
            String costBucket,
            BigDecimal quantity,
            BigDecimal estimatedMaterialCostInr,
            BigDecimal estimatedInstallationCostInr,
            BigDecimal estimatedTotalCostInr,
            String configuredDimensionsJson,
            String notes,
            OffsetDateTime createdAt
    ) {}

    public record CostBucketSummary(
            String costBucket,
            BigDecimal subtotalInr,
            int itemCount
    ) {}

    public record ProjectServiceSummaryResponse(
            UUID projectId,
            BigDecimal totalEstimatedCostInr,
            BigDecimal coreAndEssentialCostInr,
            BigDecimal luxuryAndOptionalCostInr,
            List<CostBucketSummary> bucketBreakdown,
            List<ProjectServiceSelectionView> selections
    ) {}

    public record AdminCreateCategoryRequest(
            @NotBlank @Size(max = 24) String code,
            @NotBlank @Size(max = 120) String slug,
            @NotBlank @Size(max = 160) String name,
            @NotBlank String description,
            @NotBlank @Size(max = 500) String imageUrl,
            @NotBlank @Size(max = 48) String iconKey,
            @NotBlank @Size(max = 120) String vastuZone,
            @NotBlank String vedicArcheologyNote,
            @NotBlank @Size(max = 48) String costBucket,
            int sortOrder,
            boolean featured
    ) {}

    public record AdminCreateServiceRequest(
            @NotNull UUID categoryId,
            @NotBlank @Size(max = 160) String slug,
            @NotBlank @Size(max = 180) String name,
            @NotBlank @Size(max = 320) String shortDescription,
            @NotBlank String detailedDescription,
            @NotBlank @Size(max = 500) String imageUrl,
            @NotBlank @Pattern(regexp = "^(STANDARD|PREMIUM|LUXURY)$") String serviceTier,
            @NotBlank String vastuGuidance,
            @NotBlank String vedicArcheologyFactor,
            boolean installationAvailable,
            @NotBlank @Size(max = 80) String estimatedDurationLabel,
            @NotBlank @Size(max = 160) String warrantySummary,
            @NotBlank @Size(max = 240) String maintenanceRequirements,
            @DecimalMin("0.00") BigDecimal indicativePriceMinInr,
            @DecimalMin("0.00") BigDecimal indicativePriceMaxInr,
            @NotBlank @Size(max = 80) String priceUnitLabel,
            boolean priceVisible,
            boolean featured
    ) {}

    public record CreateServiceReviewRequest(
            @Min(1) @Max(5) int rating,
            @NotBlank @Size(min = 5, max = 1500) String comment
    ) {}
}
