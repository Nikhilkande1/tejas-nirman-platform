package com.tejasnirman.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class CatalogDtos {
    private CatalogDtos() {}

    public record CategoryView(UUID id, String slug, String name, String defaultHsnCode) {}
    public record UomView(String code, String name, String dimensionType) {}

    public record CreateVariantInput(
            @NotBlank @Size(max = 80) String variantSku,
            String attributesJson,
            @NotNull @DecimalMin("0.01") BigDecimal unitPrice,
            @NotNull @DecimalMin("0.0001") BigDecimal minOrderQty,
            @Min(1) @Max(365) int leadTimeDays
    ) {}

    public record CreateProductRequest(
            @NotNull UUID categoryId,
            @NotBlank @Size(max = 64) String sku,
            @NotBlank @Size(min = 2, max = 180) String name,
            @Size(max = 2000) String description,
            @NotBlank String uomCode,
            @NotNull @DecimalMin("0.00") @DecimalMax("28.00") BigDecimal gstRate,
            @NotEmpty List<@Valid CreateVariantInput> variants
    ) {}

    public record ProductVariantView(
            UUID id,
            String variantSku,
            String attributesJson,
            BigDecimal unitPrice,
            BigDecimal minOrderQty,
            int leadTimeDays,
            boolean active
    ) {}

    public record ProductView(
            UUID id,
            UUID supplierProfileId,
            String supplierLegalName,
            UUID categoryId,
            String categoryName,
            String sku,
            String name,
            String description,
            String uomCode,
            BigDecimal gstRate,
            String status,
            List<ProductVariantView> variants,
            OffsetDateTime createdAt
    ) {}

    public record PriceListItemInput(
            @NotNull UUID productVariantId,
            @NotNull @DecimalMin("0.01") BigDecimal unitPrice,
            @DecimalMin("0.0001") BigDecimal bulkThresholdQty,
            @DecimalMin("0.01") BigDecimal bulkUnitPrice
    ) {}

    public record CreatePriceListRequest(
            UUID cityId,
            @NotBlank @Size(min = 2, max = 140) String name,
            @NotNull LocalDate validFrom,
            LocalDate validTo,
            @NotEmpty List<@Valid PriceListItemInput> items
    ) {}

    public record PriceListItemView(
            UUID id,
            UUID productVariantId,
            String variantSku,
            BigDecimal unitPrice,
            BigDecimal bulkThresholdQty,
            BigDecimal bulkUnitPrice
    ) {}

    public record PriceListView(
            UUID id,
            UUID cityId,
            String name,
            LocalDate validFrom,
            LocalDate validTo,
            boolean active,
            List<PriceListItemView> items
    ) {}
}
