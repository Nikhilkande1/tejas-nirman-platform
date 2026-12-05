package com.tejasnirman.calculation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class CalculationDtos {
    private CalculationDtos() {}

    public record FormulaVersionView(
            UUID id,
            String formulaCode,
            int versionNumber,
            String workCategory,
            String displayName,
            String expressionSpec,
            String parametersJson,
            String notes,
            OffsetDateTime createdAt
    ) {}

    public record MaterialConsumptionRuleView(
            UUID id,
            String ruleCode,
            String workCategory,
            String materialName,
            String specification,
            String unitCode,
            BigDecimal consumptionFactor,
            BigDecimal wastagePercent,
            boolean indicative,
            String notes
    ) {}

    public record MasonryUnitSpecView(
            UUID id,
            String specCode,
            String materialType,
            String manufacturerName,
            String displayName,
            BigDecimal lengthMm,
            BigDecimal widthMm,
            BigDecimal heightMm,
            BigDecimal defaultJointMm,
            String defaultMortarRatio,
            BigDecimal defaultWastagePercent,
            boolean sampleData
    ) {}

    public record UnitConversionRequest(
            @NotNull @DecimalMin("0.0000") BigDecimal value,
            @NotBlank String fromUnit,
            @NotBlank String toUnit
    ) {}

    public record UnitConversionView(
            BigDecimal inputValue,
            String fromUnit,
            BigDecimal convertedValue,
            String toUnit,
            String conversionCategory
    ) {}

    public record OpeningDeductionInput(
            @Size(max = 80) String label,
            @NotNull @DecimalMin("0.01") BigDecimal width,
            @NotNull @DecimalMin("0.01") BigDecimal height,
            @NotBlank String dimensionUnit,
            @Min(1) @Max(500) int count
    ) {}

    public record ExcavationRequest(
            @NotNull @DecimalMin("0.01") BigDecimal length,
            @NotNull @DecimalMin("0.01") BigDecimal width,
            @NotNull @DecimalMin("0.01") BigDecimal depth,
            @NotBlank String dimensionUnit,
            @Min(1) @Max(1000) int count,
            @DecimalMin("0.00") BigDecimal permanentOccupiedVolumeCum,
            @DecimalMin("0.00") @DecimalMax("60.00") BigDecimal soilBulkingPercent
    ) {}

    public record ExcavationResult(
            String formulaCode,
            int formulaVersion,
            BigDecimal grossExcavationCum,
            BigDecimal grossExcavationCft,
            BigDecimal occupiedFoundationCum,
            BigDecimal netBackfillCum,
            BigDecimal netBackfillCft,
            BigDecimal surplusDisposalLooseCum
    ) {}

    public record ConcreteMixRequest(
            @NotNull @DecimalMin("0.001") BigDecimal wetVolume,
            @NotBlank String volumeUnit,
            @NotBlank @Size(max = 24) String mixGrade,
            @DecimalMin("0.5") BigDecimal cementPart,
            @DecimalMin("0.5") BigDecimal sandPart,
            @DecimalMin("0.5") BigDecimal aggregatePart,
            @DecimalMin("1.20") @DecimalMax("1.80") BigDecimal dryBulkingFactor,
            @DecimalMin("0.00") @DecimalMax("20.00") BigDecimal wastagePercent,
            boolean engineerApprovedDesignMix
    ) {}

    public record ConcreteMixResult(
            String formulaCode,
            int formulaVersion,
            String mixGrade,
            String mixRatioLabel,
            boolean indicativeOnly,
            String engineeringNotice,
            BigDecimal wetVolumeCum,
            BigDecimal wetVolumeCft,
            BigDecimal dryVolumeCum,
            BigDecimal dryVolumeCft,
            BigDecimal cementVolumeCft,
            BigDecimal exactCementBags,
            long purchaseCementBags50Kg,
            BigDecimal cementWeightKg,
            BigDecimal sandVolumeCum,
            BigDecimal sandVolumeCft,
            BigDecimal aggregateVolumeCum,
            BigDecimal aggregateVolumeCft
    ) {}

    public record MasonryRequest(
            @NotNull @DecimalMin("0.01") BigDecimal wallLength,
            @NotNull @DecimalMin("0.01") BigDecimal wallHeight,
            @NotNull @DecimalMin("0.01") BigDecimal wallThickness,
            @NotBlank String dimensionUnit,
            String masonrySpecCode,
            @DecimalMin("40.0") @DecimalMax("1200.0") BigDecimal brickLengthMm,
            @DecimalMin("40.0") @DecimalMax("600.0") BigDecimal brickWidthMm,
            @DecimalMin("40.0") @DecimalMax("600.0") BigDecimal brickHeightMm,
            @DecimalMin("0.0") @DecimalMax("30.0") BigDecimal jointThicknessMm,
            @Pattern(regexp = "^1:[1-9][0-9]?$", message = "Mortar ratio must be in 1:N format such as 1:4 or 1:6") String mortarRatio,
            @DecimalMin("1.10") @DecimalMax("1.60") BigDecimal dryMortarFactor,
            @DecimalMin("0.00") @DecimalMax("25.00") BigDecimal wastagePercent,
            List<@Valid OpeningDeductionInput> openings
    ) {}

    public record MasonryResult(
            String formulaCode,
            int formulaVersion,
            String masonrySpecUsed,
            BigDecimal grossWallAreaSqM,
            BigDecimal grossWallAreaSqFt,
            BigDecimal openingDeductionAreaSqM,
            BigDecimal netWallAreaSqM,
            BigDecimal grossMasonryVolumeCum,
            BigDecimal deductionVolumeCum,
            BigDecimal netMasonryVolumeCum,
            BigDecimal bricksPerCubicMetre,
            BigDecimal exactBrickCount,
            long purchaseBrickCount,
            BigDecimal wetMortarVolumeCum,
            BigDecimal dryMortarVolumeCum,
            String mortarRatio,
            BigDecimal exactCementBags,
            long purchaseCementBags50Kg,
            BigDecimal sandVolumeCum,
            BigDecimal sandVolumeCft
    ) {}

    public record BbsBarInput(
            @NotBlank @Size(max = 32) String barMark,
            @NotBlank @Size(max = 80) String elementName,
            @NotNull @DecimalMin("4.0") @DecimalMax("50.0") BigDecimal diameterMm,
            @NotNull @DecimalMin("0.05") BigDecimal cuttingLengthM,
            @Min(1) @Max(100000) int barCount,
            @DecimalMin("0.00") @DecimalMax("15.00") BigDecimal wastagePercent
    ) {}

    public record SteelBbsRequest(
            @NotEmpty List<@Valid BbsBarInput> bars,
            @DecimalMin("0.00") @DecimalMax("5.00") BigDecimal bindingWirePercent,
            boolean engineerApprovedBbs
    ) {}

    public record SteelDiameterBreakdown(
            BigDecimal diameterMm,
            int totalBars,
            BigDecimal totalLengthM,
            BigDecimal netWeightKg,
            BigDecimal purchaseWeightKg
    ) {}

    public record SteelBbsResult(
            String formulaCode,
            int formulaVersion,
            boolean engineerApprovedBbs,
            String engineeringNotice,
            BigDecimal totalNetWeightKg,
            BigDecimal totalPurchaseWeightKg,
            BigDecimal totalPurchaseWeightTon,
            BigDecimal bindingWireKg,
            List<SteelDiameterBreakdown> breakdownByDiameter
    ) {}

    public record FinishingRequest(
            @NotNull @DecimalMin("0.01") BigDecimal grossArea,
            @NotBlank String areaUnit,
            List<@Valid OpeningDeductionInput> openings,
            @DecimalMin("3.0") @DecimalMax("50.0") BigDecimal plasterThicknessMm,
            @Pattern(regexp = "^1:[1-9][0-9]?$") String plasterMortarRatio,
            @DecimalMin("1.0") BigDecimal paintCoverageSqMPerLitre,
            @Min(1) @Max(5) int paintCoats,
            @DecimalMin("100.0") BigDecimal tileWidthMm,
            @DecimalMin("100.0") BigDecimal tileHeightMm,
            @DecimalMin("0.00") @DecimalMax("25.00") BigDecimal tileWastagePercent
    ) {}

    public record FinishingResult(
            String plasterFormulaCode,
            BigDecimal grossAreaSqM,
            BigDecimal openingDeductionSqM,
            BigDecimal netAreaSqM,
            BigDecimal netAreaSqFt,
            BigDecimal plasterWetMortarCum,
            long plasterCementBags50Kg,
            BigDecimal plasterSandCft,
            BigDecimal paintNetLitres,
            long paintPurchaseLitres,
            BigDecimal tilePurchaseAreaSqM,
            BigDecimal tilePurchaseAreaSqFt,
            long exactTileCount,
            long purchaseTileCount
    ) {}
}
