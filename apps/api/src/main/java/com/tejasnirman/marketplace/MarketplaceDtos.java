package com.tejasnirman.marketplace;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class MarketplaceDtos {
    private MarketplaceDtos() {}

    public record HomeDesignStyleView(
            UUID id,
            String slug,
            String name,
            String description,
            List<String> characteristics,
            String typicalPlotDimensions,
            int typicalBuiltupAreaSqft,
            BigDecimal indicativeCostMinInr,
            BigDecimal indicativeCostMaxInr,
            String heroImageUrl,
            int sortOrder,
            boolean demo
    ) {}

    public record HomeDesignView(
            UUID id,
            UUID styleId,
            String styleSlug,
            String slug,
            String title,
            String summary,
            String architecturalStyle,
            int floors,
            int bedrooms,
            int bathrooms,
            int builtUpAreaSqft,
            String plotDimensions,
            int plotAreaSqYds,
            String parkingInfo,
            String gardenBalconyDetails,
            BigDecimal estimatedCostMinInr,
            BigDecimal estimatedCostMaxInr,
            String materialsOverview,
            List<String> customizationOptions,
            String exteriorImageUrl,
            List<String> interiorImages,
            UUID cityId,
            String cityName,
            boolean hasParametric3dTemplate,
            String parametricTemplateCode,
            boolean demo
    ) {}

    public record PropertyView(
            UUID id,
            String slug,
            String title,
            String listingMode,
            String propertyType,
            UUID cityId,
            String cityName,
            String locality,
            String addressSummary,
            BigDecimal priceInr,
            BigDecimal monthlyRentInr,
            int areaSqft,
            Integer plotAreaSqYds,
            int bedrooms,
            int bathrooms,
            String facing,
            String verificationStatus,
            String primaryImageUrl,
            List<String> galleryImages,
            String highlights,
            boolean demo,
            OffsetDateTime createdAt
    ) {}

    public record PropertyEnquiryRequest(
            @NotBlank @Size(min = 2, max = 160) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$") String phone,
            LocalDate preferredVisitDate,
            @NotBlank @Size(min = 5, max = 2000) String message
    ) {}

    public record PropertyEnquiryView(
            UUID id,
            UUID propertyId,
            String propertyTitle,
            String fullName,
            String email,
            String phone,
            LocalDate preferredVisitDate,
            String message,
            String status,
            OffsetDateTime createdAt
    ) {}

    public record BusinessCategoryView(
            String code,
            String name,
            String description
    ) {}

    public record BusinessDocView(
            UUID id,
            UUID fileId,
            String docType,
            OffsetDateTime createdAt
    ) {}

    public record BusinessProfileView(
            UUID id,
            UUID organizationId,
            String businessName,
            String slug,
            String businessCategory,
            String categoryName,
            String registrationNumber,
            UUID cityId,
            String cityName,
            String serviceAreasText,
            String addressLine1,
            String pincode,
            String contactName,
            String contactEmail,
            String contactPhone,
            String specialties,
            String portfolioSummary,
            String imageUrl,
            String verificationStatus,
            String reviewerNotes,
            boolean demo,
            OffsetDateTime createdAt,
            List<BusinessDocView> documents
    ) {}

    public record RegisterBusinessRequest(
            @NotBlank @Size(min = 2, max = 180) String businessName,
            @NotBlank String businessCategory,
            @Size(max = 80) String registrationNumber,
            @NotNull UUID cityId,
            @NotBlank @Size(min = 2, max = 400) String serviceAreasText,
            @NotBlank @Size(min = 4, max = 240) String addressLine1,
            @NotBlank @Pattern(regexp = "^[1-9][0-9]{5}$") String pincode,
            @NotBlank @Size(min = 2, max = 160) String contactName,
            @NotBlank @Email @Size(max = 180) String contactEmail,
            @NotBlank @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$") String contactPhone,
            @NotBlank @Size(min = 4, max = 2000) String specialties,
            @Size(max = 2000) String portfolioSummary,
            UUID organizationId
    ) {}

    public record AttachBusinessDocRequest(
            @NotNull UUID fileId,
            @NotBlank @Size(min = 2, max = 64) String docType
    ) {}

    public record ReviewBusinessRequest(
            @NotBlank @Pattern(regexp = "^(UNDER_REVIEW|CORRECTION_REQUIRED|APPROVED|REJECTED|SUSPENDED)$")
            String verificationStatus,
            @Size(max = 1500) String reviewerNotes
    ) {}

    public record ConstructionServiceView(
            UUID id,
            String slug,
            String categoryCode,
            String title,
            String description,
            String indicativeRateLabel,
            String imageUrl,
            boolean demo
    ) {}

    public record MarketplaceMaterialView(
            UUID productId,
            String sku,
            String name,
            String description,
            UUID categoryId,
            String categorySlug,
            String categoryName,
            String uomCode,
            BigDecimal gstRate,
            BigDecimal indicativeUnitPrice,
            BigDecimal minOrderQty,
            int leadTimeDays,
            UUID supplierProfileId,
            String supplierName,
            String imageUrl,
            boolean demo
    ) {}
}
