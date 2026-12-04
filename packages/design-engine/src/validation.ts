import type { DesignComponent, DesignModel, ValidationIssue } from "./types";

export function validateComponentDimensions(comp: DesignComponent): ValidationIssue[] {
  const issues: ValidationIssue[] = [];
  const { width, height, depth } = comp.dimensionsMm;
  if (!Number.isFinite(width) || width <= 0 || width > 100_000) {
    issues.push({
      code: "INVALID_DIMENSION_WIDTH",
      targetId: comp.id,
      message: `${comp.name}: width must be between 1 mm and 100,000 mm`
    });
  }
  if (!Number.isFinite(height) || height <= 0 || height > 50_000) {
    issues.push({
      code: "INVALID_DIMENSION_HEIGHT",
      targetId: comp.id,
      message: `${comp.name}: height must be between 1 mm and 50,000 mm`
    });
  }
  if (!Number.isFinite(depth) || depth <= 0 || depth > 100_000) {
    issues.push({
      code: "INVALID_DIMENSION_DEPTH",
      targetId: comp.id,
      message: `${comp.name}: depth must be between 1 mm and 100,000 mm`
    });
  }
  return issues;
}

export function validateDesignModel(model: DesignModel): ValidationIssue[] {
  const issues: ValidationIssue[] = [];

  if (model.plotWidthMm <= 0 || model.plotDepthMm <= 0) {
    issues.push({
      code: "INVALID_PLOT_DIMENSIONS",
      targetId: model.id,
      message: "Plot width and depth must be greater than 0 mm"
    });
  }

  if (model.floors.length === 0) {
    issues.push({
      code: "MISSING_FLOOR",
      targetId: model.id,
      message: "Design must contain at least one floor"
    });
  }

  const sortedFloors = [...model.floors].sort((a, b) => a.levelIndex - b.levelIndex);
  for (let i = 0; i < sortedFloors.length; i++) {
    const floor = sortedFloors[i]!;
    if (floor.floorToFloorHeightMm < 2000 || floor.slabThicknessMm <= 0) {
      issues.push({
        code: "INVALID_FLOOR_DIMENSIONS",
        targetId: floor.id,
        message: `${floor.name}: floor-to-floor height must be >= 2000 mm and slab thickness > 0 mm`
      });
    }
    if (i > 0) {
      const prev = sortedFloors[i - 1]!;
      const minElevation = prev.elevationMm + prev.floorToFloorHeightMm;
      if (floor.elevationMm < minElevation) {
        issues.push({
          code: "OVERLAPPING_FLOOR_ELEVATION",
          targetId: floor.id,
          message: `${floor.name} elevation (${floor.elevationMm} mm) overlaps ${prev.name} (requires >= ${minElevation} mm)`
        });
      }
    }
  }

  const floorIds = new Set(model.floors.map((f) => f.id));
  const layerKeys = new Set(model.layers.map((l) => l.layerKey));
  const componentById = new Map(model.components.map((c) => [c.id, c]));

  for (const room of model.rooms) {
    if (!floorIds.has(room.floorId)) {
      issues.push({
        code: "DANGLING_ROOM_FLOOR",
        targetId: room.id,
        message: `Room "${room.name}" references a deleted floor`
      });
    }
    if (room.widthMm <= 0 || room.depthMm <= 0) {
      issues.push({
        code: "INVALID_ROOM_DIMENSIONS",
        targetId: room.id,
        message: `Room "${room.name}" width and depth must be > 0 mm`
      });
    }
  }

  for (const comp of model.components) {
    issues.push(...validateComponentDimensions(comp));

    if (!floorIds.has(comp.floorId)) {
      issues.push({
        code: "DANGLING_COMPONENT_FLOOR",
        targetId: comp.id,
        message: `${comp.name} references a non-existent floor`
      });
    }
    if (!layerKeys.has(comp.layerKey)) {
      issues.push({
        code: "DANGLING_COMPONENT_LAYER",
        targetId: comp.id,
        message: `${comp.name} references a non-existent layer`
      });
    }

    if (comp.componentType === "DOOR" || comp.componentType === "WINDOW") {
      const hostWallId = comp.constraints.hostWallId;
      if (!hostWallId) {
        issues.push({
          code: "OPENING_MISSING_HOST_WALL",
          targetId: comp.id,
          message: `${comp.name} must be attached to a host wall`
        });
        continue;
      }
      const hostWall = componentById.get(hostWallId);
      if (!hostWall || (hostWall.componentType !== "WALL" && hostWall.componentType !== "PARTITION_WALL")) {
        issues.push({
          code: "OPENING_INVALID_HOST_WALL",
          targetId: comp.id,
          message: `${comp.name} references an invalid or missing host wall`
        });
        continue;
      }
      if (hostWall.floorId !== comp.floorId) {
        issues.push({
          code: "OPENING_FLOOR_MISMATCH",
          targetId: comp.id,
          message: `${comp.name} must be on the same floor as its host wall`
        });
      }
      const offset = comp.constraints.offsetAlongWallMm ?? 0;
      const sill = comp.constraints.sillHeightMm ?? 0;
      if (offset < 0 || offset + comp.dimensionsMm.width > hostWall.dimensionsMm.width) {
        issues.push({
          code: "OPENING_EXCEEDS_WALL_LENGTH",
          targetId: comp.id,
          message: `${comp.name} exceeds host wall "${hostWall.name}" width (${hostWall.dimensionsMm.width} mm)`
        });
      }
      if (sill < 0 || sill + comp.dimensionsMm.height > hostWall.dimensionsMm.height) {
        issues.push({
          code: "OPENING_EXCEEDS_WALL_HEIGHT",
          targetId: comp.id,
          message: `${comp.name} exceeds host wall "${hostWall.name}" height (${hostWall.dimensionsMm.height} mm)`
        });
      }
    }
  }

  return issues;
}
