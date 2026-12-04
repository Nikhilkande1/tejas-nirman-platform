package com.tejasnirman.design;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class DesignDtos {
    private DesignDtos() {}

    public record Vec3MmDto(int x, int y, int z) {}
    public record Vec3DegDto(BigDecimal x, BigDecimal y, BigDecimal z) {}
    public record DimensionsMmDto(int width, int height, int depth) {}

    public record ConstraintsDto(
            String hostWallId,
            Integer offsetAlongWallMm,
            Integer sillHeightMm,
            Integer snapToGridMm,
            Boolean attachedToFloorElevation
    ) {}

    public record QuantityMetadataDto(
            double wastagePercent,
            String mappedCatalogCategorySlug,
            String mappedCatalogProductId,
            String mappedCatalogProductName,
            String mappedBoqItemId,
            String mappedBoqItemCode,
            String unitOverride
    ) {}

    public record FloorDto(
            @NotBlank String id,
            @NotBlank @Size(max = 120) String name,
            int levelIndex,
            int elevationMm,
            int floorToFloorHeightMm,
            int slabThicknessMm
    ) {}

    public record LayerDto(
            @NotBlank String id,
            @NotBlank String layerKey,
            @NotBlank @Size(max = 120) String name,
            String parentLayerKey,
            int sortOrder,
            boolean visible,
            boolean locked
    ) {}

    public record ComponentDto(
            @NotBlank String id,
            @NotBlank @Size(max = 160) String name,
            @NotBlank String componentType,
            @NotBlank String layerKey,
            @NotBlank String floorId,
            @NotNull Vec3MmDto positionMm,
            @NotNull Vec3DegDto rotationDeg,
            @NotNull DimensionsMmDto dimensionsMm,
            @NotBlank String materialId,
            boolean visible,
            boolean locked,
            int schemaVersion,
            ConstraintsDto constraints,
            QuantityMetadataDto quantityMetadata
    ) {}

    public record RoomDto(
            @NotBlank String id,
            @NotBlank String floorId,
            @NotBlank @Size(max = 120) String name,
            @NotBlank String roomType,
            int xMm,
            int zMm,
            int widthMm,
            int depthMm,
            long areaSqMm,
            @NotBlank String floorMaterialId,
            @NotBlank String wallFinishMaterialId
    ) {}

    public record SaveDesignPayload(
            @NotBlank @Size(min = 2, max = 180) String title,
            int schemaVersion,
            @Min(1000) @Max(200000) int plotWidthMm,
            @Min(1000) @Max(200000) int plotDepthMm,
            @Min(50) @Max(5000) int gridSpacingMm,
            boolean snapEnabled,
            boolean gridVisible,
            @NotEmpty List<@Valid FloorDto> floors,
            @NotEmpty List<@Valid LayerDto> layers,
            @NotNull List<@Valid ComponentDto> components,
            @NotNull List<@Valid RoomDto> rooms,
            Long version
    ) {}

    public record CreateDesignRequest(
            @NotBlank @Size(min = 2, max = 180) String title,
            UUID projectId,
            @Min(1000) @Max(200000) int plotWidthMm,
            @Min(1000) @Max(200000) int plotDepthMm,
            @NotNull @Valid SaveDesignPayload initialModel
    ) {}

    public record CreateVersionRequest(
            @NotBlank @Size(min = 2, max = 160) String label
    ) {}

    public record DesignVersionSummary(
            UUID id,
            int versionNumber,
            String label,
            UUID createdByUserId,
            OffsetDateTime createdAt
    ) {}

    public record DesignSummaryView(
            UUID id,
            UUID organizationId,
            UUID projectId,
            String title,
            int plotWidthMm,
            int plotDepthMm,
            int currentVersionNumber,
            long version,
            OffsetDateTime updatedAt
    ) {}

    public record DesignBoqTakeoffLineRequest(
            @NotBlank @Size(max = 120) String sourceKey,
            @NotBlank @Size(max = 32) String sectionCode,
            @NotBlank @Size(max = 160) String sectionTitle,
            @NotBlank @Size(max = 40) String itemCode,
            @NotBlank @Size(min = 2, max = 300) String description,
            @NotBlank @Size(max = 80) String categorySlug,
            @NotBlank @Size(max = 16) String uomCode,
            @NotNull @DecimalMin("0.0001") BigDecimal estimatedQty,
            @NotNull @DecimalMin("0.00") @DecimalMax("50.00") BigDecimal wastagePercent,
            @NotNull @DecimalMin("0.01") BigDecimal targetUnitRate,
            UUID mappedProductId,
            @NotNull List<String> sourceComponentIds
    ) {}

    public record SyncDesignToBoqRequest(
            @NotNull UUID projectId,
            @Size(max = 180) String boqTitle,
            @NotBlank @Size(max = 40) String triggerReason,
            Boolean createNewBoqVersion,
            @NotEmpty List<@Valid DesignBoqTakeoffLineRequest> lines
    ) {}

    public record DesignBoqSyncLogView(
            UUID id,
            UUID designProjectId,
            int designVersionNumber,
            UUID boqId,
            int boqVersionNumber,
            String triggerReason,
            boolean isEstimate,
            OffsetDateTime createdAt,
            String linesSummaryJson
    ) {}

    public record DesignDetailView(
            UUID id,
            UUID organizationId,
            UUID projectId,
            String title,
            int schemaVersion,
            int plotWidthMm,
            int plotDepthMm,
            int gridSpacingMm,
            boolean snapEnabled,
            boolean gridVisible,
            int currentVersionNumber,
            long version,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<FloorDto> floors,
            List<LayerDto> layers,
            List<ComponentDto> components,
            List<RoomDto> rooms,
            List<DesignVersionSummary> versions
    ) {}
}
