import { describe, expect, it } from "vitest";
import {
  cftToCum,
  computeIndicativeBoq,
  convertFromMm,
  convertLength,
  convertToMm,
  createConfiguredDesignModel,
  createHistory,
  createStarterDesignModel,
  cumToCft,
  measureDistanceMm,
  pushHistoryState,
  redoHistory,
  resolveComponentWorldTransform,
  snapToGrid,
  steelUnitWeightKgPerMetre,
  undoHistory,
  validateDesignModel
} from "./index";

describe("@tejas-nirman/design-engine parametric core", () => {
  it("validates starter model with zero errors", () => {
    const model = createStarterDesignModel("design-1", "Hyderabad Villa");
    expect(validateDesignModel(model)).toEqual([]);
  });

  it("builds multi-floor configured wizard model with solar array and validates zero errors", () => {
    const model = createConfiguredDesignModel("design-cfg", "Kokapet Duplex", {
      plotWidthMm: 12192,
      plotDepthMm: 18288,
      homeStyle: "modern-contemporary",
      floorCount: 3,
      roomFocus: "4BHK",
      exteriorFinish: "Warm Ivory Limestone",
      landscapePkg: "Solar Pergola + Courtyard Lawn"
    });
    expect(model.floors.length).toBe(3);
    expect(model.components.some((c) => c.componentType === "SOLAR_PANEL")).toBe(true);
    expect(validateDesignModel(model)).toEqual([]);
  });

  it("rejects negative or zero component dimensions", () => {
    const model = createStarterDesignModel("design-1", "Invalid Dim Test");
    model.components[0]!.dimensionsMm.width = 0;
    const issues = validateDesignModel(model);
    expect(issues.some((i) => i.code === "INVALID_DIMENSION_WIDTH")).toBe(true);
  });

  it("enforces wall-to-opening boundary and host-wall constraints", () => {
    const model = createStarterDesignModel("design-1", "Opening Constraint Test");
    const door = model.components.find((c) => c.componentType === "DOOR")!;
    door.constraints.offsetAlongWallMm = 7800; // exceeds 8000mm wall when door width is 1100mm
    const issues = validateDesignModel(model);
    expect(issues.some((i) => i.code === "OPENING_EXCEEDS_WALL_LENGTH")).toBe(true);

    door.constraints.hostWallId = "non-existent-wall";
    const missingHostIssues = validateDesignModel(model);
    expect(missingHostIssues.some((i) => i.code === "OPENING_INVALID_HOST_WALL")).toBe(true);
  });

  it("enforces non-overlapping floor elevation constraints", () => {
    const model = createStarterDesignModel("design-1", "Floor Overlap Test");
    model.floors.push({
      id: "floor-first-1",
      name: "First Floor",
      levelIndex: 1,
      elevationMm: 2000, // Ground floor is 0 + 3200 = 3200mm
      floorToFloorHeightMm: 3000,
      slabThicknessMm: 150
    });
    const issues = validateDesignModel(model);
    expect(issues.some((i) => i.code === "OVERLAPPING_FLOOR_ELEVATION")).toBe(true);
  });

  it("resolves hosted door world coordinates when host wall moves", () => {
    const model = createStarterDesignModel("design-1", "Hosted Transform Test");
    const frontWall = model.components.find((c) => c.id === "wall-front-01")!;
    const door = model.components.find((c) => c.id === "door-main-01")!;

    frontWall.positionMm.z = 5500;
    const resolved = resolveComponentWorldTransform(door, model);
    expect(resolved.positionMm.z).toBe(5500);
  });

  it("snaps coordinates, converts units, measures distance, and supports undo/redo", () => {
    expect(snapToGrid(1240, 500, true)).toBe(1000);
    expect(snapToGrid(1260, 500, true)).toBe(1500);
    expect(convertToMm(convertFromMm(3048, "ft"), "ft")).toBe(3048);
    expect(measureDistanceMm({ x: 0, y: 0, z: 0 }, { x: 3000, y: 0, z: 4000 })).toBe(5000);

    let history = createHistory("v1");
    history = pushHistoryState(history, "v2");
    history = pushHistoryState(history, "v3");
    expect(history.present).toBe("v3");
    history = undoHistory(history);
    expect(history.present).toBe("v2");
    history = redoHistory(history);
    expect(history.present).toBe("v3");
  });

  it("computes indicative BOQ deducting door/window openings and marks estimate disclaimer", () => {
    const model = createStarterDesignModel("design-1", "BOQ Takeoff Test");
    const boq = computeIndicativeBoq(model);
    expect(boq.isEstimate).toBe(true);
    expect(boq.disclaimer).toContain("not certified");
    expect(boq.doorCount).toBe(1);
    expect(boq.windowCount).toBe(1);
    expect(boq.wallNetAreaSqM).toBeLessThan(boq.wallGrossAreaSqM);
    expect(boq.concreteVolumeCuM).toBeGreaterThan(0);
    expect(boq.totalEstimatedCostInr).toBeGreaterThan(0);
  });

  it("computes configured fixtures, custom SQFT/wastage options, and catalog/BOQ mappings", () => {
    const model = createStarterDesignModel("design-1", "Fixture & Mapping BOQ Test");
    model.components.push({
      id: "fix-wc-1",
      name: "Jaquar Concealed Cistern WC",
      componentType: "FIXTURE",
      layerKey: "plumbing",
      floorId: model.floors[0]!.id,
      positionMm: { x: 1000, y: 0, z: -2000 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 650, height: 800, depth: 550 },
      materialId: "mat_sanitary_ceramic",
      visible: true,
      locked: false,
      constraints: { attachedToFloorElevation: true },
      schemaVersion: 1,
      quantityMetadata: {
        wastagePercent: 4,
        mappedCatalogCategorySlug: "plumbing-sanitary",
        mappedCatalogProductId: "prod-jaquar-wc",
        mappedCatalogProductName: "Jaquar Solo WC",
        mappedBoqItemId: "boq-item-wc",
        mappedBoqItemCode: "SAN-001",
        unitOverride: "UNIT"
      }
    });

    const sqftBoq = computeIndicativeBoq(model, {
      areaUnit: "SQFT",
      paintingUnit: "SQFT",
      wastageOverrides: { masonry: 10, flooring: 12 }
    });
    const masonryLine = sqftBoq.lines.find((l) => l.key === "masonry")!;
    expect(masonryLine.uom).toBe("SQFT");
    expect(masonryLine.wastagePercent).toBe(10);
    expect(masonryLine.grossQuantity).toBeCloseTo(masonryLine.netQuantity * 1.1, 2);

    const fixtureLine = sqftBoq.lines.find((l) => l.key.startsWith("fixture-"))!;
    expect(fixtureLine).toBeDefined();
    expect(fixtureLine.uom).toBe("UNIT");
    expect(fixtureLine.netQuantity).toBe(1);
    expect(fixtureLine.mappedCatalogProductId).toBe("prod-jaquar-wc");
    expect(fixtureLine.mappedBoqItemId).toBe("boq-item-wc");
    expect(fixtureLine.sourceComponentIds).toEqual(["fix-wc-1"]);
  });

  it("performs extended construction length, volume, and steel weight conversions accurately", () => {
    expect(convertLength(12, "inch", "mm")).toBe(304.8);
    expect(convertLength(10, "ft", "m")).toBe(3.048);
    expect(cumToCft(1)).toBe(35.3147);
    expect(cftToCum(1)).toBe(0.0283);
    expect(steelUnitWeightKgPerMetre(12)).toBe(0.8889);
    expect(() => steelUnitWeightKgPerMetre(0)).toThrow();
  });
});
