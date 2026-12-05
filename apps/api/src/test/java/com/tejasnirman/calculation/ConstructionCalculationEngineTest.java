package com.tejasnirman.calculation;

import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConstructionCalculationEngineTest {

    private UnitConversionService conversionService;
    private ConstructionCalculationEngine engine;

    @BeforeEach
    void setUp() {
        conversionService = new UnitConversionService();
        ConversionUnitRepository convRepo = mock(ConversionUnitRepository.class);
        BoqFormulaVersionRepository formulaRepo = mock(BoqFormulaVersionRepository.class);
        MaterialConsumptionRuleRepository ruleRepo = mock(MaterialConsumptionRuleRepository.class);
        MasonryUnitSpecRepository masonryRepo = mock(MasonryUnitSpecRepository.class);

        when(convRepo.findByCodeAndActiveTrue(anyString())).thenReturn(Optional.empty());
        when(formulaRepo.findFirstByFormulaCodeAndActiveTrueOrderByVersionNumberDesc(anyString()))
                .thenReturn(Optional.empty());

        engine = new ConstructionCalculationEngine(
                convRepo, formulaRepo, ruleRepo, masonryRepo, conversionService
        );
    }

    @Test
    void unitConversionsPreserveConstructionFactorsAndRejectInvalidInputs() {
        assertEquals(new BigDecimal("35.3147"),
                conversionService.convert(BigDecimal.ONE, "CUM", "CFT").convertedValue());
        assertEquals(new BigDecimal("0.0283"),
                conversionService.convert(BigDecimal.ONE, "CFT", "CUM").convertedValue());
        assertEquals(new BigDecimal("3.0480"),
                conversionService.convert(BigDecimal.TEN, "FT", "M").convertedValue());
        assertEquals(new BigDecimal("304.8000"),
                conversionService.convert(new BigDecimal("12"), "INCH", "MM").convertedValue());
        assertEquals(new BigDecimal("1076.3910"),
                conversionService.convert(new BigDecimal("100"), "SQM", "SQFT").convertedValue());

        DomainException incompatible = assertThrows(DomainException.class,
                () -> conversionService.convert(BigDecimal.TEN, "FT", "CUM"));
        assertEquals(ErrorCode.VALIDATION_FAILED, incompatible.getCode());

        assertThrows(DomainException.class,
                () -> conversionService.convert(new BigDecimal("-1"), "M", "FT"));
    }

    @Test
    void brickQuantityScalesWithSizeWallThicknessJointAndOpeningDeductions() {
        var modular10mWall = engine.calculateBrickAndMortar(new CalculationDtos.MasonryRequest(
                new BigDecimal("10"), new BigDecimal("3"), new BigDecimal("0.20"), "M",
                null,
                new BigDecimal("190"), new BigDecimal("90"), new BigDecimal("90"),
                new BigDecimal("10"), "1:6", new BigDecimal("1.33"), new BigDecimal("5"),
                List.of(new CalculationDtos.OpeningDeductionInput("Main Door", new BigDecimal("1.0"), new BigDecimal("2.0"), "M", 1))
        ));

        // 190x90x90 + 10mm joint = 200x100x100 = 0.002 m3 => exact 500 bricks/CUM
        assertEquals(new BigDecimal("500.00"), modular10mWall.bricksPerCubicMetre());
        // Gross area = 30 m2, opening = 2 m2 => net area = 28 m2, net volume = 5.6 m3 => 2800 exact bricks, 2940 with 5% wastage
        assertEquals(new BigDecimal("28.000"), modular10mWall.netWallAreaSqM());
        assertEquals(new BigDecimal("5.6000"), modular10mWall.netMasonryVolumeCum());
        assertEquals(new BigDecimal("2800.00"), modular10mWall.exactBrickCount());
        assertEquals(2940L, modular10mWall.purchaseBrickCount());
        assertTrue(modular10mWall.wetMortarVolumeCum().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(modular10mWall.purchaseCementBags50Kg() > 0);

        // Thinner wall (0.10m) reduces brick count proportionally by half
        var halfThickWall = engine.calculateBrickAndMortar(new CalculationDtos.MasonryRequest(
                new BigDecimal("10"), new BigDecimal("3"), new BigDecimal("0.10"), "M",
                null,
                new BigDecimal("190"), new BigDecimal("90"), new BigDecimal("90"),
                new BigDecimal("10"), "1:6", new BigDecimal("1.33"), new BigDecimal("5"),
                List.of(new CalculationDtos.OpeningDeductionInput("Main Door", new BigDecimal("1.0"), new BigDecimal("2.0"), "M", 1))
        ));
        assertEquals(new BigDecimal("1400.00"), halfThickWall.exactBrickCount());

        // Thicker mortar joint (20mm) reduces bricks per m3
        var wideJointWall = engine.calculateBrickAndMortar(new CalculationDtos.MasonryRequest(
                new BigDecimal("10"), new BigDecimal("3"), new BigDecimal("0.20"), "M",
                null,
                new BigDecimal("190"), new BigDecimal("90"), new BigDecimal("90"),
                new BigDecimal("20"), "1:6", new BigDecimal("1.33"), new BigDecimal("5"),
                List.of()
        ));
        assertTrue(wideJointWall.bricksPerCubicMetre().compareTo(modular10mWall.bricksPerCubicMetre()) < 0);

        // Traditional larger brick reduces bricks per m3 compared to modular brick
        var traditionalBrickWall = engine.calculateBrickAndMortar(new CalculationDtos.MasonryRequest(
                new BigDecimal("10"), new BigDecimal("3"), new BigDecimal("0.20"), "M",
                null,
                new BigDecimal("230"), new BigDecimal("110"), new BigDecimal("75"),
                new BigDecimal("12"), "1:6", new BigDecimal("1.33"), new BigDecimal("5"),
                List.of()
        ));
        assertTrue(traditionalBrickWall.bricksPerCubicMetre().compareTo(modular10mWall.bricksPerCubicMetre()) < 0);

        // Oversized opening deduction fails validation
        assertThrows(DomainException.class, () -> engine.calculateBrickAndMortar(new CalculationDtos.MasonryRequest(
                new BigDecimal("2"), new BigDecimal("3"), new BigDecimal("0.20"), "M",
                null, new BigDecimal("190"), new BigDecimal("90"), new BigDecimal("90"),
                new BigDecimal("10"), "1:6", null, null,
                List.of(new CalculationDtos.OpeningDeductionInput("Impossible", new BigDecimal("5"), new BigDecimal("3"), "M", 1))
        )));
    }

    @Test
    void concreteMixUsesNominal1153SafelyAndRequiresExplicitDesignMixForM25AndAbove() {
        var m20 = engine.calculateConcreteMix(new CalculationDtos.ConcreteMixRequest(
                BigDecimal.ONE, "CUM", "M20", null, null, null, null, BigDecimal.ZERO, false
        ));
        assertEquals("1:1.5:3", m20.mixRatioLabel());
        assertTrue(m20.indicativeOnly());
        assertEquals(new BigDecimal("1.5400"), m20.dryVolumeCum());
        // 1.54 * 35.3147 * (1 / 5.5) / 1.226 ~= 8.065 bags -> 9 whole 50 kg bags
        assertEquals(9L, m20.purchaseCementBags50Kg());

        // M25 structural concrete must NOT silently fall back to 1:1.5:3
        DomainException m25MissingRatio = assertThrows(DomainException.class,
                () -> engine.calculateConcreteMix(new CalculationDtos.ConcreteMixRequest(
                        new BigDecimal("5"), "CUM", "M25", null, null, null, null, BigDecimal.ZERO, false
                )));
        assertEquals(ErrorCode.VALIDATION_FAILED, m25MissingRatio.getCode());

        var m25Approved = engine.calculateConcreteMix(new CalculationDtos.ConcreteMixRequest(
                new BigDecimal("5"), "CUM", "M25",
                BigDecimal.ONE, new BigDecimal("1.2"), new BigDecimal("2.4"),
                null, BigDecimal.ZERO, true
        ));
        assertFalse(m25Approved.indicativeOnly());
        assertEquals("1:1.2:2.4", m25Approved.mixRatioLabel());
    }

    @Test
    void steelBbsSupportsMultipleDiametersAndFinishingComputesPaintAndTileCounts() {
        var steel = engine.calculateSteelFromBbs(new CalculationDtos.SteelBbsRequest(
                List.of(
                        new CalculationDtos.BbsBarInput("BM1", "Slab Main", new BigDecimal("10"), new BigDecimal("10"), 10, BigDecimal.ZERO),
                        new CalculationDtos.BbsBarInput("BM2", "Beam Top", new BigDecimal("16"), new BigDecimal("10"), 10, new BigDecimal("5"))
                ),
                BigDecimal.ONE,
                true
        ));
        assertTrue(steel.engineerApprovedBbs());
        assertEquals(2, steel.breakdownByDiameter().size());
        // 10mm: (100/162)*100 = 61.73 kg; 16mm: (256/162)*100 = 158.02 kg => net ~ 219.75 kg
        assertEquals(new BigDecimal("219.75"), steel.totalNetWeightKg());
        assertEquals(new BigDecimal("2.20"), steel.bindingWireKg());

        var finishing = engine.calculateFinishing(new CalculationDtos.FinishingRequest(
                new BigDecimal("100"), "SQM", List.of(),
                new BigDecimal("12"), "1:5",
                new BigDecimal("10"), 2,
                new BigDecimal("600"), new BigDecimal("600"),
                new BigDecimal("10")
        ));
        // Net area = 100 sqm; paint = (100 / 10) * 2 = 20 L net, +5% = 21 L purchase
        assertEquals(new BigDecimal("20.00"), finishing.paintNetLitres());
        assertEquals(21L, finishing.paintPurchaseLitres());
        // Tiles 600x600 = 0.36 sqm; purchase area 110 sqm => 110 / 0.36 = 305.55 => 306 tiles
        assertEquals(306L, finishing.purchaseTileCount());

        // Earthwork validation blocks backfill exceeding excavation
        assertThrows(DomainException.class, () -> engine.calculateExcavation(
                new CalculationDtos.ExcavationRequest(
                        BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, "M", 1,
                        new BigDecimal("2"), BigDecimal.ZERO
                )
        ));
    }
}
