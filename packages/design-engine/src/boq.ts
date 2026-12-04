import { DEFAULT_MATERIALS } from "./catalog";
import type { DesignModel, IndicativeBoqLine, IndicativeBoqSummary } from "./types";
import { cuMmToCuM, sqMmToSqM } from "./units";

export const NON_CERTIFIED_DISCLAIMER =
  "Indicative estimate only — quantities and costs are derived from the parametric 3D model and are not certified architectural or structural engineering deliverables.";

export function computeIndicativeBoq(model: DesignModel): IndicativeBoqSummary {
  const matRates = new Map(DEFAULT_MATERIALS.map((m) => [m.id, m.unitRateEstimateInr]));

  let wallGrossSqMm = 0;
  let openingDeductionSqMm = 0;
  let slabSqMm = 0;
  let concreteCuMm = 0;
  let doorCount = 0;
  let windowCount = 0;

  for (const comp of model.components) {
    const { width, height, depth } = comp.dimensionsMm;
    if (comp.componentType === "WALL" || comp.componentType === "PARTITION_WALL") {
      wallGrossSqMm += width * height;
    } else if (comp.componentType === "DOOR") {
      doorCount++;
      openingDeductionSqMm += width * height;
    } else if (comp.componentType === "WINDOW") {
      windowCount++;
      openingDeductionSqMm += width * height;
    } else if (comp.componentType === "SLAB") {
      slabSqMm += width * depth;
      concreteCuMm += width * height * depth;
    } else if (comp.componentType === "COLUMN" || comp.componentType === "BEAM") {
      concreteCuMm += width * height * depth;
    }
  }

  const wallNetSqMm = Math.max(0, wallGrossSqMm - openingDeductionSqMm);
  const wallGrossAreaSqM = sqMmToSqM(wallGrossSqMm);
  const wallNetAreaSqM = sqMmToSqM(wallNetSqMm);
  const slabAreaSqM = sqMmToSqM(slabSqMm);
  const concreteVolumeCuM = cuMmToCuM(concreteCuMm);

  const roomFloorSqMm = model.rooms.reduce((sum, r) => sum + r.areaSqMm, 0);
  const floorFinishAreaSqM = roomFloorSqMm > 0 ? sqMmToSqM(roomFloorSqMm) : slabAreaSqM;

  // Both faces of net walls + ceiling slab area
  const paintSurfaceAreaSqM = Number((wallNetAreaSqM * 2 + floorFinishAreaSqM).toFixed(2));

  const lines: IndicativeBoqLine[] = [
    buildLine("masonry", "Masonry", "Net Wall Masonry (AAC / Brick after opening deductions)", "SQM", wallNetAreaSqM, 5, matRates.get("mat_aac_block") ?? 1450),
    buildLine("concrete", "Structural", "RCC Concrete (Slabs, Columns & Beams)", "CUM", concreteVolumeCuM, 3, matRates.get("mat_concrete_m25") ?? 6800),
    buildLine("flooring", "Flooring", "Floor Tile / Marble Finish Area", "SQM", floorFinishAreaSqM, 7, matRates.get("mat_vitrified_tile") ?? 1150),
    buildLine("paint", "Finishes", "Interior & Exterior Primer + Emulsion Paint", "SQM", paintSurfaceAreaSqM, 5, matRates.get("mat_exterior_stucco") ?? 320),
    buildLine("doors", "Openings", "Door Shutters & Frames", "UNIT", doorCount, 0, matRates.get("mat_teak_wood") ?? 28000),
    buildLine("windows", "Openings", "UPVC / Glazed Windows", "UNIT", windowCount, 0, matRates.get("mat_tempered_glass") ?? 18500)
  ].filter((l) => l.netQuantity > 0);

  const totalEstimatedCostInr = Number(
    lines.reduce((acc, l) => acc + l.estimatedCostInr, 0).toFixed(2)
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
    lines
  };
}

function buildLine(
  key: string,
  category: string,
  description: string,
  uom: string,
  netQty: number,
  wastagePercent: number,
  unitRate: number
): IndicativeBoqLine {
  const grossQuantity = Number((netQty * (1 + wastagePercent / 100)).toFixed(3));
  const estimatedCostInr = Number((grossQuantity * unitRate).toFixed(2));
  return {
    key,
    category,
    description,
    uom,
    netQuantity: Number(netQty.toFixed(3)),
    wastagePercent,
    grossQuantity,
    estimatedUnitRateInr: unitRate,
    estimatedCostInr
  };
}
