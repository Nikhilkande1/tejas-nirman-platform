import type { DesignComponent, DesignFloor, DesignModel, Vec3Deg, Vec3Mm } from "./types";

export function snapToGrid(valueMm: number, gridSpacingMm: number, enabled: boolean): number {
  if (!enabled || gridSpacingMm <= 0) return Math.round(valueMm);
  return Math.round(valueMm / gridSpacingMm) * gridSpacingMm;
}

export function snapPointToGrid(point: Vec3Mm, gridSpacingMm: number, enabled: boolean): Vec3Mm {
  return {
    x: snapToGrid(point.x, gridSpacingMm, enabled),
    y: Math.round(point.y),
    z: snapToGrid(point.z, gridSpacingMm, enabled)
  };
}

export function calculateRoomAreaSqMm(widthMm: number, depthMm: number): number {
  if (widthMm <= 0 || depthMm <= 0) return 0;
  return Math.round(widthMm * depthMm);
}

export function measureDistanceMm(a: Vec3Mm, b: Vec3Mm): number {
  const dx = b.x - a.x;
  const dy = b.y - a.y;
  const dz = b.z - a.z;
  return Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
}

export function resolveComponentWorldTransform(
  component: DesignComponent,
  model: DesignModel,
  explodedFloorOffsetMm = 0
): { positionMm: Vec3Mm; rotationDeg: Vec3Deg } {
  const floorIndex = Math.max(
    0,
    model.floors.findIndex((f) => f.id === component.floorId)
  );
  const floor: DesignFloor | undefined = model.floors[floorIndex];
  const floorElevation = floor ? floor.elevationMm : 0;
  const explodeLift = floorIndex * explodedFloorOffsetMm;

  if (
    (component.componentType === "DOOR" || component.componentType === "WINDOW") &&
    component.constraints.hostWallId
  ) {
    const hostWall = model.components.find((c) => c.id === component.constraints.hostWallId);
    if (hostWall) {
      const offset = component.constraints.offsetAlongWallMm ?? 0;
      const sill = component.constraints.sillHeightMm ?? 0;
      const localX = -hostWall.dimensionsMm.width / 2 + offset + component.dimensionsMm.width / 2;
      const rad = (hostWall.rotationDeg.y * Math.PI) / 180;
      const worldX = hostWall.positionMm.x + localX * Math.cos(rad);
      const worldZ = hostWall.positionMm.z - localX * Math.sin(rad);
      return {
        positionMm: {
          x: Math.round(worldX),
          y: Math.round(floorElevation + sill + explodeLift),
          z: Math.round(worldZ)
        },
        rotationDeg: { ...hostWall.rotationDeg }
      };
    }
  }

  const baseY =
    component.constraints.attachedToFloorElevation && component.componentType !== "SLAB"
      ? floorElevation
      : floorElevation + component.positionMm.y;

  return {
    positionMm: {
      x: component.positionMm.x,
      y: Math.round(baseY + explodeLift),
      z: component.positionMm.z
    },
    rotationDeg: component.rotationDeg
  };
}
