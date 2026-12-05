package com.tejasnirman.calculation;

import com.tejasnirman.shared.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CalculationController {
    private final ConstructionCalculationEngine engine;
    private final UnitConversionService conversionService;

    public CalculationController(
            ConstructionCalculationEngine engine,
            UnitConversionService conversionService
    ) {
        this.engine = engine;
        this.conversionService = conversionService;
    }

    @GetMapping("/boq/formulas")
    public ApiResponse<List<CalculationDtos.FormulaVersionView>> listFormulas() {
        return ApiResponse.ok(engine.listFormulas());
    }

    @GetMapping("/boq/material-consumption")
    public ApiResponse<List<CalculationDtos.MaterialConsumptionRuleView>> listMaterialConsumption() {
        return ApiResponse.ok(engine.listConsumptionRules());
    }

    @GetMapping("/boq/masonry-specs")
    public ApiResponse<List<CalculationDtos.MasonryUnitSpecView>> listMasonrySpecs() {
        return ApiResponse.ok(engine.listMasonrySpecs());
    }

    @PostMapping("/calculations/convert-units")
    public ApiResponse<CalculationDtos.UnitConversionView> convertUnits(
            @Valid @RequestBody CalculationDtos.UnitConversionRequest req
    ) {
        return ApiResponse.ok(conversionService.convert(req.value(), req.fromUnit(), req.toUnit()));
    }

    @PostMapping("/calculations/excavation")
    public ApiResponse<CalculationDtos.ExcavationResult> calculateExcavation(
            @Valid @RequestBody CalculationDtos.ExcavationRequest req
    ) {
        return ApiResponse.ok(engine.calculateExcavation(req));
    }

    @PostMapping("/calculations/concrete-mix")
    public ApiResponse<CalculationDtos.ConcreteMixResult> calculateConcreteMix(
            @Valid @RequestBody CalculationDtos.ConcreteMixRequest req
    ) {
        return ApiResponse.ok(engine.calculateConcreteMix(req));
    }

    @PostMapping("/calculations/masonry")
    public ApiResponse<CalculationDtos.MasonryResult> calculateMasonry(
            @Valid @RequestBody CalculationDtos.MasonryRequest req
    ) {
        return ApiResponse.ok(engine.calculateBrickAndMortar(req));
    }

    @PostMapping("/calculations/steel-bbs")
    public ApiResponse<CalculationDtos.SteelBbsResult> calculateSteelBbs(
            @Valid @RequestBody CalculationDtos.SteelBbsRequest req
    ) {
        return ApiResponse.ok(engine.calculateSteelFromBbs(req));
    }

    @PostMapping("/calculations/finishing")
    public ApiResponse<CalculationDtos.FinishingResult> calculateFinishing(
            @Valid @RequestBody CalculationDtos.FinishingRequest req
    ) {
        return ApiResponse.ok(engine.calculateFinishing(req));
    }
}
