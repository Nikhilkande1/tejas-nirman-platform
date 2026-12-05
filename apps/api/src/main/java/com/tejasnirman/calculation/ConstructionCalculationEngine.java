package com.tejasnirman.calculation;

import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class ConstructionCalculationEngine {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal ONE_POINT_FIVE_FOUR = new BigDecimal("1.54");
    private static final BigDecimal DEFAULT_DRY_MORTAR_FACTOR = new BigDecimal("1.33");
    private static final BigDecimal CEMENT_BAG_CFT = new BigDecimal("1.226");
    private static final BigDecimal CEMENT_BAG_KG = new BigDecimal("50");
    private static final BigDecimal STEEL_DIVISOR = new BigDecimal("162");
    private static final BigDecimal THOUSAND = new BigDecimal("1000");
    private static final BigDecimal BILLION = new BigDecimal("1000000000");
    private static final BigDecimal MILLION = new BigDecimal("1000000");

    private final ConversionUnitRepository conversionUnitRepository;
    private final BoqFormulaVersionRepository formulaRepository;
    private final MaterialConsumptionRuleRepository consumptionRuleRepository;
    private final MasonryUnitSpecRepository masonrySpecRepository;
    private final UnitConversionService unitConversionService;

    public ConstructionCalculationEngine(
            ConversionUnitRepository conversionUnitRepository,
            BoqFormulaVersionRepository formulaRepository,
            MaterialConsumptionRuleRepository consumptionRuleRepository,
            MasonryUnitSpecRepository masonrySpecRepository,
            UnitConversionService unitConversionService
    ) {
        this.conversionUnitRepository = conversionUnitRepository;
        this.formulaRepository = formulaRepository;
        this.consumptionRuleRepository = consumptionRuleRepository;
        this.masonrySpecRepository = masonrySpecRepository;
        this.unitConversionService = unitConversionService;
    }

    @Transactional(readOnly = true)
    public List<CalculationDtos.FormulaVersionView> listFormulas() {
        return formulaRepository.findByActiveTrueOrderByWorkCategoryAscFormulaCodeAsc().stream()
                .map(f -> new CalculationDtos.FormulaVersionView(
                        f.getId(), f.getFormulaCode(), f.getVersionNumber(), f.getWorkCategory(),
                        f.getDisplayName(), f.getExpressionSpec(), f.getParametersJson(), f.getNotes(), f.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CalculationDtos.MaterialConsumptionRuleView> listConsumptionRules() {
        return consumptionRuleRepository.findByActiveTrueOrderByWorkCategoryAscRuleCodeAsc().stream()
                .map(r -> new CalculationDtos.MaterialConsumptionRuleView(
                        r.getId(), r.getRuleCode(), r.getWorkCategory(), r.getMaterialName(),
                        r.getSpecification(), r.getUnitCode(), r.getConsumptionFactor(),
                        r.getWastagePercent(), r.isIndicative(), r.getNotes()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CalculationDtos.MasonryUnitSpecView> listMasonrySpecs() {
        return masonrySpecRepository.findByActiveTrueOrderByMaterialTypeAscDisplayNameAsc().stream()
                .map(m -> new CalculationDtos.MasonryUnitSpecView(
                        m.getId(), m.getSpecCode(), m.getMaterialType(), m.getManufacturerName(),
                        m.getDisplayName(), m.getLengthMm(), m.getWidthMm(), m.getHeightMm(),
                        m.getDefaultJointMm(), m.getDefaultMortarRatio(), m.getDefaultWastagePercent(), m.isSampleData()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public CalculationDtos.ExcavationResult calculateExcavation(CalculationDtos.ExcavationRequest req) {
        int version = activeFormulaVersion("EXCAVATION_VOL", 1);
        BigDecimal lM = unitConversionService.toMetres(req.length(), req.dimensionUnit());
        BigDecimal wM = unitConversionService.toMetres(req.width(), req.dimensionUnit());
        BigDecimal dM = unitConversionService.toMetres(req.depth(), req.dimensionUnit());
        BigDecimal grossCum = lM.multiply(wM, UnitConversionService.MC)
                .multiply(dM, UnitConversionService.MC)
                .multiply(BigDecimal.valueOf(req.count()), UnitConversionService.MC);

        BigDecimal occupiedCum = req.permanentOccupiedVolumeCum() != null ? req.permanentOccupiedVolumeCum() : BigDecimal.ZERO;
        if (occupiedCum.compareTo(grossCum) > 0) {
            throw new DomainException(
                    ErrorCode.VALIDATION_FAILED,
                    "Permanent occupied foundation volume cannot exceed gross excavation volume"
            );
        }

        BigDecimal netBackfillCum = grossCum.subtract(occupiedCum, UnitConversionService.MC);
        BigDecimal bulkingPct = req.soilBulkingPercent() != null ? req.soilBulkingPercent() : new BigDecimal("20.0");
        BigDecimal disposalLooseCum = occupiedCum.multiply(
                BigDecimal.ONE.add(bulkingPct.divide(HUNDRED, UnitConversionService.MC), UnitConversionService.MC),
                UnitConversionService.MC
        );

        return new CalculationDtos.ExcavationResult(
                "EXCAVATION_VOL",
                version,
                grossCum.setScale(3, RoundingMode.HALF_UP),
                unitConversionService.fromCubicMetres(grossCum, "CFT").setScale(2, RoundingMode.HALF_UP),
                occupiedCum.setScale(3, RoundingMode.HALF_UP),
                netBackfillCum.setScale(3, RoundingMode.HALF_UP),
                unitConversionService.fromCubicMetres(netBackfillCum, "CFT").setScale(2, RoundingMode.HALF_UP),
                disposalLooseCum.setScale(3, RoundingMode.HALF_UP)
        );
    }

    @Transactional(readOnly = true)
    public CalculationDtos.ConcreteMixResult calculateConcreteMix(CalculationDtos.ConcreteMixRequest req) {
        int version = activeFormulaVersion("CONCRETE_NOMINAL_MIX", 1);
        String grade = req.mixGrade().trim().toUpperCase(Locale.ROOT);
        BigDecimal wetCum = unitConversionService.toCubicMetres(req.wetVolume(), req.volumeUnit());
        BigDecimal wetCft = unitConversionService.fromCubicMetres(wetCum, "CFT");

        BigDecimal[] ratio = resolveConcreteMixRatio(grade, req.cementPart(), req.sandPart(), req.aggregatePart());
        BigDecimal cPart = ratio[0];
        BigDecimal sPart = ratio[1];
        BigDecimal aPart = ratio[2];
        BigDecimal totalRatio = cPart.add(sPart).add(aPart);

        BigDecimal bulking = req.dryBulkingFactor() != null
                ? req.dryBulkingFactor()
                : activeConversionFactor("DRY_CONCRETE_BULKING", ONE_POINT_FIVE_FOUR);
        BigDecimal cementBagCft = activeConversionFactor("CEMENT_BAG_CFT", CEMENT_BAG_CFT);
        BigDecimal cementBagKg = activeConversionFactor("CEMENT_BAG_KG", CEMENT_BAG_KG);

        BigDecimal wastageMultiplier = req.wastagePercent() != null
                ? BigDecimal.ONE.add(req.wastagePercent().divide(HUNDRED, UnitConversionService.MC))
                : BigDecimal.ONE;

        BigDecimal dryCum = wetCum.multiply(bulking, UnitConversionService.MC).multiply(wastageMultiplier, UnitConversionService.MC);
        BigDecimal dryCft = unitConversionService.fromCubicMetres(dryCum, "CFT");

        BigDecimal cementCft = dryCft.multiply(cPart, UnitConversionService.MC).divide(totalRatio, UnitConversionService.MC);
        BigDecimal exactBags = cementCft.divide(cementBagCft, UnitConversionService.MC);
        long purchaseBags = roundUpWholeUnits(exactBags);
        BigDecimal cementKg = exactBags.multiply(cementBagKg, UnitConversionService.MC);

        BigDecimal sandCum = dryCum.multiply(sPart, UnitConversionService.MC).divide(totalRatio, UnitConversionService.MC);
        BigDecimal aggCum = dryCum.multiply(aPart, UnitConversionService.MC).divide(totalRatio, UnitConversionService.MC);

        boolean indicative = !req.engineerApprovedDesignMix();
        String notice = indicative
                ? "Indicative nominal mix calculation only. Structural RCC members require an engineer-approved concrete design mix."
                : "Calculated using engineer-approved mix proportions.";

        return new CalculationDtos.ConcreteMixResult(
                "CONCRETE_NOMINAL_MIX",
                version,
                grade,
                formatRatio(cPart, sPart, aPart),
                indicative,
                notice,
                wetCum.setScale(4, RoundingMode.HALF_UP),
                wetCft.setScale(2, RoundingMode.HALF_UP),
                dryCum.setScale(4, RoundingMode.HALF_UP),
                dryCft.setScale(2, RoundingMode.HALF_UP),
                cementCft.setScale(3, RoundingMode.HALF_UP),
                exactBags.setScale(2, RoundingMode.HALF_UP),
                purchaseBags,
                cementKg.setScale(1, RoundingMode.HALF_UP),
                sandCum.setScale(4, RoundingMode.HALF_UP),
                unitConversionService.fromCubicMetres(sandCum, "CFT").setScale(2, RoundingMode.HALF_UP),
                aggCum.setScale(4, RoundingMode.HALF_UP),
                unitConversionService.fromCubicMetres(aggCum, "CFT").setScale(2, RoundingMode.HALF_UP)
        );
    }

    @Transactional(readOnly = true)
    public CalculationDtos.MasonryResult calculateBrickAndMortar(CalculationDtos.MasonryRequest req) {
        int version = activeFormulaVersion("MASONRY_BRICK_MORTAR", 1);

        MasonryUnitSpecEntity spec = null;
        if (req.masonrySpecCode() != null && !req.masonrySpecCode().isBlank()) {
            spec = masonrySpecRepository.findBySpecCodeAndActiveTrue(req.masonrySpecCode().trim())
                    .orElseThrow(() -> new DomainException(
                            ErrorCode.RESOURCE_NOT_FOUND,
                            "Masonry specification not found: " + req.masonrySpecCode()
                    ));
        }

        BigDecimal brickL = firstNonNull(req.brickLengthMm(), spec != null ? spec.getLengthMm() : new BigDecimal("190"));
        BigDecimal brickW = firstNonNull(req.brickWidthMm(), spec != null ? spec.getWidthMm() : new BigDecimal("90"));
        BigDecimal brickH = firstNonNull(req.brickHeightMm(), spec != null ? spec.getHeightMm() : new BigDecimal("90"));
        BigDecimal jointMm = firstNonNull(req.jointThicknessMm(), spec != null ? spec.getDefaultJointMm() : new BigDecimal("10"));
        String mortarRatio = req.mortarRatio() != null && !req.mortarRatio().isBlank()
                ? req.mortarRatio().trim()
                : (spec != null ? spec.getDefaultMortarRatio() : "1:6");
        BigDecimal dryFactor = firstNonNull(
                req.dryMortarFactor(),
                activeConversionFactor("DRY_MORTAR_BULKING", DEFAULT_DRY_MORTAR_FACTOR)
        );
        BigDecimal wastagePct = firstNonNull(
                req.wastagePercent(),
                spec != null ? spec.getDefaultWastagePercent() : new BigDecimal("5.00")
        );

        BigDecimal lengthM = unitConversionService.toMetres(req.wallLength(), req.dimensionUnit());
        BigDecimal heightM = unitConversionService.toMetres(req.wallHeight(), req.dimensionUnit());
        BigDecimal thicknessM = unitConversionService.toMetres(req.wallThickness(), req.dimensionUnit());

        BigDecimal grossAreaSqM = lengthM.multiply(heightM, UnitConversionService.MC);
        BigDecimal openingAreaSqM = sumOpeningsAreaSqM(req.openings());
        if (openingAreaSqM.compareTo(grossAreaSqM) > 0) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Total opening area cannot exceed gross wall area");
        }

        BigDecimal netAreaSqM = grossAreaSqM.subtract(openingAreaSqM, UnitConversionService.MC);
        BigDecimal grossVolCum = grossAreaSqM.multiply(thicknessM, UnitConversionService.MC);
        BigDecimal deductionVolCum = openingAreaSqM.multiply(thicknessM, UnitConversionService.MC);
        BigDecimal netVolCum = netAreaSqM.multiply(thicknessM, UnitConversionService.MC);

        BigDecimal actualBrickVolCum = brickL.multiply(brickW, UnitConversionService.MC)
                .multiply(brickH, UnitConversionService.MC)
                .divide(BILLION, UnitConversionService.MC);
        BigDecimal nominalBrickVolCum = brickL.add(jointMm)
                .multiply(brickW.add(jointMm), UnitConversionService.MC)
                .multiply(brickH.add(jointMm), UnitConversionService.MC)
                .divide(BILLION, UnitConversionService.MC);

        BigDecimal bricksPerCum = BigDecimal.ONE.divide(nominalBrickVolCum, UnitConversionService.MC);
        BigDecimal exactBricks = netVolCum.multiply(bricksPerCum, UnitConversionService.MC);
        BigDecimal brickWithWastage = exactBricks.multiply(
                BigDecimal.ONE.add(wastagePct.divide(HUNDRED, UnitConversionService.MC)),
                UnitConversionService.MC
        );
        long purchaseBricks = roundUpWholeUnits(brickWithWastage);

        BigDecimal occupiedBrickVolCum = exactBricks.multiply(actualBrickVolCum, UnitConversionService.MC);
        BigDecimal wetMortarCum = netVolCum.subtract(occupiedBrickVolCum, UnitConversionService.MC).max(BigDecimal.ZERO);
        BigDecimal dryMortarCum = wetMortarCum.multiply(dryFactor, UnitConversionService.MC);
        BigDecimal dryMortarCft = unitConversionService.fromCubicMetres(dryMortarCum, "CFT");

        BigDecimal[] mRatio = parseTwoPartRatio(mortarRatio);
        BigDecimal totalMortarParts = mRatio[0].add(mRatio[1]);
        BigDecimal cementBagCft = activeConversionFactor("CEMENT_BAG_CFT", CEMENT_BAG_CFT);

        BigDecimal cementCft = dryMortarCft.multiply(mRatio[0], UnitConversionService.MC).divide(totalMortarParts, UnitConversionService.MC);
        BigDecimal exactBags = cementCft.divide(cementBagCft, UnitConversionService.MC);
        long purchaseBags = roundUpWholeUnits(exactBags);
        BigDecimal sandCum = dryMortarCum.multiply(mRatio[1], UnitConversionService.MC).divide(totalMortarParts, UnitConversionService.MC);

        String specLabel = spec != null
                ? spec.getDisplayName()
                : String.format("Custom (%sx%sx%s mm + %s mm joint)", brickL.stripTrailingZeros().toPlainString(),
                        brickW.stripTrailingZeros().toPlainString(), brickH.stripTrailingZeros().toPlainString(),
                        jointMm.stripTrailingZeros().toPlainString());

        return new CalculationDtos.MasonryResult(
                "MASONRY_BRICK_MORTAR",
                version,
                specLabel,
                grossAreaSqM.setScale(3, RoundingMode.HALF_UP),
                unitConversionService.fromSquareMetres(grossAreaSqM, "SQFT").setScale(2, RoundingMode.HALF_UP),
                openingAreaSqM.setScale(3, RoundingMode.HALF_UP),
                netAreaSqM.setScale(3, RoundingMode.HALF_UP),
                grossVolCum.setScale(4, RoundingMode.HALF_UP),
                deductionVolCum.setScale(4, RoundingMode.HALF_UP),
                netVolCum.setScale(4, RoundingMode.HALF_UP),
                bricksPerCum.setScale(2, RoundingMode.HALF_UP),
                exactBricks.setScale(2, RoundingMode.HALF_UP),
                purchaseBricks,
                wetMortarCum.setScale(4, RoundingMode.HALF_UP),
                dryMortarCum.setScale(4, RoundingMode.HALF_UP),
                mortarRatio,
                exactBags.setScale(2, RoundingMode.HALF_UP),
                purchaseBags,
                sandCum.setScale(4, RoundingMode.HALF_UP),
                unitConversionService.fromCubicMetres(sandCum, "CFT").setScale(2, RoundingMode.HALF_UP)
        );
    }

    @Transactional(readOnly = true)
    public CalculationDtos.SteelBbsResult calculateSteelFromBbs(CalculationDtos.SteelBbsRequest req) {
        int version = activeFormulaVersion("STEEL_BBS_WEIGHT", 1);
        BigDecimal divisor = activeConversionFactor("STEEL_D2_DIVISOR", STEEL_DIVISOR);

        Map<BigDecimal, DiameterAccum> byDia = new TreeMap<>();
        for (CalculationDtos.BbsBarInput bar : req.bars()) {
            BigDecimal diaKey = bar.diameterMm().setScale(1, RoundingMode.HALF_UP);
            BigDecimal unitWtKgPerM = bar.diameterMm().multiply(bar.diameterMm(), UnitConversionService.MC)
                    .divide(divisor, UnitConversionService.MC);
            BigDecimal totalLenM = bar.cuttingLengthM().multiply(BigDecimal.valueOf(bar.barCount()), UnitConversionService.MC);
            BigDecimal netWtKg = totalLenM.multiply(unitWtKgPerM, UnitConversionService.MC);
            BigDecimal wastagePct = bar.wastagePercent() != null ? bar.wastagePercent() : new BigDecimal("3.00");
            BigDecimal purchaseWtKg = netWtKg.multiply(
                    BigDecimal.ONE.add(wastagePct.divide(HUNDRED, UnitConversionService.MC)),
                    UnitConversionService.MC
            );

            DiameterAccum acc = byDia.computeIfAbsent(diaKey, k -> new DiameterAccum());
            acc.bars += bar.barCount();
            acc.lengthM = acc.lengthM.add(totalLenM);
            acc.netKg = acc.netKg.add(netWtKg);
            acc.purchaseKg = acc.purchaseKg.add(purchaseWtKg);
        }

        BigDecimal totalNetKg = BigDecimal.ZERO;
        BigDecimal totalPurchaseKg = BigDecimal.ZERO;
        List<CalculationDtos.SteelDiameterBreakdown> breakdowns = new ArrayList<>();
        for (var entry : byDia.entrySet()) {
            DiameterAccum acc = entry.getValue();
            totalNetKg = totalNetKg.add(acc.netKg);
            totalPurchaseKg = totalPurchaseKg.add(acc.purchaseKg);
            breakdowns.add(new CalculationDtos.SteelDiameterBreakdown(
                    entry.getKey().stripTrailingZeros(),
                    acc.bars,
                    acc.lengthM.setScale(2, RoundingMode.HALF_UP),
                    acc.netKg.setScale(2, RoundingMode.HALF_UP),
                    acc.purchaseKg.setScale(2, RoundingMode.HALF_UP)
            ));
        }

        BigDecimal bindingWirePct = req.bindingWirePercent() != null ? req.bindingWirePercent() : BigDecimal.ONE;
        BigDecimal bindingWireKg = totalNetKg.multiply(bindingWirePct.divide(HUNDRED, UnitConversionService.MC), UnitConversionService.MC);
        BigDecimal totalTon = totalPurchaseKg.divide(THOUSAND, UnitConversionService.MC);

        String notice = req.engineerApprovedBbs()
                ? "Quantities derived from engineer-approved Bar Bending Schedule (D^2 / 162)."
                : "Preliminary Bar Bending Schedule calculation. Confirm with engineer-approved structural BBS before procurement.";

        return new CalculationDtos.SteelBbsResult(
                "STEEL_BBS_WEIGHT",
                version,
                req.engineerApprovedBbs(),
                notice,
                totalNetKg.setScale(2, RoundingMode.HALF_UP),
                totalPurchaseKg.setScale(2, RoundingMode.HALF_UP),
                totalTon.setScale(4, RoundingMode.HALF_UP),
                bindingWireKg.setScale(2, RoundingMode.HALF_UP),
                breakdowns
        );
    }

    @Transactional(readOnly = true)
    public CalculationDtos.FinishingResult calculateFinishing(CalculationDtos.FinishingRequest req) {
        BigDecimal grossSqM = unitConversionService.toSquareMetres(req.grossArea(), req.areaUnit());
        BigDecimal openingSqM = sumOpeningsAreaSqM(req.openings());
        if (openingSqM.compareTo(grossSqM) > 0) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Opening deductions cannot exceed gross surface area");
        }
        BigDecimal netSqM = grossSqM.subtract(openingSqM, UnitConversionService.MC);
        BigDecimal netSqFt = unitConversionService.fromSquareMetres(netSqM, "SQFT");

        // Plaster mortar + cement/sand
        BigDecimal thicknessM = firstNonNull(req.plasterThicknessMm(), new BigDecimal("12")).divide(THOUSAND, UnitConversionService.MC);
        BigDecimal wetPlasterCum = netSqM.multiply(thicknessM, UnitConversionService.MC);
        BigDecimal dryFactor = activeConversionFactor("DRY_MORTAR_BULKING", DEFAULT_DRY_MORTAR_FACTOR);
        BigDecimal dryPlasterCft = unitConversionService.fromCubicMetres(
                wetPlasterCum.multiply(dryFactor, UnitConversionService.MC), "CFT"
        );
        String pRatioStr = req.plasterMortarRatio() != null ? req.plasterMortarRatio() : "1:5";
        BigDecimal[] pRatio = parseTwoPartRatio(pRatioStr);
        BigDecimal ratioSum = pRatio[0].add(pRatio[1]);
        BigDecimal cementBagCft = activeConversionFactor("CEMENT_BAG_CFT", CEMENT_BAG_CFT);
        long plasterCementBags = roundUpWholeUnits(
                dryPlasterCft.multiply(pRatio[0], UnitConversionService.MC)
                        .divide(ratioSum, UnitConversionService.MC)
                        .divide(cementBagCft, UnitConversionService.MC)
        );
        BigDecimal plasterSandCft = dryPlasterCft.multiply(pRatio[1], UnitConversionService.MC).divide(ratioSum, UnitConversionService.MC);

        // Paint litres
        BigDecimal coverageSqMPerL = firstNonNull(req.paintCoverageSqMPerLitre(), new BigDecimal("11.15"));
        int coats = req.paintCoats() > 0 ? req.paintCoats() : 2;
        BigDecimal paintNetLitres = netSqM.divide(coverageSqMPerL, UnitConversionService.MC)
                .multiply(BigDecimal.valueOf(coats), UnitConversionService.MC);
        long paintPurchaseLitres = roundUpWholeUnits(paintNetLitres.multiply(new BigDecimal("1.05"), UnitConversionService.MC));

        // Tile counts
        BigDecimal tileW = firstNonNull(req.tileWidthMm(), new BigDecimal("600"));
        BigDecimal tileH = firstNonNull(req.tileHeightMm(), new BigDecimal("600"));
        BigDecimal tileAreaSqM = tileW.multiply(tileH, UnitConversionService.MC).divide(MILLION, UnitConversionService.MC);
        BigDecimal tileWastage = firstNonNull(req.tileWastagePercent(), new BigDecimal("7.0"));
        BigDecimal tilePurchaseSqM = netSqM.multiply(
                BigDecimal.ONE.add(tileWastage.divide(HUNDRED, UnitConversionService.MC)),
                UnitConversionService.MC
        );
        long exactTileCount = roundUpWholeUnits(netSqM.divide(tileAreaSqM, UnitConversionService.MC));
        long purchaseTileCount = roundUpWholeUnits(tilePurchaseSqM.divide(tileAreaSqM, UnitConversionService.MC));

        return new CalculationDtos.FinishingResult(
                "PLASTER_AREA",
                grossSqM.setScale(2, RoundingMode.HALF_UP),
                openingSqM.setScale(2, RoundingMode.HALF_UP),
                netSqM.setScale(2, RoundingMode.HALF_UP),
                netSqFt.setScale(2, RoundingMode.HALF_UP),
                wetPlasterCum.setScale(4, RoundingMode.HALF_UP),
                plasterCementBags,
                plasterSandCft.setScale(2, RoundingMode.HALF_UP),
                paintNetLitres.setScale(2, RoundingMode.HALF_UP),
                paintPurchaseLitres,
                tilePurchaseSqM.setScale(2, RoundingMode.HALF_UP),
                unitConversionService.fromSquareMetres(tilePurchaseSqM, "SQFT").setScale(2, RoundingMode.HALF_UP),
                exactTileCount,
                purchaseTileCount
        );
    }

    private BigDecimal sumOpeningsAreaSqM(List<CalculationDtos.OpeningDeductionInput> openings) {
        if (openings == null || openings.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (CalculationDtos.OpeningDeductionInput op : openings) {
            BigDecimal wM = unitConversionService.toMetres(op.width(), op.dimensionUnit());
            BigDecimal hM = unitConversionService.toMetres(op.height(), op.dimensionUnit());
            total = total.add(wM.multiply(hM, UnitConversionService.MC).multiply(BigDecimal.valueOf(op.count()), UnitConversionService.MC));
        }
        return total;
    }

    private BigDecimal[] resolveConcreteMixRatio(
            String grade, BigDecimal cementPart, BigDecimal sandPart, BigDecimal aggPart
    ) {
        if (cementPart != null && sandPart != null && aggPart != null) {
            return new BigDecimal[]{cementPart, sandPart, aggPart};
        }
        return switch (grade) {
            case "M5" -> new BigDecimal[]{BigDecimal.ONE, new BigDecimal("5"), new BigDecimal("10")};
            case "M7.5" -> new BigDecimal[]{BigDecimal.ONE, new BigDecimal("4"), new BigDecimal("8")};
            case "M10" -> new BigDecimal[]{BigDecimal.ONE, new BigDecimal("3"), new BigDecimal("6")};
            case "M15" -> new BigDecimal[]{BigDecimal.ONE, new BigDecimal("2"), new BigDecimal("4")};
            case "M20" -> new BigDecimal[]{BigDecimal.ONE, new BigDecimal("1.5"), new BigDecimal("3")};
            default -> throw new DomainException(
                    ErrorCode.VALIDATION_FAILED,
                    "Concrete grade " + grade + " requires explicit design mix parts (cement, sand, aggregate); nominal 1:1.5:3 is restricted to M20"
            );
        };
    }

    private BigDecimal[] parseTwoPartRatio(String ratio) {
        String[] parts = ratio.trim().split(":");
        if (parts.length != 2) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid mortar ratio: " + ratio);
        }
        return new BigDecimal[]{new BigDecimal(parts[0]), new BigDecimal(parts[1])};
    }

    private String formatRatio(BigDecimal a, BigDecimal b, BigDecimal c) {
        return a.stripTrailingZeros().toPlainString()
                + ":" + b.stripTrailingZeros().toPlainString()
                + ":" + c.stripTrailingZeros().toPlainString();
    }

    private long roundUpWholeUnits(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) <= 0) return 0L;
        return value.setScale(0, RoundingMode.CEILING).longValueExact();
    }

    private BigDecimal firstNonNull(BigDecimal preferred, BigDecimal fallback) {
        return preferred != null ? preferred : fallback;
    }

    private int activeFormulaVersion(String code, int fallback) {
        return formulaRepository.findFirstByFormulaCodeAndActiveTrueOrderByVersionNumberDesc(code)
                .map(BoqFormulaVersionEntity::getVersionNumber)
                .orElse(fallback);
    }

    private BigDecimal activeConversionFactor(String code, BigDecimal fallback) {
        return conversionUnitRepository.findByCodeAndActiveTrue(code)
                .map(ConversionUnitEntity::getFactor)
                .orElse(fallback);
    }

    private static final class DiameterAccum {
        int bars = 0;
        BigDecimal lengthM = BigDecimal.ZERO;
        BigDecimal netKg = BigDecimal.ZERO;
        BigDecimal purchaseKg = BigDecimal.ZERO;
    }
}
