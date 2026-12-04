import { DEFAULT_MATERIALS } from "./catalog";
import type {
  BoqCalculationOptions,
  DesignComponent,
  DesignModel,
  IndicativeBoqLine,
  IndicativeBoqSummary
} from "./types";
import { cuMmToCuM, sqMmToSqFt, sqMmToSqM } from "./units";

export const NON_CERTIFIED_DISCLAIMER =
  "Indicative estimate only — quantities and costs are derived from the parametric 3D model and are not certified architectural or structural engineering deliverables.";

const SQFT_PER_SQM = 10.7639104;

function averageWastage(comps: DesignComponent[], fallback: number): number {
  const valid = comps.map((c) => c.quantityMetadata?.wastagePercent).filter((w) => typeof w === "number");
  if (valid.length === 0) return fallback;
  return Number((valid.reduce((a, b) => a + b, 0) / valid.length).toFixed(2));
}

function firstMapping(comps: DesignComponent[]): {
  mappedCatalogProductId?: string | null;
  mappedCatalogProductName?: string | null;
  mappedBoqItemId?: string | null;
  mappedBoqItemCode?: string | null;
} {
  const mappedProd = comps.find((c) => c.quantityMetadata?.mappedCatalogProductId);
  const mappedBoq = comps.find((c) => c.quantityMetadata?.mappedBoqItemId);
  return {
    mappedCatalogProductId: mappedProd?.quantityMetadata?.mappedCatalogProductId ?? null,
    mappedCatalogProductName: mappedProd?.quantityMetadata?.mappedCatalogProductName ?? null,
    mappedBoqItemId: mappedBoq?.quantityMetadata?.mappedBoqItemId ?? null,
    mappedBoqItemCode: mappedBoq?.quantityMetadata?.mappedBoqItemCode ?? null
  };
}

export function computeIndicativeBoq(
  model: DesignModel,
  options: BoqCalculationOptions = {}
): IndicativeBoqSummary {
  const matRates = new Map(DEFAULT_MATERIALS.map((m) => [m.id, m.unitRateEstimateInr]));
  const areaUnit = options.areaUnit ?? "SQM";
  const paintingUnit = options.paintingUnit ?? areaUnit;

  let wallGrossSqMm = 0;
  let openingDeductionSqMm = 0;
  let slabSqMm = 0;
  let concreteCuMm = 0;
  let doorCount = 0;
  let windowCount = 0;

  const wallComps: DesignComponent[] = [];
  const structComps: DesignComponent[] = [];
  const doorComps: DesignComponent[] = [];
  const windowComps: DesignComponent[] = [];
  const fixtureGroups = new Map<string, DesignComponent[]>();

  for (const comp of model.components) {
    const { width, height, depth } = comp.dimensionsMm;
    if (comp.componentType === "WALL" || comp.componentType === "PARTITION_WALL") {
      wallGrossSqMm += width * height;
      wallComps.push(comp);
    } else if (comp.componentType === "DOOR") {
      doorCount++;
      openingDeductionSqMm += width * height;
      doorComps.push(comp);
    } else if (comp.componentType === "WINDOW") {
      windowCount++;
      openingDeductionSqMm += width * height;
      windowComps.push(comp);
    } else if (comp.componentType === "SLAB") {
      slabSqMm += width * depth;
      concreteCuMm += width * height * depth;
      structComps.push(comp);
    } else if (comp.componentType === "COLUMN" || comp.componentType === "BEAM") {
      concreteCuMm += width * height * depth;
      structComps.push(comp);
    } else if (
      comp.componentType === "FIXTURE" ||
      comp.componentType === "SOLAR_PANEL" ||
      comp.componentType === "FURNITURE" ||
      comp.componentType === "STAIR" ||
      comp.componentType === "GATE" ||
      comp.componentType === "ROOF" ||
      comp.componentType === "POOL" ||
      comp.componentType === "COMPOUND_WALL"
    ) {
      const unitCode = (comp.quantityMetadata?.unitOverride || "UNIT").toUpperCase();
      const prodKey = comp.quantityMetadata?.mappedCatalogProductId || comp.materialId;
      const groupKey = `${comp.componentType}:${comp.layerKey}:${prodKey}:${unitCode}`;
      const bucket = fixtureGroups.get(groupKey) ?? [];
      bucket.push(comp);
      fixtureGroups.set(groupKey, bucket);
    }
  }

  const wallNetSqMm = Math.max(0, wallGrossSqMm - openingDeductionSqMm);
  const wallGrossAreaSqM = sqMmToSqM(wallGrossSqMm);
  const wallNetAreaSqM = sqMmToSqM(wallNetSqMm);
  const slabAreaSqM = sqMmToSqM(slabSqMm);
  const concreteVolumeCuM = cuMmToCuM(concreteCuMm);

  const roomFloorSqMm = model.rooms.reduce((sum, r) => sum + r.areaSqMm, 0);
  const floorFinishAreaSqM = roomFloorSqMm > 0 ? sqMmToSqM(roomFloorSqMm) : slabAreaSqM;
  const paintSurfaceAreaSqM = Number((wallNetAreaSqM * 2 + floorFinishAreaSqM).toFixed(2));

  const wallQty = areaUnit === "SQFT" ? sqMmToSqFt(wallNetSqMm) : wallNetAreaSqM;
  const wallRate =
    areaUnit === "SQFT"
      ? Number(((matRates.get("mat_aac_block") ?? 1450) / SQFT_PER_SQM).toFixed(2))
      : matRates.get("mat_aac_block") ?? 1450;

  const flooringQty =
    areaUnit === "SQFT"
      ? roomFloorSqMm > 0
        ? sqMmToSqFt(roomFloorSqMm)
        : sqMmToSqFt(slabSqMm)
      : floorFinishAreaSqM;
  const flooringRate =
    areaUnit === "SQFT"
      ? Number(((matRates.get("mat_vitrified_tile") ?? 1150) / SQFT_PER_SQM).toFixed(2))
      : matRates.get("mat_vitrified_tile") ?? 1150;

  const paintQty =
    paintingUnit === "SQFT"
      ? Number((paintSurfaceAreaSqM * SQFT_PER_SQM).toFixed(2))
      : paintSurfaceAreaSqM;
  const paintRate =
    paintingUnit === "SQFT"
      ? Number(((matRates.get("mat_exterior_stucco") ?? 320) / SQFT_PER_SQM).toFixed(2))
      : matRates.get("mat_exterior_stucco") ?? 320;

  const lines: IndicativeBoqLine[] = [
    buildLine({
      key: "masonry",
      category: "Masonry",
      categorySlug: "masonry-blocks",
      description: "Net Wall Masonry (AAC / Brick after opening deductions)",
      uom: areaUnit,
      netQty: wallQty,
      wastagePercent: options.wastageOverrides?.masonry ?? averageWastage(wallComps, 5),
      unitRate: wallRate,
      comps: wallComps
    }),
    buildLine({
      key: "concrete",
      category: "Structural",
      categorySlug: "cement-concrete",
      description: "RCC Concrete (Slabs, Columns & Beams)",
      uom: "CUM",
      netQty: concreteVolumeCuM,
      wastagePercent: options.wastageOverrides?.concrete ?? averageWastage(structComps, 3),
      unitRate: matRates.get("mat_concrete_m25") ?? 6800,
      comps: structComps
    }),
    buildLine({
      key: "flooring",
      category: "Flooring",
      categorySlug: "tiles-flooring",
      description: "Floor Tile / Marble Finish Area",
      uom: areaUnit,
      netQty: flooringQty,
      wastagePercent: options.wastageOverrides?.flooring ?? 7,
      unitRate: flooringRate,
      comps: []
    }),
    buildLine({
      key: "painting",
      category: "Finishes",
      categorySlug: "paints-finishes",
      description: "Interior & Exterior Primer + Emulsion Paint",
      uom: paintingUnit,
      netQty: paintQty,
      wastagePercent: options.wastageOverrides?.painting ?? 5,
      unitRate: paintRate,
      comps: []
    }),
    buildLine({
      key: "doors",
      category: "Openings",
      categorySlug: "timber-doors",
      description: "Door Shutters & Frames",
      uom: "UNIT",
      netQty: doorCount,
      wastagePercent: options.wastageOverrides?.doors ?? averageWastage(doorComps, 0),
      unitRate: matRates.get("mat_teak_wood") ?? 28000,
      comps: doorComps
    }),
    buildLine({
      key: "windows",
      category: "Openings",
      categorySlug: "timber-doors",
      description: "UPVC / Glazed Windows",
      uom: "UNIT",
      netQty: windowCount,
      wastagePercent: options.wastageOverrides?.windows ?? averageWastage(windowComps, 0),
      unitRate: matRates.get("mat_tempered_glass") ?? 18500,
      comps: windowComps
    })
  ];

  // Configured Fixtures & Specialty Components
  for (const [groupKey, groupComps] of fixtureGroups.entries()) {
    const sample = groupComps[0]!;
    const unitCode = (sample.quantityMetadata?.unitOverride || "UNIT").toUpperCase();
    let netQty = groupComps.length;
    if (unitCode === "SQM") {
      netQty = sqMmToSqM(groupComps.reduce((s, c) => s + c.dimensionsMm.width * c.dimensionsMm.depth, 0));
    } else if (unitCode === "SQFT") {
      netQty = sqMmToSqFt(groupComps.reduce((s, c) => s + c.dimensionsMm.width * c.dimensionsMm.depth, 0));
    } else if (unitCode === "CUM") {
      netQty = cuMmToCuM(
        groupComps.reduce((s, c) => s + c.dimensionsMm.width * c.dimensionsMm.height * c.dimensionsMm.depth, 0)
      );
    } else if (unitCode === "RFT") {
      netQty = Number(
        groupComps.reduce((s, c) => s + c.dimensionsMm.width / 304.8, 0).toFixed(2)
      );
    }

    const catSlug =
      sample.quantityMetadata?.mappedCatalogCategorySlug ||
      (sample.layerKey === "electrical" ? "electrical-conduits" : "plumbing-sanitary");
    const matRate = matRates.get(sample.materialId) ?? 6500;
    const labelSuffix = sample.quantityMetadata?.mappedCatalogProductName
      ? ` — ${sample.quantityMetadata.mappedCatalogProductName}`
      : "";

    lines.push(
      buildLine({
        key: `fixture-${groupKey}`,
        category: sample.layerKey === "electrical" ? "Electrical Fixtures" : "Configured Fixtures",
        categorySlug: catSlug,
        description: `${sample.name}${labelSuffix} (${groupComps.length} configured)`,
        uom: unitCode,
        netQty,
        wastagePercent: options.wastageOverrides?.fixtures ?? averageWastage(groupComps, 2),
        unitRate: matRate,
        comps: groupComps
      })
    );
  }

  const nonZeroLines = lines.filter((l) => l.netQuantity > 0);
  const totalEstimatedCostInr = Number(
    nonZeroLines.reduce((acc, l) => acc + l.estimatedCostInr, 0).toFixed(2)
  );

  return {
    isEstimate: true,
    disclaimer: NON_CERTIFIED_DISCLAIMER,
    totalEstimatedCostInr,
    wallGrossAreaSqM,
    wallNetAreaSqM,
    slabAreaSqM,
    concreteVolumeCuM,
    floorFinishAreaSqM,
    paintSurfaceAreaSqM,
    doorCount,
    windowCount,
    lines: nonZeroLines
  };
}

function buildLine(params: {
  key: string;
  category: string;
  categorySlug: string;
  description: string;
  uom: string;
  netQty: number;
  wastagePercent: number;
  unitRate: number;
  comps: DesignComponent[];
}): IndicativeBoqLine {
  const { key, category, categorySlug, description, uom, netQty, wastagePercent, unitRate, comps } = params;
  const grossQuantity = Number((netQty * (1 + wastagePercent / 100)).toFixed(3));
  const estimatedCostInr = Number((grossQuantity * unitRate).toFixed(2));
  const mapping = firstMapping(comps);
  return {
    key,
    category,
    categorySlug,
    description,
    uom,
    netQuantity: Number(netQty.toFixed(3)),
    wastagePercent,
    grossQuantity,
    estimatedUnitRateInr: unitRate,
    estimatedCostInr,
    sourceComponentIds: comps.map((c) => c.id),
    ...mapping
  };
}
